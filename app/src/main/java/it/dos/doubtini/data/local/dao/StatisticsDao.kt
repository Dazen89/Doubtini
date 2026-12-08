package it.dos.doubtini.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import it.dos.doubtini.domain.ProductContextStatistics
import it.dos.doubtini.domain.RatingStatistics
import it.dos.doubtini.domain.VenueStatistics
import kotlinx.coroutines.flow.Flow

@Dao
internal interface StatisticsDao {
    @Query("""
        SELECT COUNT(*) AS experienceCount, AVG(rating) / 2.0 AS averageRating,
        (SELECT id FROM experiences WHERE product_id = :productId
            ORDER BY consumed_at DESC, created_at DESC, id DESC LIMIT 1) AS latestExperienceId,
        (SELECT rating / 2.0 FROM experiences WHERE product_id = :productId
            ORDER BY consumed_at DESC, created_at DESC, id DESC LIMIT 1) AS latestRating,
        (SELECT consumed_at FROM experiences WHERE product_id = :productId
            ORDER BY consumed_at DESC, created_at DESC, id DESC LIMIT 1) AS latestConsumedAt
        FROM experiences WHERE product_id = :productId
    """)
    fun observeProduct(productId: String): Flow<RatingStatistics>

    // IS intentionally matches NULL only when venueId is NULL; it never means "all venues".
    @Query("""
        SELECT COUNT(*) AS experienceCount, AVG(rating) / 2.0 AS averageRating,
        (SELECT id FROM experiences WHERE product_id = :productId AND venue_id IS :venueId
            ORDER BY consumed_at DESC, created_at DESC, id DESC LIMIT 1) AS latestExperienceId,
        (SELECT rating / 2.0 FROM experiences WHERE product_id = :productId AND venue_id IS :venueId
            ORDER BY consumed_at DESC, created_at DESC, id DESC LIMIT 1) AS latestRating,
        (SELECT consumed_at FROM experiences WHERE product_id = :productId AND venue_id IS :venueId
            ORDER BY consumed_at DESC, created_at DESC, id DESC LIMIT 1) AS latestConsumedAt
        FROM experiences WHERE product_id = :productId AND venue_id IS :venueId
    """)
    fun observeProductAtVenue(productId: String, venueId: String?): Flow<RatingStatistics>

    @Query("""
        SELECT e.product_id AS productId, e.venue_id AS venueId,
            COUNT(*) AS experienceCount, AVG(e.rating) / 2.0 AS averageRating,
            (SELECT id FROM experiences WHERE product_id = e.product_id AND venue_id IS e.venue_id
            ORDER BY consumed_at DESC, created_at DESC, id DESC LIMIT 1) AS latestExperienceId,
            (SELECT rating / 2.0 FROM experiences WHERE product_id = e.product_id AND venue_id IS e.venue_id
            ORDER BY consumed_at DESC, created_at DESC, id DESC LIMIT 1) AS latestRating,
            (SELECT consumed_at FROM experiences WHERE product_id = e.product_id AND venue_id IS e.venue_id
            ORDER BY consumed_at DESC, created_at DESC, id DESC LIMIT 1) AS latestConsumedAt
        FROM experiences AS e WHERE e.product_id = :productId
        GROUP BY e.product_id, e.venue_id
        ORDER BY averageRating DESC, e.venue_id
    """)
    fun observeContexts(productId: String): Flow<List<ProductContextStatistics>>

    @Query("""
        SELECT COUNT(*) AS experienceCount, COUNT(DISTINCT product_id) AS productCount,
            (SELECT id FROM experiences WHERE venue_id = :venueId
            ORDER BY consumed_at DESC, created_at DESC, id DESC LIMIT 1) AS latestExperienceId,
            (SELECT rating / 2.0 FROM experiences WHERE venue_id = :venueId
            ORDER BY consumed_at DESC, created_at DESC, id DESC LIMIT 1) AS latestRating,
            (SELECT consumed_at FROM experiences WHERE venue_id = :venueId
            ORDER BY consumed_at DESC, created_at DESC, id DESC LIMIT 1) AS latestConsumedAt
        FROM experiences WHERE venue_id = :venueId
    """)
    fun observeVenue(venueId: String): Flow<VenueStatistics>
}
