package it.dos.doubtini.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import it.dos.doubtini.domain.RatingStatistics
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StatisticsTest : DatabaseTestBase() {
    private suspend fun seedSyntheticHistory() {
        val p = product()
        val a = venue(10L)
        val b = venue(11L)
        repository.addExperience(experience(20L, p, a, rating = 10, consumedAt = 1_000L), p, a)
        repository.addExperience(experience(21L, p, a, rating = 4, consumedAt = 2_000L))
        repository.addExperience(experience(22L, p, a, rating = 8, consumedAt = 3_000L))
        repository.addExperience(experience(23L, p, b, rating = 10, consumedAt = 4_000L), newVenue = b)
        repository.addExperience(experience(24L, p, rating = 6, consumedAt = 5_000L))
    }

    @Test fun averagesLatestRatingsAndCountsRespectEveryContext() = runBlocking {
        seedSyntheticHistory()
        val all = repository.observeProductStatistics(id(1L)).first()
        assertEquals(5L, all.experienceCount)
        assertEquals(3.8, all.averageRating!!, 0.000001)
        assertEquals(id(24L), all.latestExperienceId)
        assertEquals(3.0, all.latestRating!!, 0.0)
        assertEquals(5_000L, all.latestConsumedAt)
        val atA = repository.observeProductAtVenueStatistics(id(1L), id(10L)).first()
        assertEquals(3L, atA.experienceCount)
        assertEquals(11.0 / 3.0, atA.averageRating!!, 0.000001)
        assertEquals(4.0, atA.latestRating!!, 0.0)
        assertEquals(id(22L), atA.latestExperienceId)
        val atB = repository.observeProductAtVenueStatistics(id(1L), id(11L)).first()
        assertEquals(1L, atB.experienceCount)
        assertEquals(5.0, atB.averageRating!!, 0.0)
        val noVenue = repository.observeProductAtVenueStatistics(id(1L), null).first()
        assertEquals(1L, noVenue.experienceCount)
        assertEquals(3.0, noVenue.averageRating!!, 0.0)
        assertEquals(id(24L), noVenue.latestExperienceId)
    }

    @Test fun contextsIncludeTheNullGroupAndKeepHomonymousVenuesSeparate() = runBlocking {
        seedSyntheticHistory()
        val contexts = repository.observeProductContexts(id(1L)).first()
        assertEquals(3, contexts.size)
        assertEquals(listOf(id(11L), id(10L), null), contexts.map { it.venueId })
        assertEquals(listOf(1L, 3L, 1L), contexts.map { it.experienceCount })
        assertEquals(id(22L), contexts.single { it.venueId == id(10L) }.latestExperienceId)
    }

    @Test fun noExperiencesMeansNullRatingsAndNoLatestExperience() = runBlocking {
        val p = product()
        repository.addProduct(p)
        listOf(repository.observeProductStatistics(p.id).first(),
            repository.observeProductAtVenueStatistics(p.id, null).first(),
            repository.observeProductAtVenueStatistics(p.id, id(10L)).first()).forEach {
            assertEquals(RatingStatistics(0L, null, null, null, null), it)
        }
        assertTrue(repository.observeProductContexts(p.id).first().isEmpty())
        val venueStats = repository.observeVenueStatistics(id(10L)).first()
        assertEquals(0L, venueStats.productCount)
        assertEquals(0L, venueStats.experienceCount)
        assertNull(venueStats.latestRating)
    }

    @Test fun venuesCountDistinctProductsAndIdentifyTheirLatestExperience() = runBlocking {
        seedSyntheticHistory()
        val initial = repository.observeVenueStatistics(id(10L)).first()
        assertEquals(3L, initial.experienceCount)
        assertEquals(1L, initial.productCount)
        assertEquals(id(22L), initial.latestExperienceId)
        val p2 = product(2L)
        val last = experience(25L, p2, venue(), rating = 9, consumedAt = 6_000L)
        repository.addExperience(last, newProduct = p2)
        val result = repository.observeVenueStatistics(id(10L)).first()
        assertEquals(4L, result.experienceCount)
        assertEquals(2L, result.productCount)
        assertEquals(last.id, result.latestExperienceId)
        assertEquals(4.5, result.latestRating!!, 0.0)
    }

    @Test fun latestUsesConsumptionThenCreationThenIdAndNeverModificationTime() = runBlocking {
        val p = product()
        val first = experience(20L, p, rating = 2, consumedAt = 1_000L, createdAt = 500L)
        val last = experience(21L, p, rating = 9, consumedAt = 1_000L, createdAt = 500L)
        val olderCreation = experience(22L, p, rating = 10, consumedAt = 1_000L, createdAt = 400L)
        repository.addExperience(first, newProduct = p)
        repository.addExperience(last)
        repository.addExperience(olderCreation)
        database.openHelper.writableDatabase.execSQL(
            "UPDATE experiences SET updated_at = 999999 WHERE id = ?", arrayOf(first.id))
        var stats = repository.observeProductStatistics(p.id).first()
        assertEquals(last.id, stats.latestExperienceId)
        assertEquals(4.5, stats.latestRating!!, 0.0)
        database.openHelper.writableDatabase.execSQL(
            "UPDATE experiences SET consumed_at = 2000, rating = 6 WHERE id = ?", arrayOf(first.id))
        stats = repository.observeProductStatistics(p.id).first()
        assertEquals(first.id, stats.latestExperienceId)
        assertEquals(3.0, stats.latestRating!!, 0.0)
    }

    @Test fun flowRecalculatesAfterWritesAndCascadeWithoutDenormalizedRatings() = runBlocking {
        val p = product()
        repository.addProduct(p)
        val changes = Channel<RatingStatistics>(Channel.UNLIMITED)
        val collector = launch { repository.observeProductStatistics(p.id).collect { changes.send(it) } }
        try {
            assertEquals(0L, withTimeout(10_000L) { changes.receive() }.experienceCount)
            seedSyntheticHistoryForExistingProduct()
            val populated = withTimeout(10_000L) {
                var result = changes.receive()
                while (result.experienceCount != 5L) result = changes.receive()
                result
            }
            assertEquals(3.8, populated.averageRating!!, 0.000001)
            repository.deleteVenue(id(10L))
            val remaining = withTimeout(10_000L) {
                var result = changes.receive()
                while (result.experienceCount != 2L) result = changes.receive()
                result
            }
            assertEquals(4.0, remaining.averageRating!!, 0.000001)
            assertEquals(id(24L), remaining.latestExperienceId)
            assertEquals(0L, repository.observeVenueStatistics(id(10L)).first().experienceCount)
            assertNotNull(repository.getProduct(p.id))
        } finally {
            collector.cancelAndJoin()
            changes.close()
        }
    }

    private suspend fun seedSyntheticHistoryForExistingProduct() {
        val p = product()
        val a = venue(10L)
        val b = venue(11L)
        repository.addExperience(experience(20L, p, a, rating = 10, consumedAt = 1_000L), newVenue = a)
        repository.addExperience(experience(21L, p, a, rating = 4, consumedAt = 2_000L))
        repository.addExperience(experience(22L, p, a, rating = 8, consumedAt = 3_000L))
        repository.addExperience(experience(23L, p, b, rating = 10, consumedAt = 4_000L), newVenue = b)
        repository.addExperience(experience(24L, p, rating = 6, consumedAt = 5_000L))
    }
}
