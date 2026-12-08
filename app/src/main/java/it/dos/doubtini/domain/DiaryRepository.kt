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
    )

    suspend fun getProduct(id: String): Product?
    suspend fun getVenue(id: String): Venue?
    suspend fun getExperience(id: String): Experience?
    fun observeProducts(): Flow<List<Product>>
    fun observeVenues(): Flow<List<Venue>>
    fun observeExperiences(): Flow<List<Experience>>
    fun observeProductStatistics(productId: String): Flow<RatingStatistics>
    fun observeProductAtVenueStatistics(productId: String, venueId: String?): Flow<RatingStatistics>
    fun observeProductContexts(productId: String): Flow<List<ProductContextStatistics>>
    fun observeVenueStatistics(venueId: String): Flow<VenueStatistics>

    /** The caller must obtain explicit confirmation; no destructive UI in phase 2. */
    suspend fun deleteVenue(id: String)
    // Deliberately no product deletion API, including for unused products.
}
