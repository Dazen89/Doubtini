package it.dos.doubtini.data

import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import it.dos.doubtini.data.local.DoubtiniDatabase
import it.dos.doubtini.data.repository.RoomDiaryRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersistenceTest : DatabaseTestBase() {
    @Test fun freshDatabaseContainsNoDemonstrationData() = runBlocking {
        assertTrue(repository.observeProducts().first().isEmpty())
        assertTrue(repository.observeVenues().first().isEmpty())
        assertTrue(repository.observeExperiences().first().isEmpty())
    }

    @Test fun recordsAndAllOptionalFieldsSurviveClosingAndReopening() = runBlocking {
        val p = product().copy(producer = "Produttore sintetico", vintage = "NV", productSubtype = "Test")
        val v = venue().copy(latitude = 0.0, longitude = 0.0)
        val e = experience(20L, p, v, rating = 7).copy(priceCents = 123L, notes = "Nota sintetica")
        repository.addExperience(e, newProduct = p, newVenue = v)
        database.close()
        database = DoubtiniDatabase.builder(context, databaseName).build()
        repository = RoomDiaryRepository(database)
        assertEquals(p, repository.getProduct(p.id))
        assertEquals(v, repository.getVenue(v.id))
        assertEquals(e, repository.getExperience(e.id))
    }

    @Test fun unsupportedSchemaVersionFailsWithoutDeletingExistingRows() = runBlocking {
        val p = product()
        repository.addProduct(p)
        database.close()
        val path = context.getDatabasePath(databaseName).absolutePath
        SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READWRITE).use { it.version = 2 }
        database = DoubtiniDatabase.builder(context, databaseName).build()
        repository = RoomDiaryRepository(database)
        assertRejected { repository.getProduct(p.id) }
        database.close()
        SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READONLY).use { raw ->
            assertEquals(2, raw.version)
            raw.rawQuery("SELECT id, name FROM products", null).use {
                assertTrue(it.moveToFirst())
                assertEquals(p.id, it.getString(0))
                assertEquals(p.name, it.getString(1))
                assertFalse(it.moveToNext())
            }
        }
    }

    @Test fun exportedVersionOneSchemaCanBeOpenedAndKeepsItsRows() = runBlocking {
        database.close()
        val json = InstrumentationRegistry.getInstrumentation().context.assets
            .open("it.dos.doubtini.data.local.DoubtiniDatabase/1.json")
            .bufferedReader().use { JSONObject(it.readText()).getJSONObject("database") }
        context.getDatabasePath(databaseName).parentFile!!.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(databaseName), null).use { raw ->
            val entities = json.getJSONArray("entities")
            for (index in 0 until entities.length()) {
                val entity = entities.getJSONObject(index)
                val table = entity.getString("tableName")
                raw.execSQL(entity.getString("createSql").replace("$" + "{TABLE_NAME}", table))
                entity.optJSONArray("indices")?.let { indices ->
                    for (i in 0 until indices.length()) {
                        raw.execSQL(indices.getJSONObject(i).getString("createSql")
                            .replace("$" + "{TABLE_NAME}", table))
                    }
                }
            }
            val setup = json.getJSONArray("setupQueries")
            for (i in 0 until setup.length()) raw.execSQL(setup.getString(i))
            raw.execSQL("INSERT INTO products(id,name,category,created_at,updated_at) VALUES(?,?,?,?,?)",
                arrayOf<Any?>(id(1L), "Bevanda sintetica", "WINE", 100L, 100L))
            raw.version = 1
        }
        database = DoubtiniDatabase.builder(context, databaseName).build()
        repository = RoomDiaryRepository(database)
        assertEquals(product(), repository.getProduct(id(1L)))
        // The extra guards are installed on opening even an exported baseline.
        assertRejected { database.openHelper.writableDatabase.execSQL("DELETE FROM products") }
        assertNotNull(repository.getProduct(id(1L)))
    }
}
