package it.dos.doubtini.domain

import kotlinx.coroutines.flow.Flow

interface DiaryRepository {
    suspend fun addProduct(product: Product)
    suspend fun addVenue(venue: Venue)

    /** Inserts optional new records and the experience in one atomic transaction. */
    suspend fun addExperience(
        experience: Experience,
        newProduct: Product? = null,
        newVenue: Venue? = null,
        photoChange: PhotoChange = PhotoChange.Keep,
    ): WriteOutcome

    suspend fun updateExperience(
        experience: Experience,
        expectedUpdatedAt: Long,
        newProduct: Product? = null,
        newVenue: Venue? = null,
        photoChange: PhotoChange = PhotoChange.Keep,
    ): WriteOutcome
    suspend fun deleteExperience(id: String, expectedUpdatedAt: Long? = null): WriteOutcome
    suspend fun cleanupOrphanPhotos(): Boolean

    suspend fun getProduct(id: String): Product?
    suspend fun getVenue(id: String): Venue?
    suspend fun getExperience(id: String): Experience?
    fun observeExperience(id: String): Flow<Experience?>
    fun observeProducts(): Flow<List<Product>>
    fun observeVenues(): Flow<List<Venue>>
    fun observeExperiences(): Flow<List<Experience>>
    fun observeProductStatistics(productId: String): Flow<RatingStatistics>
    fun observeProductAtVenueStatistics(productId: String, venueId: String?): Flow<RatingStatistics>
    fun observeProductContexts(productId: String): Flow<List<ProductContextStatistics>>
    fun observeVenueStatistics(venueId: String): Flow<VenueStatistics>

    fun observeCatalog(): Flow<CatalogSnapshot>
    suspend fun renameProduct(id: String, name: String, expectedUpdatedAt: Long)
    suspend fun renameVenue(id: String, name: String, expectedUpdatedAt: Long)

    /** UI callers pass the version and count shown in their explicit confirmation. */
    suspend fun deleteVenue(id: String, expectedUpdatedAt: Long? = null,
        expectedExperienceCount: Long? = null): WriteOutcome
    // Deliberately no product deletion API, including for unused products.
}
