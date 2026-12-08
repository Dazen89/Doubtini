package it.dos.doubtini.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import it.dos.doubtini.data.local.DoubtiniDatabase
import it.dos.doubtini.data.repository.RoomDiaryRepository
import it.dos.doubtini.domain.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExperienceChangesTest : DatabaseTestBase() {
    @Test fun changingRatingConsumptionAndAssociationsRecomputesEveryContext() = runBlocking {
        val p = product(); val v = venue(); val secondProduct = product(2)
        val old = experience(20, p, v, rating = 4, consumedAt = 2000)
        val other = experience(21, p, rating = 8, consumedAt = 3000)
        repository.addExperience(old, p, v)
        repository.addExperience(other)
        repository.updateExperience(old.copy(productId = secondProduct.id, venueId = null,
            rating = 9, consumedAt = 4000, priceCents = 1234, notes = "Nota sintetica"), old.updatedAt,
            newProduct = secondProduct)
        val changed = repository.getExperience(old.id)!!
        assertEquals(old.createdAt, changed.createdAt)
        assertTrue(changed.updatedAt > old.updatedAt)
        assertEquals(other, repository.getExperience(other.id))
        val pStats = repository.observeProductStatistics(p.id).first()
        assertEquals(1L, pStats.experienceCount)
        assertEquals(4.0, pStats.averageRating!!, 0.0)
        assertEquals(0L, repository.observeVenueStatistics(v.id).first().experienceCount)
        assertEquals(0L, repository.observeProductAtVenueStatistics(p.id, v.id).first().experienceCount)
        val next = repository.observeProductAtVenueStatistics(secondProduct.id, null).first()
        assertEquals(4.5, next.averageRating!!, 0.0)
        assertEquals(old.id, next.latestExperienceId)
        assertNotNull(repository.getProduct(p.id))
        assertNotNull(repository.getVenue(v.id))
    }

    @Test fun modifyingAnOldRecordDoesNotMakeItTheLatestConsumption() = runBlocking {
        val p = product()
        val old = experience(20, p, rating = 4, consumedAt = 2000)
        val recent = experience(21, p, rating = 10, consumedAt = 4000)
        repository.addExperience(old, p); repository.addExperience(recent)
        repository.updateExperience(old.copy(rating = 6), old.updatedAt)
        val stats = repository.observeProductStatistics(p.id).first()
        assertEquals(recent.id, stats.latestExperienceId)
        assertEquals(4.0, stats.averageRating!!, 0.0)
    }

    @Test fun deletingOnlyOneExperiencePreservesAllRootsAndUnrelatedHistory() = runBlocking {
        val p = product(); val v = venue()
        val first = experience(20, p, v); val other = experience(21, p)
        repository.addExperience(first, p, v); repository.addExperience(other)
        repository.deleteExperience(first.id, first.updatedAt)
        assertNull(repository.getExperience(first.id))
        assertEquals(other, repository.getExperience(other.id))
        assertNotNull(repository.getVenue(v.id)); assertNotNull(repository.getProduct(p.id))
        assertEquals(1L, repository.observeProductStatistics(p.id).first().experienceCount)
        repository.deleteExperience(other.id)
        val stats = repository.observeProductStatistics(p.id).first()
        assertEquals(0L, stats.experienceCount); assertNull(stats.averageRating)
        assertNotNull(repository.getProduct(p.id))
    }

    @Test fun staleEditsAndDeletesAreRejectedWithoutOverwritingSavedChanges() = runBlocking {
        val p = product(); val old = experience(20, p)
        repository.addExperience(old, p)
        repository.updateExperience(old.copy(notes = "Salvato"), old.updatedAt)
        val saved = repository.getExperience(old.id)
        assertRejected { repository.updateExperience(old.copy(notes = "Obsoleto"), old.updatedAt) }
        assertRejected { repository.deleteExperience(old.id, old.updatedAt) }
        assertEquals(saved, repository.getExperience(old.id))
    }

    @Test fun failedUpdateRollsBackNewProductAndVenueAndPreservesOriginal() = runBlocking {
        val p = product(); val old = experience(20, p)
        repository.addExperience(old, p)
        val newProduct = product(2); val newVenue = venue(11)
        repository.addVenue(newVenue)
        assertRejected { repository.updateExperience(old.copy(productId = newProduct.id, venueId = newVenue.id),
            old.updatedAt, newProduct, newVenue) }
        assertNull(repository.getProduct(newProduct.id))
        assertEquals(old, repository.getExperience(old.id))
    }

    @Test fun duplicateInsertNeverReplacesHistoryOrCreatesExtraRoots() = runBlocking {
        val p = product(); val old = experience(20, p)
        repository.addExperience(old, p)
        val newProduct = product(2)
        assertRejected { repository.addExperience(old.copy(productId = newProduct.id), newProduct) }
        assertEquals(old, repository.getExperience(old.id)); assertNull(repository.getProduct(newProduct.id))
        assertEquals(1, repository.observeExperiences().first().size)
    }

    @Test fun savedChangesSurviveClosingAndReopeningTheSameVersionOneDatabase() = runBlocking {
        val p = product(); val old = experience(20, p)
        repository.addExperience(old, p)
        repository.updateExperience(old.copy(notes = "Persistente sintetico", rating = 9), old.updatedAt)
        val expected = repository.getExperience(old.id)
        database.close()
        database = DoubtiniDatabase.builder(context, databaseName).build()
        repository = RoomDiaryRepository(database)
        assertEquals(expected, repository.getExperience(old.id))
        assertEquals(1, database.openHelper.readableDatabase.version)
        assertEquals(4.5, repository.observeProductStatistics(p.id).first().averageRating!!, 0.0)
    }
}
