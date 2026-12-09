package it.dos.doubtini

import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.AdaptiveIconDrawable
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import it.dos.doubtini.data.DatabaseTestBase
import it.dos.doubtini.data.repository.RoomDiaryRepository
import it.dos.doubtini.data.storage.PrivatePhotoStorage
import it.dos.doubtini.domain.*
import it.dos.doubtini.ui.DoubtiniApp
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

/** Isolated synthetic fixtures. Screenshots are opt-in local build outputs, never user data. */
@RunWith(AndroidJUnit4::class)
class RestylingTest : DatabaseTestBase() {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val token = UUID.randomUUID().toString()
    private val root = File(context.filesDir, "restyling-test-$token")
    private val captures = File(context.cacheDir, "photo_capture/restyling-test-$token")
    private val source = File(context.cacheDir, "restyling-source-$token.png")
    private val visible = mutableStateOf(false)
    private val dark = mutableStateOf(false)
    private val large = mutableStateOf(false)
    private val preferences = SyntheticRecognitionPreferences(false)
    private val gateway = SyntheticLocationGateway()
    private val owner = object : ViewModelStoreOwner { override val viewModelStore = ViewModelStore() }
    private lateinit var storage: PrivatePhotoStorage
    private val wine = product().copy(name = "Riserva di prova", producer = "Cantina sintetica", vintage = "2024")
    private val beer = product(2).copy(name = "Birra di prova", category = ProductCategory.BEER)
    private val place = venue().copy(name = "Speakeasy sintetico", latitude = 0.0, longitude = 0.0)

    @Before fun seed(): Unit = runBlocking {
        storage = PrivatePhotoStorage(context, root, captures)
        repository = RoomDiaryRepository(database, storage)
        val bitmap = Bitmap.createBitmap(480, 640, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(android.graphics.Color.rgb(44, 39, 31))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(244, 231, 207) }
        canvas.drawRoundRect(80f, 64f, 400f, 576f, 12f, 12f, paint)
        paint.color = android.graphics.Color.rgb(42, 33, 26)
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textSize = 34f
        canvas.drawText("ETICHETTA", 240f, 180f, paint)
        canvas.drawText("SINTETICA", 240f, 230f, paint)
        paint.textSize = 24f
        canvas.drawText("Solo per test", 240f, 420f, paint)
        source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }; bitmap.recycle()
        val now = System.currentTimeMillis()
        repository.addExperience(experience(20, wine, place, 9, now), wine, place,
            PhotoChange.Replace(storage.stage(id(99), Uri.fromFile(source))))
        repository.addExperience(experience(21, wine, rating = 8, consumedAt = now - 86_400_000)
            .copy(notes = "Nota sintetica: profumo delicato, finale asciutto."))
        repository.addExperience(experience(22, beer, place, 7, now - 172_800_000), newProduct = beer)
        compose.setContent {
            if (visible.value) {
                val config = Configuration(LocalConfiguration.current).apply {
                    uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                        if (dark.value) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
                }
                val density = LocalDensity.current.density
                CompositionLocalProvider(LocalConfiguration provides config,
                    LocalDensity provides Density(density, if (large.value) 2f else 1f),
                    LocalViewModelStoreOwner provides owner) {
                    DoubtiniApp(onDarkThemeChanged = { night -> compose.activity.enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { night },
                        navigationBarStyle = SystemBarStyle.auto(0xFFFAF5ED.toInt(), 0xFF121212.toInt()) { night }) },
                        repository = repository, photos = storage,
                        locationGateway = gateway, recognitionPreferences = preferences)
                }
            }
        }
    }
    @After fun cleanup() {
        compose.runOnIdle { visible.value = false; owner.viewModelStore.clear() }
        compose.waitForIdle()
        root.deleteRecursively(); captures.deleteRecursively(); source.delete()
    }
    private fun start(isDark: Boolean = false, big: Boolean = false) {
        compose.runOnIdle { dark.value = isDark; large.value = big; visible.value = true }
        waitTag("global_search")
    }
    private fun waitTag(tag: String) = compose.waitUntil(15_000) {
        compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    }
    private fun scroll(list: String, tag: String) = compose.onNodeWithTag(list).performScrollToNode(hasTestTag(tag))
    private fun click(list: String, tag: String) { scroll(list, tag); compose.onNodeWithTag(tag).performClick() }
    private fun tab(route: String) = compose.onNodeWithTag("navigation_$route").performClick()
    private fun back() = compose.onNodeWithContentDescription(context.getString(R.string.navigate_back)).performClick()
    private fun capture(name: String) {
        if (InstrumentationRegistry.getArguments().getString("phase51Capture") != "true") return
        compose.waitForIdle()
        val descriptor = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(
            "screencap -p /data/local/tmp/doubtini-phase51-$name.png")
        android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }
    }

    @Test fun lightThemeCompleteVisualRoute() = visualRoute(false)
    @Test fun darkThemeCompleteVisualRoute() = visualRoute(true)

    @Test fun productPhotoSurvivesALaterConsumptionWithoutPhoto(): Unit = runBlocking {
        repository.addExperience(experience(23, wine, rating = 10, consumedAt = System.currentTimeMillis() + 10_000))
        start()
        tab("products"); waitTag("product_${wine.id}")
        scroll("products_list", "product_${wine.id}")
        compose.waitUntil(15_000) {
            compose.onAllNodes(hasContentDescription(context.getString(R.string.photo_thumbnail)) and
                hasAnyAncestor(hasTestTag("product_${wine.id}")), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("product_${wine.id}_statistics_latest", useUnmergedTree = true)
            .assertTextEquals(context.getString(R.string.latest_display, "5,0"))
        compose.onNodeWithTag("product_${wine.id}_statistics_count", useUnmergedTree = true)
            .assertTextEquals(context.getString(R.string.experience_count, 3))
    }
    private fun visualRoute(isDark: Boolean) {
        start(isDark)
        val theme = if (isDark) "dark" else "light"
        capture("$theme-home")
        scroll("home_list", "diary_entry_${id(20)}"); capture("$theme-home-recents")
        tab("products"); waitTag("product_${wine.id}"); capture("$theme-products")
        click("products_list", "product_${wine.id}"); waitTag("product_statistics")
        capture("$theme-product-detail")
        scroll("product_detail", "context_none"); capture("$theme-product-contexts")
        back(); tab("venues"); waitTag("venue_${place.id}"); capture("$theme-venues")
        click("venues_list", "venue_${place.id}"); waitTag("catalog_venue_name"); capture("$theme-venue-detail")
        scroll("venue_detail", "venue_product_${beer.id}"); capture("$theme-venue-products")
        back(); tab("diary"); waitTag("diary_entry_${id(20)}"); capture("$theme-diary")
        click("diary_list", "diary_filters"); capture("$theme-diary-filters")
        click("diary_list", "diary_filters")
        click("diary_list", "diary_entry_${id(20)}"); waitTag("detail_product")
        compose.onNodeWithTag("detail_rating").assertTextEquals(context.getString(R.string.rating_display, "4,5"))
        compose.waitUntil(15_000) { compose.onAllNodesWithTag("detail_photo").fetchSemanticsNodes().isNotEmpty() }
        capture("$theme-experience")
        compose.onNodeWithTag("edit_experience").performScrollTo().performClick(); waitTag("experience_editor")
        compose.onNodeWithTag("rating_9").performScrollTo().assertIsSelected(); capture("$theme-edit")
        back(); back(); tab("home")
        compose.onNodeWithContentDescription(context.getString(R.string.new_experience)).performClick()
        waitTag("save_experience")
        compose.onNodeWithTag("rating_9").performScrollTo().assertIsNotSelected(); capture("$theme-new-rating")
        compose.onNodeWithTag("photo_gallery").performScrollTo(); capture("$theme-new-photo-empty")
        back()
        compose.onNodeWithContentDescription(context.getString(R.string.settings_title)).performClick()
        capture("$theme-settings")
        compose.onNodeWithTag("recognition_switch").performScrollTo().performClick()
        back(); waitTag("home_context_venue")
        scroll("home_list", "home_context_venue"); capture("$theme-home-context")
        scroll("home_list", "home_latest_experience"); capture("$theme-home-latest")
        scroll("home_list", "home_product_${wine.id}"); capture("$theme-home-statistics")
        compose.onNodeWithTag("home_product_${wine.id}_statistics_count", useUnmergedTree = true)
            .assertTextEquals(context.getString(R.string.experience_count, 1))
    }

    @Test fun largeTextKeepsNavigationFormActionsAndUnselectedHalfStepsAccessible() {
        start(isDark = true, big = true)
        listOf("products", "venues", "diary", "home").forEach { section ->
            tab(section).assertIsSelected()
            compose.onNodeWithContentDescription(context.getString(R.string.new_experience)).assertIsDisplayed()
        }
        compose.onNodeWithContentDescription(context.getString(R.string.new_experience)).performClick()
        waitTag("save_experience")
        compose.onNodeWithTag("rating_9").performScrollTo().assertIsNotSelected().performClick().assertIsSelected()
        compose.onNodeWithTag("rating_2").performScrollTo().assertIsNotSelected()
        compose.onNodeWithTag("save_experience").assertHeightIsAtLeast(48.dp)
        compose.onNodeWithTag("save_experience").assertIsDisplayed().performClick()
        compose.onNodeWithTag("validation_summary").assertIsDisplayed()
        compose.onNodeWithTag("notes_input").performScrollTo().assertIsDisplayed()
        capture("dark-large-form")
        back(); compose.onNodeWithTag("confirm_discard").performClick()
    }

    @Test fun launcherAndLogoResourcesRenderIncludingSmallMaskedAndMonochromeIcons() {
        val icon = context.getDrawable(R.mipmap.ic_launcher)!!
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            assertTrue(icon is AdaptiveIconDrawable)
            val adaptive = icon as AdaptiveIconDrawable
            assertNotNull(adaptive.foreground)
            if (android.os.Build.VERSION.SDK_INT >= 33) assertNotNull(adaptive.monochrome)
        }
        val board = Bitmap.createBitmap(768, 320, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(board); canvas.drawColor(android.graphics.Color.LTGRAY)
        var index = 0
        for (resource in listOf(R.drawable.ic_launcher_foreground, R.drawable.ic_launcher_monochrome)) {
            val drawable = context.getDrawable(resource)!!
            val bounds = Bitmap.createBitmap(108, 108, Bitmap.Config.ARGB_8888)
            drawable.setBounds(0, 0, 108, 108); drawable.draw(Canvas(bounds))
            var colored = 0
            for (x in 0 until 108) for (y in 0 until 108) {
                if (android.graphics.Color.alpha(bounds.getPixel(x, y)) > 0) {
                    colored++
                    assertTrue("Symbol outside adaptive safe circle: $x,$y", (x - 54) * (x - 54) + (y - 54) * (y - 54) <= 33 * 33)
                }
            }
            assertTrue("Empty vector", colored > 200); bounds.recycle()
            for (size in listOf(24, 48, 108)) for (circle in listOf(true, false)) {
                val left = (index % 6) * 128f; val top = (index / 6) * 160f
                canvas.save(); canvas.translate(left + 8, top + 8)
                val path = Path().apply { if (circle) addCircle(size / 2f, size / 2f, size / 2f, Path.Direction.CW)
                    else addRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), size / 4f, size / 4f, Path.Direction.CW) }
                canvas.clipPath(path); canvas.drawColor(android.graphics.Color.rgb(18,18,18))
                drawable.setBounds(0, 0, size, size); drawable.draw(canvas); canvas.restore(); index++
            }
        }
        listOf(R.drawable.brand_full, R.drawable.brand_horizontal, R.mipmap.ic_launcher_round).forEach { res ->
            val drawable = context.getDrawable(res)!!
            val sample = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
            drawable.setBounds(0, 0, 100, 100); drawable.draw(Canvas(sample)); sample.recycle()
        }
        if (android.os.Build.VERSION.SDK_INT >= 31 && InstrumentationRegistry.getArguments().getString("phase51Capture") == "true") {
            val streams = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommandRw(
                "dd of=/data/local/tmp/doubtini-phase51-icon-masks.png")
            android.os.ParcelFileDescriptor.AutoCloseOutputStream(streams[1]).use { board.compress(Bitmap.CompressFormat.PNG, 100, it) }
            android.os.ParcelFileDescriptor.AutoCloseInputStream(streams[0]).use { it.readBytes() }
            val size = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(
                "stat -c %s /data/local/tmp/doubtini-phase51-icon-masks.png")
            val bytes = android.os.ParcelFileDescriptor.AutoCloseInputStream(size).bufferedReader().use { it.readText().trim().toInt() }
            assertTrue("Missing icon review image", bytes > 100)
        }
        board.recycle()
        assertTrue(context.assets.open("licenses/Inter-OFL.txt").bufferedReader().use { it.readText() }.contains("SIL OPEN FONT LICENSE"))
        assertTrue(context.assets.open("licenses/PlayfairDisplay-OFL.txt").bufferedReader().use { it.readText() }.contains("SIL OPEN FONT LICENSE"))
    }
}
