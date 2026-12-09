package it.dos.doubtini.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Query
import it.dos.doubtini.domain.ProductContextStatistics
import it.dos.doubtini.domain.RatingStatistics
import it.dos.doubtini.domain.VenueStatistics
import kotlinx.coroutines.flow.Flow

internal data class ProductStatisticsRow(val productId: String, @Embedded val statistics: RatingStatistics)
internal data class VenueStatisticsRow(val venueId: String, @Embedded val statistics: VenueStatistics)

@Dao
internal interface StatisticsDao {
    @Query("SELECT " + StatisticsSql.PRODUCT_VALUES + " FROM experiences AS e WHERE e.product_id = :productId")
    fun observeProduct(productId: String): Flow<RatingStatistics>

    // IS matches only the null context when venueId is null; never all venues.
    @Query("SELECT " + StatisticsSql.CONTEXT_VALUES +
        " FROM experiences AS e WHERE e.product_id = :productId AND e.venue_id IS :venueId")
    fun observeProductAtVenue(productId: String, venueId: String?): Flow<RatingStatistics>

    @Query(StatisticsSql.CONTEXT_SELECT + " WHERE e.product_id = :productId" + StatisticsSql.CONTEXT_GROUP)
    fun observeContexts(productId: String): Flow<List<ProductContextStatistics>>

    @Query("SELECT " + StatisticsSql.VENUE_VALUES + " FROM experiences AS e WHERE e.venue_id = :venueId")
    fun observeVenue(venueId: String): Flow<VenueStatistics>

    // Room observes all three tables and emits on updates even when counts do not change.
    // This signal is followed by one transactional snapshot, shared across screens.
    @Query("SELECT (SELECT COUNT(*) FROM products) + (SELECT COUNT(*) FROM venues) + (SELECT COUNT(*) FROM experiences)")
    fun observeCatalogChanges(): Flow<Long>

    @Query(StatisticsSql.ALL_PRODUCTS)
    suspend fun allProducts(): List<ProductStatisticsRow>

    @Query(StatisticsSql.ALL_VENUES)
    suspend fun allVenues(): List<VenueStatisticsRow>

    @Query(StatisticsSql.CONTEXT_SELECT + StatisticsSql.CONTEXT_GROUP)
    suspend fun allContexts(): List<ProductContextStatistics>
}
