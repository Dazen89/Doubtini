package it.dos.doubtini.domain

/** One consistent database read; includes unused roots, never invented ratings. */
data class CatalogSnapshot(
    val products: List<Product> = emptyList(),
    val venues: List<Venue> = emptyList(),
    val experiences: List<Experience> = emptyList(),
    val productStatistics: Map<String, RatingStatistics> = emptyMap(),
    val venueStatistics: Map<String, VenueStatistics> = emptyMap(),
    val contexts: List<ProductContextStatistics> = emptyList(),
)

class CatalogConflictException : IllegalStateException("Catalog record or experience count changed")
