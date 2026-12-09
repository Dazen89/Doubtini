package it.dos.doubtini

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityOptionsCompat
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.ext.junit.runners.AndroidJUnit4
import it.dos.doubtini.data.DatabaseTestBase
import it.dos.doubtini.data.repository.RoomDiaryRepository
import it.dos.doubtini.data.storage.PrivatePhotoStorage
import it.dos.doubtini.ui.DoubtiniApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ExperienceFlowTest : DatabaseTestBase() {
    @get:Rule val compose = createComposeRule()
    private val token = UUID.randomUUID().toString()
    private val root = File(context.filesDir, "phase3-flow-test-$token")
    private val captures = File(context.cacheDir, "photo_capture/phase3-flow-test-$token")
    private val visible = mutableStateOf(true)
    private val source = File(context.cacheDir, "phase3-flow-source-$token.png")
    private var galleryResult: Uri? = null
    private var cameraResult = false
    private val resultOwner = object : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I,
                options: ActivityOptionsCompat?) {
                when (contract) {
                    is ActivityResultContracts.PickVisualMedia -> dispatchResult(requestCode, galleryResult)
                    is ActivityResultContracts.TakePicture -> {
                        if (cameraResult) context.contentResolver.openOutputStream(input as Uri)!!.use { output ->
                            source.inputStream().use { it.copyTo(output) }
                        }
                        dispatchResult(requestCode, cameraResult)
                    }
                    else -> error("Unexpected test contract")
                }
            }
        }
    }
    private val owner = object : ViewModelStoreOwner { override val viewModelStore = ViewModelStore() }

    @Before fun showApp() {
        val storage = PrivatePhotoStorage(context, root, captures)
        repository = RoomDiaryRepository(database, storage)
        compose.setContent {
            if (visible.value) CompositionLocalProvider(LocalViewModelStoreOwner provides owner,
                LocalActivityResultRegistryOwner provides resultOwner) {
                DoubtiniApp(repository = repository, photos = storage)
            }
        }
    }
    @After fun cleanupUiAndPhotos() {
        compose.runOnIdle { visible.value = false; owner.viewModelStore.clear() }
        compose.waitForIdle()
        root.deleteRecursively(); captures.deleteRecursively(); source.delete()
    }
    private fun text(id: Int) = context.getString(id)
    private fun waitFor(tag: String) {
        try { compose.waitUntil(15_000) {
            compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        } } catch (error: Throwable) {
            throw AssertionError("Waiting for $tag\n" + compose.onRoot(useUnmergedTree = true).printToString(), error)
        }
    }
    private fun openEditor() {
        compose.onNodeWithContentDescription(text(R.string.new_experience)).performClick()
        try { compose.waitUntil(15_000) {
            compose.onAllNodes(hasTestTag("save_experience") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        } } catch (error: Throwable) {
            throw AssertionError(compose.onRoot(useUnmergedTree = true).printToString(), error)
        }
    }
    private fun fill(tag: String, value: String) {
        compose.onNodeWithTag(tag).performScrollTo().performTextReplacement(value)
        closeSoftKeyboard()
    }
    private fun click(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()
    private fun createProduct(name: String = "Vino sintetico Alpha") {
        fill("product_query", name); click("new_product_action"); click("category_WINE")
    }
    private fun save() {
        compose.onNodeWithTag("save_experience").performClick()
        waitFor("detail_product")
    }

    @Test fun newProductAndVenueSaveThenEditAndDeleteWithExplicitConfirmation() = runBlocking {
        openEditor(); createProduct()
        click("product_extra"); fill("extra_PRODUCER", "Produttore sintetico")
        fill("extra_VINTAGE", "2024"); click("rating_9")
        fill("venue_query", "Locale sintetico Alpha"); click("new_venue_action")
        fill("price_input", "4,50"); fill("notes_input", "Nota sintetica iniziale")
        save()
        compose.onNodeWithTag("detail_product").assertTextEquals("Vino sintetico Alpha")
        compose.onNodeWithTag("detail_venue").assertTextEquals("Locale sintetico Alpha")
        compose.onNodeWithTag("detail_rating").assertTextEquals(context.getString(R.string.rating_display, "4,5"))
        val first = repository.observeExperiences().first().single()
        assertEquals(450L, first.priceCents)
        click("edit_experience"); waitFor("selected_product")
        compose.onNodeWithTag("product_extra").assertDoesNotExist()
        click("rating_5"); fill("notes_input", "Nota sintetica modificata")
        compose.onNodeWithTag("save_experience").performClick()
        try { compose.waitUntil(15_000) {
            compose.onAllNodesWithTag("detail_notes").fetchSemanticsNodes().any {
                it.config[androidx.compose.ui.semantics.SemanticsProperties.Text].any { text -> text.text == "Nota sintetica modificata" }
            }
        } } catch (error: Throwable) {
            throw AssertionError(compose.onRoot(useUnmergedTree = true).printToString(), error)
        }
        click("delete_experience"); compose.onNodeWithTag("cancel_delete").performClick()
        assertNotNull(repository.getExperience(first.id))
        click("delete_experience"); compose.onNodeWithTag("confirm_delete").performClick()
        waitFor("navigation_home")
        assertNull(repository.getExperience(first.id))
        assertNotNull(repository.getProduct(first.productId)); assertNotNull(repository.getVenue(first.venueId!!))
        assertEquals(0L, repository.observeProductStatistics(first.productId).first().experienceCount)
    }

    @Test fun existingProductAndVenueAutocompleteAreReusedAndNoVenueRemainsASeparateContext(): Unit = runBlocking {
        val p = product(); val v = venue()
        repository.addProduct(p); repository.addVenue(v)
        openEditor(); fill("product_query", "SINTET")
        waitFor("product_suggestion_${p.id}"); click("product_suggestion_${p.id}")
        compose.onNodeWithTag("category_WINE").assertDoesNotExist()
        click("rating_7"); fill("venue_query", "SINTET")
        waitFor("venue_suggestion_${v.id}"); click("venue_suggestion_${v.id}"); save()
        compose.onNodeWithContentDescription(text(R.string.navigate_back)).performClick()
        openEditor(); fill("product_query", "sintet"); click("product_suggestion_${p.id}")
        click("rating_10"); save()
        assertEquals(1, repository.observeProducts().first().size)
        assertEquals(1, repository.observeVenues().first().size)
        assertEquals(2L, repository.observeProductStatistics(p.id).first().experienceCount)
        assertEquals(1L, repository.observeProductAtVenueStatistics(p.id, null).first().experienceCount)
        compose.onNodeWithContentDescription(text(R.string.navigate_back)).performClick()
        compose.onNodeWithTag("navigation_diary").performClick(); waitFor("diary_list")
        val ids = repository.observeExperiences().first().map { it.id }
        click("diary_entry_${ids.last()}"); waitFor("detail_product")
        compose.onNodeWithTag("detail_venue").assertTextEquals(v.name)
    }

    @Test fun requiredFieldsAndAmbiguousVenueAreValidatedBeforeAnyDatabaseWrite() = runBlocking {
        openEditor(); compose.onNodeWithTag("save_experience").performClick()
        compose.onNodeWithText(text(R.string.error_product)).assertIsDisplayed()
        fill("product_query", "Bevanda sintetica"); click("new_product_action")
        compose.onNodeWithTag("save_experience").performClick()
        compose.onNodeWithText(text(R.string.error_category)).assertIsDisplayed()
        click("category_OTHER"); compose.onNodeWithTag("save_experience").performClick()
        compose.onNodeWithText(text(R.string.error_rating)).performScrollTo().assertIsDisplayed()
        click("rating_2"); fill("venue_query", "Non ancora confermato")
        compose.onNodeWithTag("save_experience").performClick()
        compose.onNodeWithText(text(R.string.error_venue)).performScrollTo().assertIsDisplayed()
        assertTrue(repository.observeExperiences().first().isEmpty())
        click("no_venue_action"); fill("price_input", "-3")
        compose.onNodeWithTag("save_experience").performClick()
        compose.onNodeWithText(text(R.string.error_price)).performScrollTo().assertIsDisplayed()
        fill("price_input", "0"); save()
        assertEquals(0L, repository.observeExperiences().first().single().priceCents)
    }

    @Test fun upButtonConfirmsDiscardAndContinuingEditingKeepsTheDraft() = runBlocking {
        openEditor(); fill("product_query", "Bozza sintetica")
        compose.onNodeWithContentDescription(text(R.string.navigate_back)).performClick()
        compose.onNodeWithText(text(R.string.keep_editing)).performClick()
        compose.onNodeWithTag("product_query").assertTextContains("Bozza sintetica")
        compose.onNodeWithTag("cancel_form").performClick()
        compose.onNodeWithTag("confirm_discard").performClick(); waitFor("navigation_home")
        assertTrue(repository.observeExperiences().first().isEmpty())
        assertTrue(repository.observeProducts().first().isEmpty())
    }

    @Test fun consumptionDateAndTimeCanBeChangedBeforeSaving() = runBlocking {
        openEditor(); createProduct(); click("rating_6")
        click("consumption_date")
        // Material calendar days expose the full accessible date in their text semantics.
        try {
            val selectedDay = java.util.Calendar.getInstance().apply { set(java.util.Calendar.DAY_OF_MONTH, 15) }
            val fullDate = java.text.DateFormat.getDateInstance(java.text.DateFormat.FULL, java.util.Locale.getDefault())
                .format(selectedDay.time)
            compose.onNode(hasText(fullDate) and hasClickAction()).performClick()
        } catch (error: Throwable) {
            throw AssertionError(compose.onAllNodes(isRoot(), useUnmergedTree = true).onLast().printToString(), error)
        }
        compose.onNodeWithText(text(R.string.confirm_action)).performClick()
        click("consumption_time")
        val inputs = hasSetTextAction() and hasAnyAncestor(isDialog())
        compose.onAllNodes(inputs).onFirst().performTextReplacement("10")
        compose.onAllNodes(inputs).onLast().performTextReplacement("25")
        closeSoftKeyboard()
        compose.onNodeWithText(text(R.string.confirm_action)).performClick()
        save()
        val consumed = java.util.Calendar.getInstance().apply {
            timeInMillis = repository.observeExperiences().first().single().consumedAt
        }
        assertEquals(15, consumed.get(java.util.Calendar.DAY_OF_MONTH))
        assertEquals(10, consumed.get(java.util.Calendar.HOUR_OF_DAY))
        assertEquals(25, consumed.get(java.util.Calendar.MINUTE))
    }

    @Test fun photoLaunchersPreviewReplaceCancelAndRemoveOneSyntheticPhoto() = runBlocking {
        val bitmap = Bitmap.createBitmap(160, 120, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.CYAN) }
        source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }; bitmap.recycle()
        openEditor(); createProduct(); click("rating_8")
        galleryResult = Uri.fromFile(source)
        click("photo_gallery"); waitFor("photo_preview")
        galleryResult = null // Android picker cancellation must leave the prepared photo untouched.
        click("photo_gallery"); compose.onNodeWithTag("photo_preview").assertIsDisplayed()
        cameraResult = false
        click("photo_camera")
        compose.waitUntil(15_000) {
            compose.onAllNodes(hasTestTag("photo_camera") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("photo_preview").assertIsDisplayed()
        cameraResult = true; click("photo_camera")
        compose.waitUntil(15_000) {
            compose.onAllNodes(hasTestTag("photo_camera") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        save(); waitFor("detail_photo")
        val before = repository.observeExperiences().first().single()
        assertNotNull(before.photoPath)
        assertEquals(1, File(root, "saved").listFiles()!!.size)
        click("edit_experience"); waitFor("selected_product")
        click("photo_remove"); compose.onNodeWithTag("photo_preview").assertDoesNotExist()
        compose.onNodeWithTag("save_experience").performClick()
        waitFor("detail_product")
        assertNull(repository.getExperience(before.id)!!.photoPath)
        assertTrue(File(root, "saved").listFiles().orEmpty().isEmpty())
        assertTrue(source.exists())
    }
}
