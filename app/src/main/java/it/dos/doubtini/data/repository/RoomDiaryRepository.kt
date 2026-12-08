package it.dos.doubtini.data.repository

import androidx.room.withTransaction
import it.dos.doubtini.data.local.DoubtiniDatabase
import it.dos.doubtini.data.local.entity.toDomain
import it.dos.doubtini.data.local.entity.toEntity
import it.dos.doubtini.domain.DataValidation
import it.dos.doubtini.domain.DiaryRepository
import it.dos.doubtini.domain.Experience
import it.dos.doubtini.domain.Product
import it.dos.doubtini.domain.Venue
import kotlinx.coroutines.flow.map

internal class RoomDiaryRepository(private val database: DoubtiniDatabase) : DiaryRepository {
    private val products = database.productDao()
    private val venues = database.venueDao()
    private val experiences = database.experienceDao()
    private val statistics = database.statisticsDao()

    override suspend fun addProduct(product: Product) {
        products.insert(DataValidation.product(product).toEntity())
    }

    override suspend fun addVenue(venue: Venue) {
        venues.insert(DataValidation.venue(venue).toEntity())
    }

    override suspend fun addExperience(experience: Experience, newProduct: Product?, newVenue: Venue?) {
        val validExperience = DataValidation.experience(experience)
        val validProduct = newProduct?.let(DataValidation::product)
        val validVenue = newVenue?.let(DataValidation::venue)
        require(validProduct == null || validProduct.id == validExperience.productId) {
            "New product does not match experience"
        }
        require(validVenue == null || validVenue.id == validExperience.venueId) {
            "New venue does not match experience"
        }
        database.withTransaction {
            validProduct?.let { products.insert(it.toEntity()) }
            validVenue?.let { venues.insert(it.toEntity()) }
            experiences.insert(validExperience.toEntity())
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

    override suspend fun deleteVenue(id: String) {
        DataValidation.id(id)
        database.withTransaction {
            // Phase 2 never creates photos. Preserve unexpected references until storage is implemented.
            check(experiences.countPhotosAtVenue(id) == 0L) { "Photo cleanup is not available" }
            venues.deleteById(id)
        }
    }

    private inline fun <T> checkedId(id: String, block: () -> T): T {
        DataValidation.id(id)
        return block()
    }
}
