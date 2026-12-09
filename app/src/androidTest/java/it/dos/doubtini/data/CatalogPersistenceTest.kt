package it.dos.doubtini.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import it.dos.doubtini.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogPersistenceTest : DatabaseTestBase() {
    private suspend fun history(): Triple<Product,Venue,Venue> {
        val p = product(); val a = venue(); val b = venue(11)
        repository.addExperience(experience(20,p,a,10,1000),p,a)
        repository.addExperience(experience(21,p,a,4,2000))
        repository.addExperience(experience(22,p,a,8,3000))
        repository.addExperience(experience(23,p,b,10,4000),newVenue = b)
        repository.addExperience(experience(24,p,rating = 6,consumedAt = 5000))
        return Triple(p,a,b)
    }

    @Test fun bulkAndSingleStatisticsHaveIdenticalValuesInEveryContext() = runBlocking {
        val (p,a,b) = history()
        val unused = product(2); val emptyVenue = venue(12)
        repository.addProduct(unused); repository.addVenue(emptyVenue)
        val snapshot = repository.observeCatalog().first()
        assertEquals(2,snapshot.products.size); assertEquals(3,snapshot.venues.size)
        assertEquals(repository.observeProductStatistics(p.id).first(), snapshot.productStatistics[p.id])
        listOf(a,b).forEach { assertEquals(repository.observeVenueStatistics(it.id).first(), snapshot.venueStatistics[it.id]) }
        assertEquals(repository.observeProductContexts(p.id).first().toSet(), snapshot.contexts.toSet())
        assertFalse(snapshot.productStatistics.containsKey(unused.id))
        assertFalse(snapshot.venueStatistics.containsKey(emptyVenue.id))
        val index = BrowseRules.index(snapshot)
        val noHistory = index.products.single { it.product.id == unused.id }
        assertEquals(RatingStatistics(0,null,null,null,null), noHistory.statistics)
        assertEquals(3.8, snapshot.productStatistics[p.id]!!.averageRating!!, 0.000001)
        assertEquals(3.0, snapshot.contexts.single { it.venueId == null }.averageRating, 0.0)
    }

    @Test fun snapshotUpdatesOnRenameAndEditEvenWhenAllRowCountsStayTheSame() = runBlocking {
        val (p,_,_) = history()
        val updates = Channel<CatalogSnapshot>(Channel.UNLIMITED)
        val observation = launch { repository.observeCatalog().collect { updates.send(it) } }
        suspend fun await(predicate: (CatalogSnapshot) -> Boolean) = withTimeout(10_000) {
            var value = updates.receive()
            while (!predicate(value)) value = updates.receive()
            value
        }
        try {
            await { it.experiences.size == 5 }
            repository.renameProduct(p.id, "Nome sintetico corretto", p.updatedAt)
            val renamed = await { it.products.first { p -> p.id == id(1) }.name == "Nome sintetico corretto" }
            assertEquals(5,renamed.experiences.size)
            val old = repository.getExperience(id(24))!!
            repository.updateExperience(old.copy(rating = 10,notes = "Nota sintetica nuova"),old.updatedAt)
            val edited = await { it.productStatistics[p.id]?.latestRating == 5.0 }
            assertEquals("Nota sintetica nuova", edited.experiences.single { it.id == old.id }.notes)
            assertEquals(4.2,edited.productStatistics[p.id]!!.averageRating!!,0.000001)
            edited.experiences.forEach { experience ->
                assertTrue(edited.products.any { it.id == experience.productId })
                assertTrue(experience.venueId == null || edited.venues.any { it.id == experience.venueId })
            }
        } finally { observation.cancelAndJoin(); updates.close() }
    }

    @Test fun renamingOnlyChangesNameAndModificationTimeAndPreservesHistoryAndCoordinates() = runBlocking {
        val p = product().copy(producer = "Produttore sintetico",vintage = "NV",productSubtype = "Tipo sintetico")
        val v = venue().copy(latitude = 0.0,longitude = 0.0) // Synthetic coordinates, no position acquisition.
        val old = experience(20,p,v)
        repository.addExperience(old,p,v)
        repository.renameProduct(p.id,"  Nuovo nome sintetico  ",p.updatedAt)
        repository.renameVenue(v.id,"  Locale corretto  ",v.updatedAt)
        val nextP = repository.getProduct(p.id)!!; val nextV = repository.getVenue(v.id)!!
        assertEquals(p.copy(name = "Nuovo nome sintetico",updatedAt = nextP.updatedAt),nextP)
        assertEquals(v.copy(name = "Locale corretto",updatedAt = nextV.updatedAt),nextV)
        assertTrue(nextP.updatedAt > p.updatedAt); assertTrue(nextV.updatedAt > v.updatedAt)
        assertEquals(old,repository.getExperience(old.id))
        assertEquals(old.id,repository.observeProductStatistics(p.id).first().latestExperienceId)
        assertRejected { repository.renameProduct(p.id," ",nextP.updatedAt) }
        assertRejected { repository.renameVenue(v.id,"\t",nextV.updatedAt) }
    }

    @Test fun staleRenamesAndConfirmationCountsAreRejectedWithoutAnyDeletion() = runBlocking {
        val (p,a,_) = history()
        repository.renameProduct(p.id,"Nome salvato",p.updatedAt)
        assertRejected { repository.renameProduct(p.id,"Nome obsoleto",p.updatedAt) }
        repository.renameVenue(a.id,"Locale salvato",a.updatedAt)
        assertRejected { repository.renameVenue(a.id,"Locale obsoleto",a.updatedAt) }
        assertRejected { repository.deleteVenue(a.id,a.updatedAt,3) }
        val current = repository.getVenue(a.id)!!
        val another = experience(25,p,a)
        repository.addExperience(another)
        assertRejected { repository.deleteVenue(a.id,current.updatedAt,3) }
        assertNotNull(repository.getVenue(a.id)); assertNotNull(repository.getExperience(another.id))
        assertEquals(6,repository.observeCatalog().first().experiences.size)
    }

    @Test fun confirmedVenueDeletionRecalculatesSnapshotsAndKeepsOtherContextsAndAllProducts() = runBlocking {
        val (p,a,b) = history()
        assertFalse(repository.deleteVenue(a.id,a.updatedAt,3).cleanupPending)
        val snapshot = repository.observeCatalog().first()
        assertEquals(setOf(id(23),id(24)),snapshot.experiences.map { it.id }.toSet())
        assertEquals(setOf(b.id),snapshot.venues.map { it.id }.toSet())
        assertEquals(listOf(p),snapshot.products)
        assertEquals(4.0,snapshot.productStatistics[p.id]!!.averageRating!!,0.0)
        assertEquals(setOf(b.id,null),snapshot.contexts.map { it.venueId }.toSet())
        assertEquals(id(24),snapshot.productStatistics[p.id]!!.latestExperienceId)
    }

    @Test fun unusedRootsCanBeRenamedToHomonymsAndEmptyVenueCanBeDeleted() = runBlocking {
        val p = product(); val other = product(2); val a = venue(); val b = venue(11)
        repository.addProduct(p); repository.addProduct(other); repository.addVenue(a); repository.addVenue(b)
        repository.renameProduct(other.id,p.name,other.updatedAt)
        repository.renameVenue(b.id,a.name,b.updatedAt)
        repository.deleteVenue(a.id,a.updatedAt,0)
        val snapshot = repository.observeCatalog().first()
        assertEquals(setOf(p.id,other.id),snapshot.products.map { it.id }.toSet())
        assertEquals(listOf(b.id),snapshot.venues.map { it.id })
        assertTrue(snapshot.experiences.isEmpty())
    }

    @Test fun renameTimestampsGrowEvenWhenDeviceClockIsBehindSavedVersion() = runBlocking {
        val p = product().copy(updatedAt = Long.MAX_VALUE - 1)
        repository.addProduct(p); repository.renameProduct(p.id,"Sintetico futuro",p.updatedAt)
        assertEquals(Long.MAX_VALUE,repository.getProduct(p.id)!!.updatedAt)
        assertRejected { repository.renameProduct(p.id,"Overflow sintetico",Long.MAX_VALUE) }
        assertEquals("Sintetico futuro",repository.getProduct(p.id)!!.name)
    }
}
