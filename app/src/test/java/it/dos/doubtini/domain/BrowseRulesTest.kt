package it.dos.doubtini.domain

import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone
import java.util.UUID

class BrowseRulesTest {
    private val wine = Product("Vino sintetico", ProductCategory.WINE, producer = "Produttore fittizio")
    private val beer = Product("Birra sintetica", ProductCategory.BEER, producer = "Birrificio fittizio")
    private val unused = Product("Analcolico inutilizzato", ProductCategory.NON_ALCOHOLIC)
    private val a = Venue("Locale sintetico")
    private val b = Venue("Locale sintetico")
    private val zone = TimeZone.getTimeZone("Europe/Rome")
    private fun date(month: Int, day: Int, hour: Int = 12, minute: Int = 0) = Calendar.getInstance(zone).apply {
        clear(); set(2026, month - 1, day, hour, minute)
    }.timeInMillis
    private fun entry(product: Product, venue: Venue?, month: Int, day: Int, rating: Int, notes: String? = null) =
        ExperienceEntry(Experience(productId = product.id, venueId = venue?.id, consumedAt = date(month, day),
            rating = rating, notes = notes, createdAt = 100), product, venue)
    private val entries = listOf(entry(wine, a, 11, 5, 10), entry(wine, b, 12, 1, 4),
        entry(wine, null, 12, 8, 9, "Nota speciale sintetica"), entry(beer, a, 12, 9, 6))
    private fun ratings(count: Long, average: Double?, latest: Double? = average) = RatingStatistics(count, average,
        if (count == 0L) null else UUID.randomUUID().toString(), latest, if (count == 0L) null else 100)
    private val rows = listOf(ProductOverview(wine, ratings(3, 3.84)), ProductOverview(beer, ratings(8, 3.83)),
        ProductOverview(unused, ratings(0, null)))

    @Test fun productSearchCombinesProducerCategoryAndCaseInsensitivePartialNames() {
        assertEquals(listOf(wine.id), BrowseRules.products(rows, "SINTET", ProductCategory.WINE, ProductSort.NAME).map { it.product.id })
        assertEquals(listOf(beer.id), BrowseRules.products(rows, "BIRRIFICIO", null, ProductSort.NAME).map { it.product.id })
        assertTrue(BrowseRules.products(rows, "missing", null, ProductSort.NAME).isEmpty())
    }
    @Test fun sortingUsesUnroundedAverageAndPutsUnusedProductsAfterRatedOnes() {
        assertEquals(listOf(wine.id, beer.id, unused.id), BrowseRules.products(rows, "", null, ProductSort.AVERAGE).map { it.product.id })
        assertEquals(listOf(beer.id, wine.id, unused.id), BrowseRules.products(rows, "", null, ProductSort.COUNT).map { it.product.id })
        assertEquals(listOf(unused.id, beer.id, wine.id), BrowseRules.products(rows, "", null, ProductSort.NAME).map { it.product.id })
        assertNull(rows.last().statistics.averageRating)
    }
    @Test fun equalSortValuesAndHomonymsKeepStableSeparateIdentities() {
        val one = ProductOverview(wine.copy(id = UUID(0, 1).toString()), ratings(2, 4.0))
        val two = ProductOverview(wine.copy(id = UUID(0, 2).toString()), ratings(2, 4.0))
        ProductSort.entries.forEach { sort -> assertEquals(listOf(one, two), BrowseRules.products(listOf(two, one), "", null, sort)) }
        assertEquals(2, BrowseRules.venues(listOf(VenueOverview(a, VenueStatistics(0,0,null,null,null)),
            VenueOverview(b, VenueStatistics(0,0,null,null,null))), "SINTET").size)
    }
    @Test fun diaryFiltersCombineQueryCategoryVenuePeriodAndHalfStarRange() {
        val filter = DiaryFilter(query = "SPECIALE", category = ProductCategory.WINE, venueMode = VenueFilterMode.NONE,
            startDay = date(12, 1), endDay = date(12, 8), minimumRating = 9, maximumRating = 9)
        assertEquals(listOf(entries[2]), BrowseRules.diary(entries, filter, zone = zone).entries)
        assertTrue(BrowseRules.diary(entries, filter.copy(venueMode = VenueFilterMode.SELECTED, venueId = a.id), zone = zone).entries.isEmpty())
        assertEquals(3, BrowseRules.diary(entries, DiaryFilter(query = "Produttore"), zone = zone).entries.size)
    }
    @Test fun venueSelectionDistinguishesAllNoneAndHomonymousVenues() {
        assertEquals(4, BrowseRules.diary(entries, zone = zone).entries.size)
        assertEquals(listOf(entries[2]), BrowseRules.diary(entries, DiaryFilter(venueMode = VenueFilterMode.NONE), zone = zone).entries)
        assertEquals(listOf(entries[1]), BrowseRules.diary(entries,
            DiaryFilter(venueMode = VenueFilterMode.SELECTED, venueId = b.id), zone = zone).entries)
        assertTrue(BrowseRules.diary(entries, DiaryFilter(venueMode = VenueFilterMode.SELECTED, venueId = "missing"), zone = zone).entries.isEmpty())
    }
    @Test fun historyScopeIsAnAdditionalConstraintAndCannotLeakOtherContexts() {
        assertEquals(3, BrowseRules.diary(entries, scope = HistoryScope(productId = wine.id), zone = zone).entries.size)
        assertEquals(listOf(entries[0]), BrowseRules.diary(entries, scope = HistoryScope(wine.id, a.id), zone = zone).entries)
        assertEquals(listOf(entries[2]), BrowseRules.diary(entries, scope = HistoryScope(wine.id, withoutVenue = true), zone = zone).entries)
        assertTrue(BrowseRules.diary(entries, DiaryFilter(venueMode = VenueFilterMode.NONE), HistoryScope(venueId = a.id), zone).entries.isEmpty())
    }
    @Test fun diaryOrderAndMonthlyGroupsUseConsumptionNotUpdateDate() {
        val modifiedOld = entries[0].copy(experience = entries[0].experience.copy(updatedAt = Long.MAX_VALUE))
        val results = BrowseRules.diary(listOf(modifiedOld) + entries.drop(1), zone = zone)
        assertEquals(listOf(entries[3], entries[2], entries[1], modifiedOld), results.entries)
        assertEquals(listOf("dicembre 2026", "novembre 2026"), results.months.map { it.label })
        assertEquals(listOf(3, 1), results.months.map { it.entries.size })
    }
    @Test fun consumptionTiesUseCreationThenUuidDescending() {
        val first = entries[0].copy(experience = entries[0].experience.copy(id = UUID(0,1).toString(), createdAt = 100))
        val second = first.copy(experience = first.experience.copy(id = UUID(0,2).toString()))
        val third = first.copy(experience = first.experience.copy(id = UUID(0,3).toString(), createdAt = 200, updatedAt = 200))
        assertEquals(listOf(third, second, first), BrowseRules.diary(listOf(first, second, third), zone = zone).entries)
    }
    @Test fun wholeDayFilteringIsInclusiveAndHandlesDaylightSavingTransitions() {
        assertEquals(23 * 60 * 60 * 1000L, BrowseRules.dayAfter(date(3,29), zone) - BrowseRules.startOfDay(date(3,29), zone))
        assertEquals(25 * 60 * 60 * 1000L, BrowseRules.dayAfter(date(10,25), zone) - BrowseRules.startOfDay(date(10,25), zone))
        val morning = entry(wine, null, 3,29,8).let { it.copy(experience = it.experience.copy(consumedAt = date(3,29,0,0))) }
        val evening = morning.copy(experience = morning.experience.copy(id = UUID.randomUUID().toString(), consumedAt = date(3,29,23,59)))
        val next = morning.copy(experience = morning.experience.copy(id = UUID.randomUUID().toString(), consumedAt = date(3,30,0,0)))
        assertEquals(listOf(evening, morning), BrowseRules.diary(listOf(next,morning,evening),
            DiaryFilter(startDay = date(3,29), endDay = date(3,29)), zone = zone).entries)
    }
    @Test fun pickerConversionsAndInvalidRangesAreExplicit() {
        val local = BrowseRules.startOfDay(date(12,8), zone)
        assertEquals(local, BrowseRules.pickerDayToLocal(BrowseRules.localDayToPicker(local, zone), zone))
        assertEquals(FilterIssue.PERIOD, BrowseRules.diary(entries,
            DiaryFilter(startDay = date(12,9), endDay = date(12,8)), zone = zone).issue)
        assertEquals(FilterIssue.RATING, BrowseRules.diary(entries,
            DiaryFilter(minimumRating = 10, maximumRating = 9), zone = zone).issue)
    }
    @Test fun contextComparisonSortsRawAveragesAndKeepsTheNullGroup() {
        fun context(venue: String?, average: Double) = ProductContextStatistics(wine.id, venue, 1, average, entries[0].experience.id, average, 100)
        val snapshot = CatalogSnapshot(products = listOf(wine, unused), venues = listOf(a,b),
            contexts = listOf(context(a.id,3.83), context(b.id,3.84), context(null,4.0)))
        val index = BrowseRules.index(snapshot)
        assertEquals(listOf(null,b.id,a.id), BrowseRules.contexts(index, wine.id).map { it.venueId })
        assertEquals(1, BrowseRules.productsAtVenue(index, a.id).size)
        assertNull(index.products.single { it.product.id == unused.id }.statistics.latestRating)
    }
}
