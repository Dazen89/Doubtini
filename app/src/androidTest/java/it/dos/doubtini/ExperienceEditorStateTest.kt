package it.dos.doubtini

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import it.dos.doubtini.data.DatabaseTestBase
import it.dos.doubtini.data.repository.RoomDiaryRepository
import it.dos.doubtini.data.storage.PrivatePhotoStorage
import it.dos.doubtini.domain.*
import it.dos.doubtini.ui.experience.*
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

@RunWith(AndroidJUnit4::class)
class ExperienceEditorStateTest : DatabaseTestBase() {
    private val token = UUID.randomUUID().toString()
    private val root = File(context.filesDir, "phase3-state-test-$token")
    private val captures = File(context.cacheDir, "photo_capture/phase3-state-test-$token")
    private val source = File(context.cacheDir, "phase3-state-source-$token.png")
    private lateinit var storage: PrivatePhotoStorage
    private val stores = mutableListOf<ViewModelStore>()
    private fun main(block: () -> Unit) = InstrumentationRegistry.getInstrumentation().runOnMainSync(block)
    @Before fun setup() = runBlocking {
        storage = PrivatePhotoStorage(context, root, captures)
        repository = RoomDiaryRepository(database, storage)
        repository.addProduct(product()); repository.addVenue(venue())
        val bitmap = Bitmap.createBitmap(120, 80, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.MAGENTA) }
        source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }; bitmap.recycle()
    }
    @After fun cleanup() {
        main { stores.forEach { it.clear() } }
        root.deleteRecursively(); captures.deleteRecursively(); source.delete()
    }
    private fun model(handle: SavedStateHandle = SavedStateHandle(), repo: DiaryRepository = repository,
        edit: String? = null): ExperienceEditorViewModel {
        lateinit var result: ExperienceEditorViewModel
        main {
            result = ExperienceEditorViewModel(repo, storage, handle, edit)
            ViewModelStore().also { it.put("editor", result); stores.add(it) }
        }
        return result
    }
    private suspend fun await(model: ExperienceEditorViewModel, condition: (EditorUiState) -> Boolean) =
        withTimeout(15_000) { model.state.first(condition) }
    private fun complete(model: ExperienceEditorViewModel) = main {
        model.chooseProduct(product()); model.chooseRating(9)
        model.change(DraftField.NOTES, "Appunto sintetico")
    }

    @Test fun rapidRepeatedSaveUsesOneTransactionAndStableExperienceIdentity() = runBlocking {
        val gate = CompletableDeferred<Unit>(); val calls = AtomicInteger()
        val controlled = object : DiaryRepository by repository {
            override suspend fun addExperience(experience: Experience, newProduct: Product?, newVenue: Venue?,
                photoChange: PhotoChange): WriteOutcome {
                calls.incrementAndGet(); gate.await()
                return repository.addExperience(experience, newProduct, newVenue, photoChange)
            }
        }
        val model = model(repo = controlled); await(model) { !it.loading }; complete(model)
        val id = model.state.value.draft.experienceId
        main { repeat(10) { model.save() } }
        assertEquals(1, calls.get())
        gate.complete(Unit)
        await(model) { it.savedId == id }
        main { model.save() }
        assertEquals(1, calls.get()); assertEquals(listOf(id), repository.observeExperiences().first().map { it.id })
    }

    @Test fun failedSaveRetainsFieldsAndCanBeRetriedWithoutDuplicatingTheDraft() = runBlocking {
        var fail = true
        val controlled = object : DiaryRepository by repository {
            override suspend fun addExperience(experience: Experience, newProduct: Product?, newVenue: Venue?,
                photoChange: PhotoChange): WriteOutcome {
                if (fail) throw IOException("Synthetic write failure")
                return repository.addExperience(experience, newProduct, newVenue, photoChange)
            }
        }
        val model = model(repo = controlled); await(model) { !it.loading }; complete(model)
        val draft = model.state.value.draft
        main { model.save() }
        await(model) { it.issue == EditorIssue.SAVE && !it.saving }
        assertEquals(draft, model.state.value.draft); assertTrue(repository.observeExperiences().first().isEmpty())
        fail = false; main { model.save() }
        await(model) { it.savedId != null }
        assertNotNull(repository.getExperience(draft.experienceId))
    }

    @Test fun restoredDraftKeepsFieldsStableIdsAndPreparedPhotoAndRecoversCommittedInsert() = runBlocking {
        val handle = SavedStateHandle(); val first = model(handle)
        await(first) { !it.loading }; complete(first)
        main { first.selectGalleryPhoto(Uri.fromFile(source)) }
        await(first) { !it.photoBusy && it.draft.stagedPhotoName != null }
        val before = first.state.value.draft
        lateinit var restoredHandle: SavedStateHandle
        main { restoredHandle = SavedStateHandle(handle.keys().associateWith { handle.get<Any?>(it) }) }
        val restored = model(restoredHandle)
        await(restored) { !it.loading }
        assertEquals(before, restored.state.value.draft); assertNotNull(restored.state.value.preview)
        main { restored.save() }; await(restored) { it.savedId != null }
        val recovered = model(handle) // Old saved state, response lost after successful insert.
        await(recovered) { it.savedId == before.experienceId }
        assertEquals(1, repository.observeExperiences().first().size)
    }

    @Test fun galleryAndCameraCancellationPreserveCurrentPhotoAndFieldsAndReleaseCaptureFile() = runBlocking {
        val model = model(); await(model) { !it.loading }; complete(model)
        main { model.selectGalleryPhoto(Uri.fromFile(source)) }
        await(model) { !it.photoBusy && it.preview != null }
        val before = model.state.value.draft
        main { model.selectGalleryPhoto(null); model.prepareCamera() }
        val capture = await(model) { it.cameraUri != null }
        assertNotNull(capture.cameraUri)
        main { model.markCameraLaunched(); model.cameraFinished(false) }
        await(model) { !it.photoBusy }
        assertEquals(before, model.state.value.draft)
        assertTrue(captures.walkTopDown().none { it.isFile })
        val corrupt = File(root, "synthetic-corrupt.jpg").apply { writeText("invalid") }
        main { model.selectGalleryPhoto(Uri.fromFile(corrupt)) }
        await(model) { !it.photoBusy && it.photoError }
        assertEquals(before, model.state.value.draft); assertNotNull(model.state.value.preview)
    }

    @Test fun successfulCameraResultIsNormalizedAndCanceledEditNeverChangesSavedPhoto() = runBlocking {
        val old = experience(20, product())
        repository.addExperience(old, photoChange = PhotoChange.Replace(storage.stage(id(99), Uri.fromFile(source))))
        val saved = repository.getExperience(old.id)!!
        val model = model(edit = saved.id); await(model) { !it.loading }
        main { model.prepareCamera() }
        val capture = await(model) { it.cameraUri != null }
        context.contentResolver.openOutputStream(capture.cameraUri!!)!!.use { output -> source.inputStream().use { it.copyTo(output) } }
        main { model.markCameraLaunched(); model.cameraFinished(true) }
        await(model) { !it.photoBusy && it.draft.photoAction == DraftPhotoAction.REPLACE }
        main { model.removePhoto(); model.requestBack() }
        assertTrue(model.state.value.showDiscardDialog)
        main { model.continueEditing() }; assertFalse(model.state.value.showDiscardDialog)
        main { model.discardDraft() }; await(model) { it.discarded }
        assertEquals(saved, repository.getExperience(saved.id))
        storage.previewSaved(saved.photoPath!!).recycle()
    }

    @Test fun restoredEditorRejectsConcurrentUpdateAndCannotSaveOverIt() = runBlocking {
        val old = experience(20, product()); repository.addExperience(old)
        val handle = SavedStateHandle(); val first = model(handle, edit = old.id)
        await(first) { !it.loading }; complete(first)
        repository.updateExperience(old.copy(notes = "Aggiornamento sintetico"), old.updatedAt)
        val restored = model(handle, edit = old.id)
        await(restored) { it.fatalLoadError }
        assertEquals(EditorIssue.CONFLICT, restored.state.value.issue)
        main { restored.save() }
        assertEquals("Aggiornamento sintetico", repository.getExperience(old.id)!!.notes)
    }

    @Test fun selectedNamesRefreshAfterCatalogRenameWithoutChangingDraftAssociations() = runBlocking {
        val model = model(); await(model) { !it.loading }; complete(model)
        main { model.chooseVenue(venue()) }
        val before = model.state.value.draft
        repository.renameProduct(product().id,"Bevanda rinominata sintetica",product().updatedAt)
        repository.renameVenue(venue().id,"Locale rinominato sintetico",venue().updatedAt)
        val refreshed = await(model) { it.draft.productQuery == "Bevanda rinominata sintetica" &&
            it.draft.venueQuery == "Locale rinominato sintetico" }
        assertEquals(before.copy(productQuery = "Bevanda rinominata sintetica",venueQuery = "Locale rinominato sintetico"),refreshed.draft)
    }

    @Test fun experienceDetailObservesRenamesAndClearsDeletedExperienceAfterVenueCascade() = runBlocking {
        val experience = experience(20,product(),venue()); repository.addExperience(experience)
        lateinit var detail: ExperienceDetailViewModel
        main {
            detail = ExperienceDetailViewModel(repository,storage,experience.id)
            ViewModelStore().also { it.put("detail",detail); stores.add(it) }
        }
        withTimeout(15_000) { detail.state.first { !it.loading && it.product != null } }
        repository.renameProduct(product().id,"Nome sintetico aggiornato",product().updatedAt)
        repository.renameVenue(venue().id,"Locale sintetico aggiornato",venue().updatedAt)
        val refreshed = withTimeout(15_000) { detail.state.first {
            it.product?.name == "Nome sintetico aggiornato" && it.venue?.name == "Locale sintetico aggiornato"
        } }
        assertEquals(experience,refreshed.experience)
        repository.deleteVenue(venue().id,refreshed.venue!!.updatedAt,1)
        val deleted = withTimeout(15_000) { detail.state.first { it.issue == EditorIssue.NOT_FOUND } }
        assertNull(deleted.experience); assertNull(deleted.product); assertNull(deleted.venue)
        assertNull(deleted.preview); assertFalse(deleted.confirmingDelete)
    }
}
