package it.dos.doubtini.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import it.dos.doubtini.data.preferences.RecognitionDataStore
import it.dos.doubtini.data.storage.PrivatePhotoStorage
import it.dos.doubtini.ui.experience.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RecognitionPersistenceTest : DatabaseTestBase() {
    @Test fun recognitionOptInPersistsAcrossDataStoreRecreationAndDefaultsOff(): Unit = runBlocking {
        val file = File(context.filesDir,"synthetic-recognition-${UUID.randomUUID()}.preferences_pb")
        suspend fun session(value: Boolean?) {
            val job = SupervisorJob(); val scope = CoroutineScope(job + Dispatchers.IO)
            val store = RecognitionDataStore(PreferenceDataStoreFactory.create(scope = scope,produceFile = { file }))
            try {
                assertEquals(value ?: false,store.enabled.first())
                store.setEnabled(value != true)
                assertEquals(value != true,store.enabled.first())
            } finally { job.cancelAndJoin() }
        }
        try { session(null); session(true); session(false) } finally { file.delete() }
    }
    @Test fun capturedCoordinatesSurviveDraftRecreationAndDatabaseReopening(): Unit = runBlocking {
        val root = File(context.filesDir,"synthetic-geo-${UUID.randomUUID()}")
        val capture = File(context.cacheDir,"photo_capture/synthetic-geo-${UUID.randomUUID()}")
        val storage = PrivatePhotoStorage(context,root,capture)
        val stores = mutableListOf<ViewModelStore>()
        val main = InstrumentationRegistry.getInstrumentation()
        fun editor(handle: SavedStateHandle): ExperienceEditorViewModel {
            lateinit var editor: ExperienceEditorViewModel
            main.runOnMainSync { editor = ExperienceEditorViewModel(repository,storage,handle)
                ViewModelStore().also { it.put("editor",editor); stores.add(it) } }
            return editor
        }
        val product = product(); repository.addProduct(product)
        try {
            val handle = SavedStateHandle(); val first = editor(handle)
            withTimeout(10_000) { first.state.first { !it.loading } }
            main.runOnMainSync {
                first.chooseProduct(product); first.chooseRating(8); first.change(DraftField.VENUE_QUERY,"Locale sintetico con coordinate")
                first.createVenue(); first.setVenueCoordinates(0.0,0.0)
            }
            lateinit var restored: SavedStateHandle
            main.runOnMainSync { restored = SavedStateHandle(handle.keys().associateWith { handle.get<Any?>(it) }) }
            val second = editor(restored); withTimeout(10_000) { second.state.first { !it.loading } }
            assertEquals(0.0,second.state.value.draft.venueLatitude!!,0.0)
            main.runOnMainSync { second.save() }
            val saved = withTimeout(10_000) { second.state.first { it.savedId != null } }
            val venueId = saved.draft.newVenueId
            main.runOnMainSync { stores.forEach { it.clear() } }
            database.close()
            database = it.dos.doubtini.data.local.DoubtiniDatabase.builder(context,databaseName).build()
            repository = it.dos.doubtini.data.repository.RoomDiaryRepository(database)
            assertEquals(0.0,repository.getVenue(venueId)!!.latitude!!,0.0)
            assertEquals(0.0,repository.getVenue(venueId)!!.longitude!!,0.0)
        } finally { main.runOnMainSync { stores.forEach { it.clear() } }; root.deleteRecursively(); capture.deleteRecursively() }
    }
    @Test fun changingOrRemovingSuggestedVenueClearsDraftCoordinatesAndKeepsExistingCoordinates(): Unit = runBlocking {
        val existing = venue().copy(latitude = 0.0,longitude = 0.001); repository.addVenue(existing)
        val store = ViewModelStore(); val main = InstrumentationRegistry.getInstrumentation()
        val root = File(context.filesDir,"synthetic-geo-change-${UUID.randomUUID()}")
        val capture = File(context.cacheDir,"photo_capture/synthetic-geo-change-${UUID.randomUUID()}")
        lateinit var editor: ExperienceEditorViewModel
        main.runOnMainSync {
            editor = ExperienceEditorViewModel(repository,PrivatePhotoStorage(context,root,capture),SavedStateHandle(),
                initialVenueId = existing.id,initialVenueSuggested = true)
            store.put("editor",editor)
        }
        try {
            withTimeout(10_000) { editor.state.first { !it.loading } }
            assertTrue(editor.state.value.draft.suggestedVenue)
            main.runOnMainSync { editor.clearVenue() }
            assertNull(editor.state.value.draft.selectedVenueId); assertFalse(editor.state.value.draft.suggestedVenue)
            main.runOnMainSync { editor.createVenue(); editor.setVenueCoordinates(0.0,0.0); editor.chooseVenue(existing) }
            assertNull(editor.state.value.draft.venueLatitude); assertNull(editor.state.value.draft.venueLongitude)
            assertEquals(existing,repository.getVenue(existing.id))
        } finally { main.runOnMainSync { store.clear() }; root.deleteRecursively(); capture.deleteRecursively() }
    }
}
