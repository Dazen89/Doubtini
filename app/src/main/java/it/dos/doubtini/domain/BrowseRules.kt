package it.dos.doubtini.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class ProductOverview(val product: Product, val statistics: RatingStatistics)
data class VenueOverview(val venue: Venue, val statistics: VenueStatistics)
data class ExperienceEntry(val experience: Experience, val product: Product, val venue: Venue?)
enum class ProductSort { NAME, AVERAGE, COUNT }
enum class VenueFilterMode { ALL, NONE, SELECTED }
enum class FilterIssue { PERIOD, RATING }

data class HistoryScope(val productId: String? = null, val venueId: String? = null, val withoutVenue: Boolean = false)
data class DiaryFilter(
    val query: String = "",
    val category: ProductCategory? = null,
    val venueMode: VenueFilterMode = VenueFilterMode.ALL,
    val venueId: String? = null,
    val startDay: Long? = null,
    val endDay: Long? = null,
    val minimumRating: Int? = null,
    val maximumRating: Int? = null,
)
data class MonthEntries(val key: String, val label: String, val entries: List<ExperienceEntry>)
data class DiaryResults(val entries: List<ExperienceEntry>, val months: List<MonthEntries>, val issue: FilterIssue? = null)

data class CatalogIndex(
    val snapshot: CatalogSnapshot = CatalogSnapshot(),
    val products: List<ProductOverview> = emptyList(),
    val venues: List<VenueOverview> = emptyList(),
    val entries: List<ExperienceEntry> = emptyList(),
    val entriesById: Map<String, ExperienceEntry> = emptyMap(),
    val productsById: Map<String, Product> = emptyMap(),
    val venuesById: Map<String, Venue> = emptyMap(),
)

object BrowseRules {
    fun index(snapshot: CatalogSnapshot): CatalogIndex {
        val products = snapshot.products.associateBy { it.id }
        val venues = snapshot.venues.associateBy { it.id }
        val entries = snapshot.experiences.sortedWith(compareByDescending<Experience> { it.consumedAt }
            .thenByDescending { it.createdAt }.thenByDescending { it.id }).map { experience ->
            val product = checkNotNull(products[experience.productId]) { "Missing product reference" }
            val venue = experience.venueId?.let { checkNotNull(venues[it]) { "Missing venue reference" } }
            ExperienceEntry(experience, product, venue)
        }
        return CatalogIndex(snapshot,
            products = snapshot.products.map { ProductOverview(it, snapshot.productStatistics[it.id]
                ?: RatingStatistics(0, null, null, null, null)) },
            venues = snapshot.venues.map { VenueOverview(it, snapshot.venueStatistics[it.id]
                ?: VenueStatistics(0, 0, null, null, null)) },
            entries = entries, entriesById = entries.associateBy { it.experience.id },
            productsById = products, venuesById = venues)
    }

    fun matchesProduct(product: Product, query: String): Boolean = query.isBlank() ||
        product.name.contains(query.trim(), ignoreCase = true) || product.producer?.contains(query.trim(), ignoreCase = true) == true

    fun products(rows: List<ProductOverview>, query: String, category: ProductCategory?, sort: ProductSort): List<ProductOverview> {
        val byName = compareBy<ProductOverview> { it.product.name.lowercase(Locale.ROOT) }.thenBy { it.product.id }
        val comparator = when (sort) {
            ProductSort.NAME -> byName
            ProductSort.AVERAGE -> compareByDescending<ProductOverview> { it.statistics.averageRating ?: -1.0 }.then(byName)
            ProductSort.COUNT -> compareByDescending<ProductOverview> { it.statistics.experienceCount }.then(byName)
        }
        return rows.filter { (category == null || it.product.category == category) && matchesProduct(it.product, query) }
            .sortedWith(comparator)
    }

    fun venues(rows: List<VenueOverview>, query: String): List<VenueOverview> = rows.filter {
        it.venue.name.contains(query.trim(), ignoreCase = true)
    }.sortedWith(compareBy<VenueOverview> { it.venue.name.lowercase(Locale.ROOT) }.thenBy { it.venue.id })

    fun contexts(index: CatalogIndex, productId: String) = index.snapshot.contexts.filter { it.productId == productId }
        .sortedWith(compareByDescending<ProductContextStatistics> { it.averageRating }
            .thenBy { it.venueId?.let(index.venuesById::get)?.name?.lowercase(Locale.ROOT).orEmpty() }
            .thenBy { it.venueId.orEmpty() })

    fun productsAtVenue(index: CatalogIndex, venueId: String) = index.snapshot.contexts.filter { it.venueId == venueId }
        .sortedWith(compareByDescending<ProductContextStatistics> { it.averageRating }
            .thenBy { index.productsById[it.productId]?.name?.lowercase(Locale.ROOT).orEmpty() }.thenBy { it.productId })

    fun startOfDay(value: Long, zone: TimeZone): Long = Calendar.getInstance(zone).apply {
        timeInMillis = value
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun dayAfter(value: Long, zone: TimeZone): Long = Calendar.getInstance(zone).apply {
        timeInMillis = startOfDay(value, zone); add(Calendar.DAY_OF_MONTH, 1)
    }.timeInMillis

    /** A Material date picker returns a UTC day; filters use the device's whole local day. */
    fun pickerDayToLocal(value: Long, zone: TimeZone = TimeZone.getDefault()): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = value }
        return Calendar.getInstance(zone).apply {
            clear(); set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }

    fun localDayToPicker(value: Long, zone: TimeZone = TimeZone.getDefault()): Long {
        val local = Calendar.getInstance(zone).apply { timeInMillis = value }
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear(); set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }

    fun diary(entries: List<ExperienceEntry>, filter: DiaryFilter = DiaryFilter(), scope: HistoryScope = HistoryScope(),
        zone: TimeZone = TimeZone.getDefault()): DiaryResults {
        val start = filter.startDay?.let { startOfDay(it, zone) }
        val end = filter.endDay?.let { dayAfter(it, zone) }
        val issue = when {
            start != null && end != null && start >= end -> FilterIssue.PERIOD
            filter.minimumRating != null && filter.maximumRating != null && filter.minimumRating > filter.maximumRating -> FilterIssue.RATING
            else -> null
        }
        if (issue != null) return DiaryResults(emptyList(), emptyList(), issue)
        val query = filter.query.trim()
        val selected = entries.filter { row ->
            val experience = row.experience
            (scope.productId == null || experience.productId == scope.productId) &&
                (scope.venueId == null || experience.venueId == scope.venueId) &&
                (!scope.withoutVenue || experience.venueId == null) &&
                (filter.category == null || row.product.category == filter.category) &&
                when (filter.venueMode) {
                    VenueFilterMode.ALL -> true
                    VenueFilterMode.NONE -> experience.venueId == null
                    VenueFilterMode.SELECTED -> filter.venueId != null && experience.venueId == filter.venueId
                } &&
                (start == null || experience.consumedAt >= start) && (end == null || experience.consumedAt < end) &&
                (filter.minimumRating == null || experience.rating >= filter.minimumRating) &&
                (filter.maximumRating == null || experience.rating <= filter.maximumRating) &&
                (query.isBlank() || listOfNotNull(row.product.name, row.product.producer, row.venue?.name, experience.notes)
                    .any { it.contains(query, ignoreCase = true) })
        }.sortedWith(compareByDescending<ExperienceEntry> { it.experience.consumedAt }
            .thenByDescending { it.experience.createdAt }.thenByDescending { it.experience.id })
        val calendar = Calendar.getInstance(zone)
        val formatter = SimpleDateFormat("MMMM yyyy", Locale.ITALIAN).apply { timeZone = zone }
        val months = selected.groupBy {
            calendar.timeInMillis = it.experience.consumedAt
            "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH)}"
        }.map { (key, rows) -> MonthEntries(key, formatter.format(java.util.Date(rows.first().experience.consumedAt)), rows) }
        return DiaryResults(selected, months)
    }
}
