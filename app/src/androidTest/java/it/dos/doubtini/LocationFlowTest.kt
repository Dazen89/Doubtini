package it.dos.doubtini

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.SystemClock
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.*
import androidx.activity.result.contract.*
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.core.app.ActivityOptionsCompat
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import it.dos.doubtini.data.DatabaseTestBase
import it.dos.doubtini.data.repository.RoomDiaryRepository
import it.dos.doubtini.data.storage.PrivatePhotoStorage
import it.dos.doubtini.domain.*
import it.dos.doubtini.ui.DoubtiniApp
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class LocationFlowTest : DatabaseTestBase() {
    @get:Rule val compose = createComposeRule()
    private val token = UUID.randomUUID().toString()
    private val root = File(context.filesDir,"synthetic-location-ui-$token")
    private val captures = File(context.cacheDir,"photo_capture/synthetic-location-ui-$token")
    private val source = File(context.cacheDir,"synthetic-location-$token.png")
    private val visible = mutableStateOf(true)
    private val gateway = SyntheticLocationGateway()
    private val preferences = SyntheticRecognitionPreferences(true)
    private var permissionRequests = 0
    private val owner = object : ViewModelStoreOwner { override val viewModelStore = ViewModelStore() }
    private val lifecycleOwner = object : LifecycleOwner {
        val registry = LifecycleRegistry(this)
        override val lifecycle: Lifecycle = registry
    }
    private val resultOwner = object : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I,O> onLaunch(requestCode: Int, contract: ActivityResultContract<I,O>, input: I, options: ActivityOptionsCompat?) {
                check(contract is ActivityResultContracts.RequestMultiplePermissions)
                permissionRequests++
                @Suppress("UNCHECKED_CAST") val permissions = input as Array<String>
                assertEquals(setOf(android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_COARSE_LOCATION),permissions.toSet())
                dispatchResult(requestCode,permissions.associateWith { false })
            }
        }
    }
    private val p = product().copy(name = "Vino sintetico geografico")
    private val a = venue().copy(name = "Locale A sintetico",latitude = 0.0,longitude = 0.0)
    private val b = venue(11).copy(name = "Locale B sintetico",latitude = 0.0,longitude = 0.0001)

    @Before fun setup(): Unit = runBlocking {
        val storage = PrivatePhotoStorage(context,root,captures)
        repository = RoomDiaryRepository(database,storage)
        val bitmap = Bitmap.createBitmap(320,200,Bitmap.Config.ARGB_8888).apply { eraseColor(Color.MAGENTA) }
        source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }; bitmap.recycle()
        repository.addExperience(experience(20,p,a,10,1000),p,a)
        repository.addExperience(experience(21,p,a,4,2000).copy(notes = "Nota sintetica locale"),
            photoChange = PhotoChange.Replace(storage.stage(id(99),Uri.fromFile(source))))
        repository.addExperience(experience(22,p,rating = 10,consumedAt = 3000))
        compose.runOnIdle { lifecycleOwner.registry.currentState = Lifecycle.State.RESUMED }
        compose.setContent {
            if (visible.value) CompositionLocalProvider(LocalViewModelStoreOwner provides owner,
                LocalLifecycleOwner provides lifecycleOwner,LocalActivityResultRegistryOwner provides resultOwner) {
                DoubtiniApp(repository = repository,photos = storage,locationGateway = gateway,recognitionPreferences = preferences)
            }
        }
        waitTag("global_search")
    }
    @After fun cleanup() {
        compose.runOnIdle { visible.value = false; owner.viewModelStore.clear(); lifecycleOwner.registry.currentState = Lifecycle.State.DESTROYED }
        compose.waitForIdle(); root.deleteRecursively(); captures.deleteRecursively(); source.delete()
    }
    private fun text(id: Int) = context.getString(id)
    private fun waitTag(tag: String) = compose.waitUntil(15_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    private fun clickHome(tag: String) {
        compose.onNodeWithTag("home_list").performScrollToNode(hasTestTag(tag)); compose.onNodeWithTag(tag).performClick()
    }
    private fun click(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()
    private fun fill(tag: String,value: String) {
        compose.onNodeWithTag(tag).performScrollTo().performTextReplacement(value); closeSoftKeyboard()
    }
    private fun back() = compose.onNodeWithContentDescription(text(R.string.navigate_back)).performClick()
    private fun openEditor() {
        compose.onNodeWithContentDescription(text(R.string.new_experience)).performClick()
        compose.waitUntil(15_000) { compose.onAllNodes(hasTestTag("save_experience") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
    }
    private fun selectProduct() {
        fill("product_query","Vino"); waitTag("product_suggestion_${p.id}"); click("product_suggestion_${p.id}"); click("rating_9")
    }
    private fun newVenue() { fill("venue_query","Locale nuovo sintetico"); click("new_venue_action") }
    private fun waitHomeMessage(resource: Int) {
        compose.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_location"))
        compose.waitUntil(15_000) { compose.onAllNodesWithText(text(resource)).fetchSemanticsNodes().isNotEmpty() }
    }
    private fun review(name: String) {
        val args = InstrumentationRegistry.getArguments()
        val prefix = when {
            args.getString("phase5Capture") == "true" -> "phase5"
            args.getString("phase51Capture") == "true" -> "phase51-location"
            else -> return
        }
        compose.waitForIdle()
        val descriptor = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(
            "screencap -p /data/local/tmp/doubtini-$prefix-$name.png")
        android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }
    }

    @Test fun contextualHomeUsesVenueStatisticsLatestPhotoAndNoteAndSuggestionCanBeRemoved(): Unit = runBlocking {
        waitTag("home_context_venue")
        compose.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_context_venue")); review("context")
        compose.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_product_${p.id}"))
        compose.onNodeWithTag("home_product_${p.id}_statistics_average",useUnmergedTree = true).assertTextEquals(context.getString(R.string.context_average,"3,5"))
        compose.onNodeWithTag("home_product_${p.id}_statistics_latest",useUnmergedTree = true).assertTextEquals(context.getString(R.string.context_latest,"2,0"))
        compose.onNodeWithTag("home_product_${p.id}_statistics_count",useUnmergedTree = true).assertTextEquals(context.getString(R.string.experience_count,2))
        compose.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_latest_experience"))
        compose.onNode(hasTestTag("diary_entry_${id(21)}") and hasAnyAncestor(hasTestTag("home_latest_experience")) and
            hasText("Nota sintetica locale")).assertIsDisplayed()
        compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription(text(R.string.photo_thumbnail)),useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        clickHome("home_open_venue"); waitTag("catalog_venue_name"); back()
        clickHome("home_new_at_venue"); waitTag("suggested_venue")
        compose.onNodeWithTag("venue_query").performScrollTo().assertTextContains(a.name)
        click("no_venue_action"); compose.onNodeWithTag("suggested_venue").assertDoesNotExist()
        selectProduct(); compose.onNodeWithTag("save_experience").performClick(); waitTag("detail_product")
        val saved = repository.observeExperiences().first().maxBy { it.createdAt }
        assertNull(saved.venueId); assertEquals(a,repository.getVenue(a.id))
    }
    @Test fun nearbyVenuesRequireManualChoiceAndSuggestedVenueCanBeChanged(): Unit = runBlocking {
        repository.addVenue(b)
        waitHomeMessage(R.string.geo_multiple)
        review("multiple")
        compose.onNodeWithTag("home_context_venue").assertDoesNotExist()
        clickHome("candidate_${b.id}"); waitTag("home_context_venue")
        clickHome("home_new_at_venue"); waitTag("suggested_venue")
        click("no_venue_action"); fill("venue_query","Locale A"); click("venue_suggestion_${a.id}")
        compose.onNodeWithTag("venue_query").assertTextContains(a.name)
        compose.onNodeWithTag("suggested_venue").assertDoesNotExist()
    }
    @Test fun newVenueCanAttachRemoveAndPersistCoordinatesWithoutUpdatingAnExistingVenue(): Unit = runBlocking {
        preferences.value.value = false
        compose.onNodeWithTag("navigation_diary").performClick(); openEditor(); selectProduct(); newVenue()
        click("capture_venue_coordinates"); waitTag("venue_coordinates_attached")
        click("remove_venue_coordinates"); compose.onNodeWithTag("venue_coordinates_attached").assertDoesNotExist()
        click("capture_venue_coordinates"); waitTag("venue_coordinates_attached"); review("coordinates")
        compose.onNodeWithTag("save_experience").performClick(); waitTag("detail_product")
        val created = repository.observeVenues().first().single { it.id != a.id }
        assertEquals(0.0,created.latitude!!,0.0); assertEquals(0.0,created.longitude!!,0.0)
        assertEquals(a,repository.getVenue(a.id))
    }
    @Test fun deniedPermissionIsOnlyRequestedOnTapAndNeverBlocksManualSaving(): Unit = runBlocking {
        gateway.access = LocationPermission.NONE
        clickHome("refresh_location"); waitHomeMessage(R.string.geo_permission_required)
        assertEquals(0,permissionRequests)
        clickHome("grant_location_permission"); waitHomeMessage(R.string.geo_denied)
        review("denied")
        assertEquals(1,permissionRequests)
        compose.onNodeWithTag("navigation_diary").performClick(); openEditor(); selectProduct(); newVenue()
        click("capture_venue_coordinates"); assertEquals(2,permissionRequests)
        compose.onNodeWithTag("save_experience").performClick(); waitTag("detail_product")
        assertNull(repository.observeVenues().first().single { it.id != a.id }.latitude)
    }
    @Test fun turningRecognitionOffPersistsTheChoiceAndLeavesManualSearchAvailable() {
        waitTag("home_context_venue")
        compose.onNodeWithContentDescription(text(R.string.settings_title)).performClick()
        click("recognition_switch")
        compose.waitUntil(15_000) { !preferences.value.value }
        back(); waitTag("global_search")
        val calls = gateway.calls.get()
        compose.runOnIdle { lifecycleOwner.registry.currentState = Lifecycle.State.CREATED }
        compose.runOnIdle { lifecycleOwner.registry.currentState = Lifecycle.State.RESUMED }
        compose.onNodeWithTag("home_context_venue").assertDoesNotExist()
        compose.onNodeWithTag("home_list").performScrollToNode(hasTestTag("global_search"))
        compose.onNodeWithTag("global_search").performTextReplacement("Locale A"); closeSoftKeyboard()
        waitTag("venue_${a.id}"); assertEquals(calls,gateway.calls.get())
    }
    @Test fun staleAndImpreciseFixesAreShownSeparatelyFromNoCandidates() {
        waitTag("home_context_venue")
        gateway.next = { LocationFix(0.0,0.0,500.0,SystemClock.elapsedRealtimeNanos()) }
        clickHome("refresh_location"); waitHomeMessage(R.string.geo_imprecise)
        gateway.next = { LocationFix(0.0,0.0,10.0,SystemClock.elapsedRealtimeNanos() - LocationPolicy.MAX_AGE_NANOS - 1_000_000_000) }
        clickHome("refresh_location"); waitHomeMessage(R.string.geo_stale)
        gateway.next = { LocationFix(1.0,1.0,10.0,SystemClock.elapsedRealtimeNanos()) }
        clickHome("refresh_location"); waitHomeMessage(R.string.geo_no_candidates)
    }
    @Test fun lifecycleBindingCancelsRequestsWhenTheAppStopsAndRefreshesOnReturn() {
        waitTag("home_context_venue")
        gateway.next = { awaitCancellation() }
        clickHome("refresh_location"); waitHomeMessage(R.string.geo_checking)
        compose.runOnIdle { lifecycleOwner.registry.currentState = Lifecycle.State.CREATED }
        compose.waitUntil(15_000) { gateway.canceled.get() == 1 }
        val count = gateway.calls.get()
        gateway.next = { LocationFix(0.0,0.0,10.0,SystemClock.elapsedRealtimeNanos()) }
        compose.runOnIdle { lifecycleOwner.registry.currentState = Lifecycle.State.RESUMED }
        waitTag("home_context_venue"); assertEquals(count + 1,gateway.calls.get())
    }
}
