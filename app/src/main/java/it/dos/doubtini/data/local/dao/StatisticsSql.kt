package it.dos.doubtini.data.local.dao

/** Shared formulas for single-item and bulk reads. No second aggregation implementation in UI. */
internal object StatisticsSql {
    const val LATEST = " ORDER BY consumed_at DESC, created_at DESC, id DESC LIMIT 1"
    const val PRODUCT_VALUES = """
        COUNT(e.id) AS experienceCount, AVG(e.rating) / 2.0 AS averageRating,
        (SELECT id FROM experiences WHERE product_id = e.product_id""" + LATEST + """) AS latestExperienceId,
        (SELECT rating / 2.0 FROM experiences WHERE product_id = e.product_id""" + LATEST + """) AS latestRating,
        (SELECT consumed_at FROM experiences WHERE product_id = e.product_id""" + LATEST + """) AS latestConsumedAt
    """
    const val CONTEXT_VALUES = """
        COUNT(e.id) AS experienceCount, AVG(e.rating) / 2.0 AS averageRating,
        (SELECT id FROM experiences WHERE product_id = e.product_id AND venue_id IS e.venue_id""" + LATEST + """) AS latestExperienceId,
        (SELECT rating / 2.0 FROM experiences WHERE product_id = e.product_id AND venue_id IS e.venue_id""" + LATEST + """) AS latestRating,
        (SELECT consumed_at FROM experiences WHERE product_id = e.product_id AND venue_id IS e.venue_id""" + LATEST + """) AS latestConsumedAt
    """
    const val VENUE_VALUES = """
        COUNT(e.id) AS experienceCount, COUNT(DISTINCT e.product_id) AS productCount,
        (SELECT id FROM experiences WHERE venue_id = e.venue_id""" + LATEST + """) AS latestExperienceId,
        (SELECT rating / 2.0 FROM experiences WHERE venue_id = e.venue_id""" + LATEST + """) AS latestRating,
        (SELECT consumed_at FROM experiences WHERE venue_id = e.venue_id""" + LATEST + """) AS latestConsumedAt
    """
    const val CONTEXT_SELECT = "SELECT e.product_id AS productId, e.venue_id AS venueId, " + CONTEXT_VALUES + " FROM experiences AS e "
    const val CONTEXT_GROUP = " GROUP BY e.product_id, e.venue_id ORDER BY averageRating DESC, e.product_id, e.venue_id"
    const val ALL_PRODUCTS = "SELECT e.product_id AS productId, " + PRODUCT_VALUES +
        " FROM experiences AS e GROUP BY e.product_id"
    const val ALL_VENUES = "SELECT e.venue_id AS venueId, " + VENUE_VALUES +
        " FROM experiences AS e WHERE e.venue_id IS NOT NULL GROUP BY e.venue_id"
}
