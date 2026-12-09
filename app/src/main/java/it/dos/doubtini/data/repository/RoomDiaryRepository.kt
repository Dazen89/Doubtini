package it.dos.doubtini.data.repository

import androidx.room.withTransaction
import it.dos.doubtini.data.local.DoubtiniDatabase
import it.dos.doubtini.data.local.entity.toDomain
import it.dos.doubtini.data.local.entity.toEntity
import it.dos.doubtini.domain.*
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal class RoomDiaryRepository(
    private val database: DoubtiniDatabase,
    private val photos: PhotoFiles = NoPhotoFiles,
) : DiaryRepository {
    private val products = database.productDao()
    private val venues = database.venueDao()
    private val experiences = database.experienceDao()
    private val statistics = database.statisticsDao()
    // One writer/cleanup coordinator per application process: never collect a file being promoted.
    private val writeLock = Mutex()

    override suspend fun addProduct(product: Product) {
        products.insert(DataValidation.product(product).toEntity())
    }

    override suspend fun addVenue(venue: Venue) {
        venues.insert(DataValidation.venue(venue).toEntity())
    }

    override suspend fun addExperience(
        experience: Experience, newProduct: Product?, newVenue: Venue?, photoChange: PhotoChange,
    ): WriteOutcome = persist(experience, null, newProduct, newVenue, photoChange)

    override suspend fun updateExperience(
        experience: Experience, expectedUpdatedAt: Long, newProduct: Product?,
        newVenue: Venue?, photoChange: PhotoChange,
    ): WriteOutcome = persist(experience, expectedUpdatedAt, newProduct, newVenue, photoChange)

    private suspend fun persist(
        value: Experience, expectedUpdatedAt: Long?, product: Product?,
        venue: Venue?, change: PhotoChange,
    ): WriteOutcome {
        val valid = DataValidation.experience(value)
        val newProduct = product?.let(DataValidation::product)
        val newVenue = venue?.let(DataValidation::venue)
        require(newProduct == null || newProduct.id == valid.productId) { "Product mismatch" }
        require(newVenue == null || newVenue.id == valid.venueId) { "Venue mismatch" }
        return writeLock.withLock {
            // Complete the commit protocol even if its UI caller is cancelled during a write.
            withContext(NonCancellable) {
                val previous = experiences.getById(valid.id)?.toDomain()
                if (expectedUpdatedAt != null &&
                    (previous == null || previous.updatedAt != expectedUpdatedAt)) {
                    throw ExperienceConflictException()
                }
                require(valid.photoPath == previous?.photoPath) { "Photo changes require staged storage" }
                if (previous != null) require(valid.createdAt == previous.createdAt) { "Immutable creation" }
                val nextUpdatedAt = if (expectedUpdatedAt == null) valid.updatedAt
                    else maxOf(System.currentTimeMillis(), Math.addExact(previous!!.updatedAt, 1L))
                val nextPhoto = when (change) {
                    PhotoChange.Keep -> previous?.photoPath
                    PhotoChange.Remove -> null
                    is PhotoChange.Replace -> photos.promote(change.photo)
                }
                val next = valid.copy(
                    photoPath = nextPhoto,
                    updatedAt = nextUpdatedAt,
                )
                try {
                    database.withTransaction {
                        if (expectedUpdatedAt != null &&
                            experiences.getById(next.id)?.updatedAt != expectedUpdatedAt) {
                            throw ExperienceConflictException()
                        }
                        newProduct?.let { products.insert(it.toEntity()) }
                        newVenue?.let { venues.insert(it.toEntity()) }
                        if (expectedUpdatedAt == null) experiences.insert(next.toEntity())
                        else check(experiences.update(next.toEntity()) == 1) { "Missing experience" }
                    }
                } catch (error: Exception) {
                    // Query references again: if the outcome is uncertain, retain files rather than lose data.
                    cleanupLocked()
                    throw error
                }
                val draftCleared = if (change is PhotoChange.Replace) {
                    runCatching { photos.discard(change.photo) }.isSuccess
                } else true
                WriteOutcome(cleanupPending = !cleanupLocked() || !draftCleared)
            }
        }
    }

    override suspend fun deleteExperience(id: String, expectedUpdatedAt: Long?): WriteOutcome {
        DataValidation.id(id)
        return writeLock.withLock {
            withContext(NonCancellable) {
                database.withTransaction {
                    val current = experiences.getById(id)
                    if (expectedUpdatedAt != null && current?.updatedAt != expectedUpdatedAt) {
                        throw ExperienceConflictException()
                    }
                    if (photos === NoPhotoFiles) check(current?.photoPath == null) { "Photo storage unavailable" }
                    experiences.deleteById(id)
                }
                WriteOutcome(cleanupPending = !cleanupLocked())
            }
        }
    }

    override suspend fun getProduct(id: String): Product? {
        DataValidation.id(id)
        return products.getById(id)?.toDomain()
    }

    override suspend fun getVenue(id: String): Venue? {
        DataValidation.id(id)
        return venues.getById(id)?.toDomain()
    }

    override suspend fun getExperience(id: String): Experience? {
        DataValidation.id(id)
        return experiences.getById(id)?.toDomain()
    }

    override fun observeExperience(id: String) = checkedId(id) {
        experiences.observeById(id).map { it?.toDomain() }
    }

    override fun observeProducts() = products.observeAll().map { rows -> rows.map { it.toDomain() } }
    override fun observeVenues() = venues.observeAll().map { rows -> rows.map { it.toDomain() } }
    override fun observeExperiences() = experiences.observeAll().map { rows -> rows.map { it.toDomain() } }

    override fun observeProductStatistics(productId: String) =
        checkedId(productId) { statistics.observeProduct(productId) }

    override fun observeProductAtVenueStatistics(productId: String, venueId: String?) =
        checkedId(productId) {
            venueId?.let(DataValidation::id)
            statistics.observeProductAtVenue(productId, venueId)
        }

    override fun observeProductContexts(productId: String) =
        checkedId(productId) { statistics.observeContexts(productId) }

    override fun observeVenueStatistics(venueId: String) =
        checkedId(venueId) { statistics.observeVenue(venueId) }

    override fun observeCatalog() = statistics.observeCatalogChanges().map {
        database.withTransaction {
            CatalogSnapshot(
                products = products.getAll().map { it.toDomain() },
                venues = venues.getAll().map { it.toDomain() },
                experiences = experiences.getAll().map { it.toDomain() },
                productStatistics = statistics.allProducts().associate { it.productId to it.statistics },
                venueStatistics = statistics.allVenues().associate { it.venueId to it.statistics },
                contexts = statistics.allContexts(),
            )
        }
    }

    override suspend fun renameProduct(id: String, name: String, expectedUpdatedAt: Long) {
        DataValidation.id(id)
        val trimmed = name.trim().also { require(it.isNotBlank()) { "Empty name" } }
        writeLock.withLock {
            database.withTransaction {
                val current = products.getById(id) ?: throw CatalogConflictException()
                if (current.updatedAt != expectedUpdatedAt) throw CatalogConflictException()
                val updatedAt = maxOf(System.currentTimeMillis(), Math.addExact(current.updatedAt, 1L))
                if (products.rename(id, trimmed, updatedAt, expectedUpdatedAt) != 1) throw CatalogConflictException()
            }
        }
    }

    override suspend fun renameVenue(id: String, name: String, expectedUpdatedAt: Long) {
        DataValidation.id(id)
        val trimmed = name.trim().also { require(it.isNotBlank()) { "Empty name" } }
        writeLock.withLock {
            database.withTransaction {
                val current = venues.getById(id) ?: throw CatalogConflictException()
                if (current.updatedAt != expectedUpdatedAt) throw CatalogConflictException()
                val updatedAt = maxOf(System.currentTimeMillis(), Math.addExact(current.updatedAt, 1L))
                if (venues.rename(id, trimmed, updatedAt, expectedUpdatedAt) != 1) throw CatalogConflictException()
            }
        }
    }

    override suspend fun deleteVenue(id: String, expectedUpdatedAt: Long?,
        expectedExperienceCount: Long?): WriteOutcome {
        DataValidation.id(id)
        return writeLock.withLock {
            withContext(NonCancellable) {
                database.withTransaction {
                    if ((expectedUpdatedAt != null && venues.getById(id)?.updatedAt != expectedUpdatedAt) ||
                        (expectedExperienceCount != null && experiences.countAtVenue(id) != expectedExperienceCount)) {
                        throw CatalogConflictException()
                    }
                    if (photos === NoPhotoFiles) {
                        check(experiences.countPhotosAtVenue(id) == 0L) { "Photo cleanup unavailable" }
                    }
                    venues.deleteById(id)
                }
                WriteOutcome(cleanupPending = !cleanupLocked())
            }
        }
    }

    override suspend fun cleanupOrphanPhotos(): Boolean = writeLock.withLock { cleanupLocked() }

    private suspend fun cleanupLocked(): Boolean = runCatching {
        photos.cleanup(experiences.referencedPhotos().toSet())
    }.getOrDefault(false)

    private inline fun <T> checkedId(id: String, block: () -> T): T {
        DataValidation.id(id)
        return block()
    }
}
