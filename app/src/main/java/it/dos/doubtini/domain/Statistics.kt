package it.dos.doubtini.domain

/** No experiences means null ratings and latest ID, never a zero-star rating. */
data class RatingStatistics(
    val experienceCount: Long,
    val averageRating: Double?,
    val latestExperienceId: String?,
    val latestRating: Double?,
    val latestConsumedAt: Long?,
)

data class ProductContextStatistics(
    val productId: String,
    val venueId: String?,
    val experienceCount: Long,
    val averageRating: Double,
    val latestExperienceId: String,
    val latestRating: Double,
    val latestConsumedAt: Long,
)

/** A venue has counts and a latest experience, not a global venue rating. */
data class VenueStatistics(
    val experienceCount: Long,
    val productCount: Long,
    val latestExperienceId: String?,
    val latestRating: Double?,
    val latestConsumedAt: Long?,
)
