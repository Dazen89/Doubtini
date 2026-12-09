package it.dos.doubtini

import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Fresh emulator installation, as for NavigationTest; never run on the owner's phone. */
@RunWith(AndroidJUnit4::class)
class RestylingEmptyTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    @Test fun forcedThemesKeepAllEmptySectionsAndSearchAccessible() {
        val sections = listOf("home" to R.string.home_empty_title, "products" to R.string.products_empty_title,
            "venues" to R.string.venues_empty_title, "diary" to R.string.diary_empty_title)
        listOf("Scuro" to "dark", "Chiaro" to "light").forEach { (choice, theme) ->
            compose.onNodeWithTag("navigation_home").performClick()
            compose.onNodeWithContentDescription("Impostazioni").performClick()
            compose.onNodeWithText(choice).performScrollTo().performClick().assertIsSelected()
            compose.onNodeWithContentDescription("Indietro").performClick()
            sections.forEach { (section, title) ->
                compose.onNodeWithTag("navigation_$section").performClick().assertIsSelected()
                compose.onNodeWithText(compose.activity.getString(title)).assertIsDisplayed()
                compose.onNodeWithContentDescription("Nuova esperienza").assertIsDisplayed()
                if (InstrumentationRegistry.getArguments().getString("phase51Capture") == "true") {
                    compose.waitForIdle()
                    val fd = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(
                        "screencap -p /data/local/tmp/doubtini-phase51-$theme-empty-$section.png")
                    ParcelFileDescriptor.AutoCloseInputStream(fd).use { it.readBytes() }
                }
            }
        }
        compose.onNodeWithTag("navigation_home").performClick()
        compose.onNodeWithTag("global_search").performScrollTo().assertIsDisplayed()
    }
}
