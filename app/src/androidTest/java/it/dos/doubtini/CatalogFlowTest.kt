package it.dos.doubtini

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import it.dos.doubtini.data.DatabaseTestBase
import it.dos.doubtini.data.repository.RoomDiaryRepository
import it.dos.doubtini.data.storage.PrivatePhotoStorage
import it.dos.doubtini.domain.*
import it.dos.doubtini.ui.DoubtiniApp
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.IOException
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class CatalogFlowTest : DatabaseTestBase() {
    @get:Rule val compose = createComposeRule()
    private val token = UUID.randomUUID().toString()
    private val root = File(context.filesDir,"phase4-flow-test-$token")
    private val capture = File(context.cacheDir,"photo_capture/phase4-flow-test-$token")
    private val source = File(context.cacheDir,"phase4-flow-source-$token.png")
    private val visible = mutableStateOf(true)
    private val catalogUnavailable = MutableStateFlow(false)
    private val owner = object : ViewModelStoreOwner { override val viewModelStore = ViewModelStore() }
    private val p = product().copy(name = "Vino sintetico",producer = "Cantina fittizia")
    private val beer = Product("Birra sintetica",ProductCategory.BEER,id = id(2),createdAt = 100)
    private val unused = Product("Analcolico sintetico",ProductCategory.NON_ALCOHOLIC,id = id(3),createdAt = 100)
    private val a = venue().copy(name = "Locale Alfa sintetico")
    private val b = venue(11).copy(name = "Locale Beta sintetico")
    private val month = Calendar.getInstance()
    private fun date(day: Int, previousMonth: Boolean = false) = (month.clone() as Calendar).apply {
        set(Calendar.DAY_OF_MONTH,1)
        if (previousMonth) add(Calendar.MONTH,-1)
        set(Calendar.DAY_OF_MONTH,day); set(Calendar.HOUR_OF_DAY,12); set(Calendar.MINUTE,0)
        set(Calendar.SECOND,0); set(Calendar.MILLISECOND,0)
    }.timeInMillis
    private lateinit var fileA: File
    private lateinit var fileB: File

    @Before fun setup(): Unit = runBlocking {
        val storage = PrivatePhotoStorage(context,root,capture)
        repository = RoomDiaryRepository(database,storage)
        val persisted = repository
        val catalogRepository = object : DiaryRepository by persisted {
            override fun observeCatalog() = combine(persisted.observeCatalog(),catalogUnavailable) { snapshot, unavailable ->
                if (unavailable) throw IOException("Synthetic catalog read failure")
                snapshot
            }
        }
        val bitmap = Bitmap.createBitmap(320,200,Bitmap.Config.ARGB_8888).apply { eraseColor(Color.MAGENTA) }
        source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }; bitmap.recycle()
        suspend fun photo() = PhotoChange.Replace(storage.stage(id(99),Uri.fromFile(source)))
        repository.addExperience(experience(20,p,a,10,date(5,true)),p,a,photo())
        repository.addExperience(experience(21,p,a,4,date(2)))
        repository.addExperience(experience(22,p,a,8,date(3)))
        repository.addExperience(experience(23,p,b,10,date(4)),newVenue = b,photoChange = photo())
        repository.addExperience(experience(24,p,rating = 6,consumedAt = date(5)).copy(notes = "Nota casa sintetica"))
        repository.addExperience(experience(25,beer,a,9,date(6)),newProduct = beer)
        repository.addProduct(unused)
        fileA = File(root,"saved/${repository.getExperience(id(20))!!.photoPath}")
        fileB = File(root,"saved/${repository.getExperience(id(23))!!.photoPath}")
        compose.setContent {
            if (visible.value) CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                DoubtiniApp(repository = catalogRepository,photos = storage)
            }
        }
        waitTag("global_search")
    }
    @After fun cleanup() {
        compose.runOnIdle { visible.value = false; owner.viewModelStore.clear() }
        compose.waitForIdle()
        root.deleteRecursively(); capture.deleteRecursively(); source.delete()
    }
    private fun text(id: Int) = context.getString(id)
    private fun waitTag(tag: String) = compose.waitUntil(15_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    private fun waitText(tag: String, value: String) {
        try { compose.waitUntil(15_000) {
            compose.onAllNodes(hasTestTag(tag) and hasText(value)).fetchSemanticsNodes().isNotEmpty()
        } } catch (error: Throwable) {
            throw AssertionError("Waiting for $tag = $value\n" +
                compose.onAllNodes(isRoot(),useUnmergedTree = true).onLast().printToString(),error)
        }
    }
    private fun tab(route: String) { compose.onNodeWithTag("navigation_$route").performClick() }
    private fun click(list: String, tag: String) {
        compose.onNodeWithTag(list).performScrollToNode(hasTestTag(tag))
        compose.onNodeWithTag(tag).performClick()
    }
    private fun fill(list: String, tag: String, value: String) {
        compose.onNodeWithTag(list).performScrollToNode(hasTestTag(tag))
        compose.onNodeWithTag(tag).performTextReplacement(value); closeSoftKeyboard()
    }
    private fun back() { compose.onNodeWithContentDescription(text(R.string.navigate_back)).performClick() }
    private fun choose(tag: String, key: String) {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.onNodeWithTag("${tag}_$key").performScrollTo().performClick()
    }
    private fun openProduct() { tab("products"); waitTag("products_list"); click("products_list","product_${p.id}"); waitTag("catalog_product_name") }
    private fun openVenue() { tab("venues"); waitTag("venues_list"); click("venues_list","venue_${a.id}"); waitTag("catalog_venue_name") }
    private fun count(value: Int) = waitText("diary_result_count",context.getString(R.string.result_count,value))
    private fun review(name: String) {
        if (InstrumentationRegistry.getArguments().getString("phase4Capture") != "true") return
        compose.waitForIdle()
        // Optional local review of this isolated synthetic fixture; never a production gallery export.
        val descriptor = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(
            "screencap -p /data/local/tmp/doubtini-phase4-$name.png")
        android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }
    }

    @Test fun productCatalogSearchCategoryOrderingAndUnusedProductsAreReal(): Unit = runBlocking {
        tab("products"); waitTag("products_list")
        choose("product_sort","AVERAGE")
        compose.onNodeWithTag("products_list").performScrollToIndex(1)
        val beerTop = compose.onNodeWithTag("product_${beer.id}").fetchSemanticsNode().boundsInRoot.top
        val wineTop = compose.onNodeWithTag("product_${p.id}").fetchSemanticsNode().boundsInRoot.top
        assertTrue(beerTop < wineTop)
        fill("products_list","product_search","CANTINA")
        waitTag("product_${p.id}")
        compose.onNodeWithTag("product_${beer.id}").assertDoesNotExist()
        compose.onNodeWithTag("category_chips").performScrollToNode(hasTestTag("category_chip_BEER"))
        compose.onNodeWithTag("category_chip_BEER").performClick()
        compose.onNodeWithText(text(R.string.no_results_title)).assertIsDisplayed()
        compose.onNodeWithTag("reset_filters").performClick()
        click("products_list","product_${unused.id}")
        compose.onNodeWithTag("product_statistics_average").assertDoesNotExist()
        compose.onNodeWithTag("product_statistics_latest").assertDoesNotExist()
        compose.onNodeWithTag("product_statistics_count").assertTextEquals(context.getString(R.string.experience_count,0))
        compose.onNodeWithTag("delete_venue").assertDoesNotExist()
        assertNotNull(repository.getProduct(unused.id))
    }

    @Test fun catalogReadErrorKeepsBackNavigationAndRetryRecoversTheSavedData() {
        tab("products"); click("products_list","product_${p.id}"); waitTag("product_detail")
        catalogUnavailable.value = true
        compose.waitUntil(15_000) { compose.onAllNodesWithText(text(R.string.error_load)).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription(text(R.string.navigate_back)).performClick()
        waitTag("bottom_navigation")
        catalogUnavailable.value = false
        compose.onNodeWithText(text(R.string.retry_action)).performClick()
        waitTag("product_search")
        click("products_list","product_${p.id}")
        waitText("product_statistics_count","Esperienze: 5")
    }

    @Test fun productDetailComparesContextsAndPrefillsWithoutRequiringIdentificationAgain() {
        openProduct()
        compose.onNodeWithTag("product_statistics_average").assertTextEquals(context.getString(R.string.average_display,"3,8"))
        compose.onNodeWithTag("product_statistics_latest").assertTextEquals(context.getString(R.string.latest_display,"3,0"))
        review("product")
        compose.onNodeWithTag("product_detail").performScrollToNode(hasTestTag("context_none"))
        review("contexts")
        compose.onNodeWithTag("context_none").performClick(); count(1)
        compose.onNodeWithTag("diary_entry_${id(24)}").assertIsDisplayed()
        back(); click("product_detail","context_${a.id}"); count(3)
        back(); click("product_detail","product_history"); count(5)
        back(); click("product_detail","new_with_product"); waitTag("selected_product")
        compose.onNodeWithTag("product_query").assertTextContains(p.name)
        compose.onNodeWithTag("category_WINE").assertDoesNotExist()
        compose.onNodeWithTag("cancel_form").performClick(); waitTag("catalog_product_name")
    }

    @Test fun venueDetailShowsCountsLatestAndContextHistoryAndPrefillsVenue(): Unit = runBlocking {
        openVenue()
        compose.onNodeWithTag("venue_experience_count").assertTextEquals(context.getString(R.string.experience_count,4))
        review("venue")
        compose.onNodeWithTag("venue_detail").performScrollToNode(hasTestTag("venue_product_${p.id}"))
        review("venue_products")
        compose.onNodeWithTag("venue_product_${p.id}").performClick(); count(3)
        back(); click("venue_detail","new_with_venue")
        compose.waitUntil(15_000) { compose.onAllNodes(hasTestTag("save_experience") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("venue_query").performScrollTo().assertTextContains(a.name)
        compose.onNodeWithTag("product_query").performScrollTo().performTextInput("Cantina")
        closeSoftKeyboard(); waitTag("product_suggestion_${p.id}")
        compose.onNodeWithTag("product_suggestion_${p.id}").performClick()
        compose.onNodeWithTag("rating_10").performScrollTo().performClick()
        compose.onNodeWithTag("save_experience").performClick(); waitTag("detail_product")
        back(); waitText("venue_experience_count",context.getString(R.string.experience_count,5))
        assertEquals(6L,repository.observeProductStatistics(p.id).first().experienceCount)
        assertEquals(1L,repository.observeProductStatistics(beer.id).first().experienceCount)
    }

    @Test fun catalogRenamesKeepIdsAndAllNonNameAttributes(): Unit = runBlocking {
        openProduct(); click("product_detail","rename_product")
        compose.onNodeWithTag("rename_name").performTextReplacement(" ")
        compose.onNodeWithTag("confirm_rename").performClick()
        compose.onNodeWithText(text(R.string.error_name)).assertIsDisplayed()
        compose.onNodeWithTag("rename_name").performTextReplacement("Vino corretto sintetico"); closeSoftKeyboard()
        compose.onNodeWithTag("confirm_rename").performClick()
        waitText("catalog_product_name","Vino corretto sintetico")
        assertEquals(p.producer,repository.getProduct(p.id)!!.producer)
        back(); openVenue(); click("venue_detail","rename_venue")
        compose.onNodeWithTag("rename_name").performTextReplacement("Locale corretto sintetico"); closeSoftKeyboard()
        compose.onNodeWithTag("confirm_rename").performClick()
        waitText("catalog_venue_name","Locale corretto sintetico")
        assertEquals(a.id,repository.getExperience(id(20))!!.venueId)
        assertEquals(p.id,repository.getExperience(id(20))!!.productId)
    }

    @Test fun venueDeletionRequiresCountedConfirmationAndPreservesOtherContextsAndPhotos(): Unit = runBlocking {
        openVenue(); click("venue_detail","delete_venue")
        compose.onNodeWithTag("venue_delete_message").assertTextEquals(context.getString(R.string.delete_venue_message,4))
        compose.onNodeWithTag("cancel_delete_venue").performClick()
        assertNotNull(repository.getVenue(a.id)); assertTrue(fileA.exists())
        click("venue_detail","delete_venue"); compose.onNodeWithTag("confirm_delete_venue").performClick()
        waitTag("venues_list"); waitTag("venue_${b.id}")
        compose.onNodeWithTag("venue_${a.id}").assertDoesNotExist()
        assertNull(repository.getVenue(a.id)); assertFalse(fileA.exists()); assertTrue(fileB.exists())
        assertNotNull(repository.getProduct(p.id)); assertNotNull(repository.getProduct(beer.id))
        assertEquals(setOf(id(23),id(24)),repository.observeCatalog().first().experiences.map { it.id }.toSet())
        tab("products"); click("products_list","product_${p.id}")
        waitText("product_statistics_average",context.getString(R.string.average_display,"4,0"))
        compose.onNodeWithTag("product_statistics_count").assertTextEquals(context.getString(R.string.experience_count,2))
    }

    @Test fun diaryGroupsMonthsLoadsPrivateThumbnailsAndCombinesEveryFilter() {
        tab("diary"); count(6)
        review("diary")
        compose.onNodeWithTag("diary_list").performScrollToNode(hasTestTag("diary_entry_${id(23)}"))
        compose.waitUntil(15_000) {
            compose.onAllNodes(hasContentDescription(text(R.string.photo_thumbnail)) and
                hasAnyAncestor(hasTestTag("diary_entry_${id(23)}")),useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        val previous = SimpleDateFormat("MMMM yyyy",Locale.ITALIAN).format(java.util.Date(date(5,true)))
        compose.onNodeWithTag("diary_list").performScrollToNode(hasText(previous))
        compose.onNodeWithText(previous).assertIsDisplayed()
        click("diary_list","diary_filters")
        choose("filter_category","WINE")
        fun day(tag: String, number: Int) {
            click("diary_list",tag)
            val label = DateFormat.getDateInstance(DateFormat.FULL,Locale.getDefault()).format(java.util.Date(date(number)))
            compose.onNode(hasText(label) and hasClickAction()).performClick()
            compose.onNodeWithText(text(R.string.confirm_action)).performClick()
        }
        day("period_start",3); day("period_end",5)
        count(3)
        compose.onNodeWithTag("diary_list").performScrollToNode(hasTestTag("rating_minimum"))
        choose("rating_minimum","8"); choose("rating_maximum","10"); count(2)
        compose.onNodeWithTag("diary_list").performScrollToNode(hasTestTag("diary_venue"))
        choose("diary_venue","NONE"); count(0)
        compose.onNodeWithTag("diary_list").performScrollToNode(hasTestTag("rating_minimum"))
        choose("rating_minimum","6"); choose("rating_maximum","6"); count(1)
        fill("diary_list","diary_search","CASA"); count(1)
        fill("diary_list","diary_search","inesistente_zzz"); count(0)
        compose.onNodeWithTag("diary_list").performScrollToNode(hasTestTag("clear_diary_filters"))
        compose.onNodeWithTag("clear_diary_filters").performClick(); count(6)
    }

    @Test fun homeSearchSeparatesProductAndVenueResultsWithoutInventedRatings() {
        fill("home_list","global_search","sintetico")
        waitTag("product_${p.id}"); review("search")
        compose.onNodeWithTag("home_list").performScrollToNode(hasText(text(R.string.global_products)))
        compose.onNodeWithText(text(R.string.global_products)).assertIsDisplayed()
        compose.onNodeWithTag("home_list").performScrollToNode(hasText(text(R.string.global_venues)))
        compose.onNodeWithText(text(R.string.global_venues)).assertIsDisplayed()
        review("search_venues")
        fill("home_list","global_search","ALFA")
        waitTag("venue_${a.id}")
        compose.onNodeWithTag("product_${p.id}").assertDoesNotExist()
        click("home_list","venue_${a.id}"); waitTag("catalog_venue_name")
        back(); fill("home_list","global_search","CANTINA"); waitTag("product_${p.id}")
        click("home_list","product_${p.id}"); waitTag("catalog_product_name")
    }

    @Test fun editingAnOldExperienceUpdatesComparisonsWithoutChangingLatestConsumption(): Unit = runBlocking {
        openProduct(); click("product_detail","context_${a.id}"); count(3)
        click("diary_list","diary_entry_${id(20)}"); waitTag("detail_product")
        compose.onNodeWithTag("edit_experience").performScrollTo().performClick(); waitTag("selected_product")
        compose.onNodeWithTag("rating_2").performScrollTo().performClick()
        compose.onNodeWithTag("save_experience").performClick()
        waitText("detail_rating",context.getString(R.string.rating_display,"1"))
        back(); count(3); back()
        waitText("product_statistics_average",context.getString(R.string.average_display,"3,0"))
        compose.onNodeWithTag("product_statistics_latest").assertTextEquals(context.getString(R.string.latest_display,"3,0"))
        assertEquals(id(24),repository.observeProductStatistics(p.id).first().latestExperienceId)
    }
}
