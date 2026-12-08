package it.dos.doubtini.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import it.dos.doubtini.data.local.entity.toEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RelationshipsTest : DatabaseTestBase() {
    @Test fun requiredForeignKeysAndIndicesAreActive() {
        val db = database.openHelper.writableDatabase
        db.query("PRAGMA foreign_keys").use {
            assertTrue(it.moveToFirst())
            assertEquals(1, it.getInt(0))
        }
        val foreignKeys = mutableMapOf<String, String>()
        db.query("PRAGMA foreign_key_list(experiences)").use {
            while (it.moveToNext()) {
                foreignKeys[it.getString(it.getColumnIndexOrThrow("from"))] =
                    it.getString(it.getColumnIndexOrThrow("on_delete"))
            }
        }
        assertEquals(mapOf("product_id" to "RESTRICT", "venue_id" to "CASCADE"), foreignKeys)
        val indices = mutableSetOf<String>()
        db.query("PRAGMA index_list(experiences)").use {
            while (it.moveToNext()) indices.add(it.getString(it.getColumnIndexOrThrow("name")))
        }
        assertTrue(indices.containsAll(setOf("index_experiences_product_id", "index_experiences_venue_id",
            "index_experiences_consumed_at", "index_experiences_product_id_venue_id_consumed_at")))
    }

    @Test fun absentProductOrVenueCannotBeReferenced() = runBlocking {
        val p = product()
        val v = venue()
        assertRejected { repository.addExperience(experience(20L, p)) }
        repository.addProduct(p)
        assertRejected { repository.addExperience(experience(21L, p, v)) }
        assertTrue(repository.observeExperiences().first().isEmpty())
    }

    @Test fun noVenueIsARealNullReference() = runBlocking {
        val p = product()
        val e = experience(20L, p)
        repository.addExperience(e, newProduct = p)
        assertNull(repository.getExperience(e.id)!!.venueId)
        assertTrue(repository.observeVenues().first().isEmpty())
    }

    @Test fun identicallyNamedProductsAndVenuesKeepTheirOwnIdentities() = runBlocking {
        val p1 = product(1L)
        val p2 = product(2L)
        val v1 = venue(10L)
        val v2 = venue(11L)
        repository.addExperience(experience(20L, p1, v1, rating = 2), p1, v1)
        repository.addExperience(experience(21L, p2, v2, rating = 10), p2, v2)
        assertEquals(2, repository.observeProducts().first().size)
        assertEquals(2, repository.observeVenues().first().size)
        assertEquals(1.0, repository.observeProductStatistics(p1.id).first().averageRating!!, 0.0001)
        assertEquals(5.0, repository.observeProductStatistics(p2.id).first().averageRating!!, 0.0001)
    }

    @Test fun duplicateIdsNeverReplaceRecordsOrTheirHistory() = runBlocking {
        val p = product()
        val v = venue()
        val e = experience(20L, p, v)
        repository.addExperience(e, p, v)
        assertRejected { repository.addProduct(p.copy(name = "Altro nome sintetico")) }
        assertRejected { repository.addVenue(v.copy(name = "Altro locale sintetico")) }
        assertRejected { repository.addExperience(e.copy(rating = 2)) }
        assertEquals(p, repository.getProduct(p.id))
        assertEquals(v, repository.getVenue(v.id))
        assertEquals(e, repository.getExperience(e.id))
        // Even raw SQLite REPLACE cannot silently delete a parent and cascade its history.
        assertRejected {
            database.openHelper.writableDatabase.execSQL(
                "INSERT OR REPLACE INTO venues(id,name,created_at,updated_at) VALUES(?,?,?,?)",
                arrayOf<Any?>(v.id, "Sostituzione sintetica", 100L, 100L))
        }
        assertEquals(e, repository.getExperience(e.id))
    }

    @Test fun productsCannotBeDeletedEvenWhenTheyHaveNoExperiences() = runBlocking {
        val used = product(1L)
        val unused = product(2L)
        repository.addExperience(experience(20L, used), newProduct = used)
        repository.addProduct(unused)
        listOf(used, unused).forEach { p ->
            assertRejected {
                database.openHelper.writableDatabase.execSQL("DELETE FROM products WHERE id = ?", arrayOf(p.id))
            }
            assertEquals(p, repository.getProduct(p.id))
        }
        assertEquals(1, repository.observeExperiences().first().size)
    }

    @Test fun venueCascadePreservesProductsAndOtherContexts() = runBlocking {
        val p = product(1L)
        val otherProduct = product(2L)
        val a = venue(10L)
        val b = venue(11L)
        val atA = experience(20L, p, a)
        val anotherAtA = experience(21L, otherProduct, a)
        val atB = experience(22L, p, b)
        val noVenue = experience(23L, p)
        repository.addExperience(atA, p, a)
        repository.addExperience(anotherAtA, newProduct = otherProduct)
        repository.addExperience(atB, newVenue = b)
        repository.addExperience(noVenue)
        repository.deleteVenue(a.id)
        assertNull(repository.getVenue(a.id))
        assertNull(repository.getExperience(atA.id))
        assertNull(repository.getExperience(anotherAtA.id))
        assertEquals(atB, repository.getExperience(atB.id))
        assertEquals(noVenue, repository.getExperience(noVenue.id))
        assertEquals(listOf(p, otherProduct).toSet(), repository.observeProducts().first().toSet())
        assertEquals(b, repository.getVenue(b.id))
        database.openHelper.readableDatabase.query("PRAGMA foreign_key_check").use {
            assertFalse(it.moveToFirst())
        }
    }

    @Test fun failedExperienceRollsBackNewProductAndNewVenue() = runBlocking {
        val p = product()
        val missingVenue = venue()
        assertRejected { repository.addExperience(experience(20L, p, missingVenue), newProduct = p) }
        assertNull(repository.getProduct(p.id))
        assertTrue(repository.observeExperiences().first().isEmpty())

        val existing = experience(20L, p)
        repository.addExperience(existing, newProduct = p)
        val v = venue()
        assertRejected { repository.addExperience(existing.copy(venueId = v.id), newVenue = v) }
        assertNull(repository.getVenue(v.id))
        assertEquals(existing, repository.getExperience(existing.id))
    }

    @Test fun mismatchedNewRecordsAreRejectedWithoutInsertingAnything() = runBlocking {
        val p = product()
        val v = venue()
        assertRejected { repository.addExperience(experience(20L, p), newProduct = product(2L)) }
        assertRejected { repository.addExperience(experience(20L, p), newProduct = p, newVenue = v) }
        assertTrue(repository.observeProducts().first().isEmpty())
        assertTrue(repository.observeVenues().first().isEmpty())
    }

    @Test fun schemaGuardsEnforceValidationWhenRepositoryIsBypassed() = runBlocking {
        val p = product()
        val v = venue()
        repository.addExperience(experience(20L, p, v), p, v)
        listOf(p.toEntity().copy(id = id(2L), category = "FOOD"),
            p.toEntity().copy(id = "invalid"),
            p.toEntity().copy(id = id(3L), name = "\t\n "),
            p.toEntity().copy(id = id(4L), style = "Non pertinente")).forEach {
            assertRejected { database.productDao().insert(it) }
        }
        assertRejected {
            database.venueDao().insert(v.toEntity().copy(id = id(11L), latitude = 0.0, longitude = null))
        }
        assertRejected {
            database.venueDao().insert(v.toEntity().copy(id = id(11L), latitude = 91.0, longitude = 0.0))
        }
        listOf("rating = 1", "rating = 11", "rating = 7.5", "price_cents = -1",
            "price_cents = 1.5", "updated_at = 99", "created_at = 101",
            "id = '${id(25L)}'").forEach {
            assertRejected { database.openHelper.writableDatabase.execSQL("UPDATE experiences SET $it") }
        }
        assertRejected {
            database.openHelper.writableDatabase.execSQL("UPDATE products SET category = 'BEER'")
        }
        assertEquals(8, repository.getExperience(id(20L))!!.rating)
    }

    @Test fun unexpectedPhotoReferencesBlockDeletionUntilPrivateStorageExists() = runBlocking {
        val p = product()
        val v = venue()
        val e = experience(20L, p, v)
        repository.addExperience(e, p, v)
        database.openHelper.writableDatabase.execSQL(
            "UPDATE experiences SET photo_path = 'synthetic.jpg' WHERE id = ?", arrayOf(e.id))
        assertRejected { repository.deleteVenue(v.id) }
        assertNotNull(repository.getVenue(v.id))
        assertNotNull(repository.getExperience(e.id))
    }
}
