package it.dos.doubtini

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.assertTextContains
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val sections = listOf(
        "home" to R.string.home_empty_title,
        "products" to R.string.products_empty_title,
        "venues" to R.string.venues_empty_title,
        "diary" to R.string.diary_empty_title,
    )

    private fun text(id: Int) = compose.activity.getString(id)

    private fun pressSystemBack() {
        compose.waitForIdle()
        pressBack()
        compose.waitForIdle()
    }

    @Test
    fun fourMainDestinationsHaveDistinctEmptyStates() {
        compose.onAllNodes(isSelectable() and hasAnyAncestor(hasTestTag("bottom_navigation")))
            .assertCountEquals(4)
        sections.forEach { (route, emptyTitle) ->
            compose.onNodeWithTag("navigation_$route").performClick().assertIsSelected()
            compose.onNodeWithText(text(emptyTitle)).assertIsDisplayed()
            compose.onNodeWithContentDescription(text(R.string.new_experience)).assertIsDisplayed()
        }
    }

    @Test
    fun newExperienceReturnsToEachOriginWithUpSystemBackAndReturnButton() {
        sections.forEach { (route, emptyTitle) ->
            compose.onNodeWithTag("navigation_$route").performClick()
            repeat(3) { backMethod ->
                compose.onNodeWithContentDescription(text(R.string.new_experience)).performClick()
                compose.onNodeWithTag("bottom_navigation").assertDoesNotExist()
                compose.waitUntil(10_000) {
                    compose.onAllNodes(hasTestTag("save_experience") and androidx.compose.ui.test.isEnabled())
                        .fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithTag("product_query").assertIsDisplayed()
                when (backMethod) {
                    0 -> compose.onNodeWithContentDescription(text(R.string.navigate_back)).performClick()
                    1 -> pressSystemBack()
                    else -> compose.onNodeWithTag("cancel_form").performClick()
                }
                compose.onNodeWithTag("navigation_$route").assertIsSelected()
                compose.onNodeWithText(text(emptyTitle)).assertIsDisplayed()
            }
        }
    }

    @Test
    fun settingsAreSeparateAndThemeChoiceSurvivesNavigationAndRecreation() {
        compose.onNodeWithContentDescription(text(R.string.settings_title)).performClick()
        compose.onNodeWithTag("bottom_navigation").assertDoesNotExist()
        compose.onNodeWithContentDescription(text(R.string.new_experience)).assertDoesNotExist()
        compose.onNodeWithText(text(R.string.theme_system)).assertIsSelected()
        compose.onNodeWithText(text(R.string.theme_dark)).performClick().assertIsSelected()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText(text(R.string.theme_dark)).assertIsSelected()
        pressSystemBack()
        compose.onNodeWithTag("navigation_home").assertIsSelected()
        compose.onNodeWithContentDescription(text(R.string.settings_title)).performClick()
        compose.onNodeWithText(text(R.string.theme_dark)).assertIsSelected()
        compose.onNodeWithText(text(R.string.theme_light)).performClick().assertIsSelected()
        compose.onNodeWithText(text(R.string.theme_system)).performClick().assertIsSelected()
        compose.onNodeWithContentDescription(text(R.string.navigate_back)).performClick()
        compose.onNodeWithTag("navigation_home").assertIsSelected()
    }

    @Test
    fun tabReselectionDoesNotAddDuplicateBackStackEntries() {
        repeat(3) { compose.onNodeWithTag("navigation_products").performClick() }
        pressSystemBack()
        compose.onNodeWithTag("navigation_home").assertIsSelected()
        compose.onNodeWithTag("navigation_diary").performClick()
        compose.onNodeWithTag("navigation_venues").performClick()
        pressSystemBack()
        compose.onNodeWithTag("navigation_home").assertIsSelected()
    }

    @Test
    fun recreationKeepsNewExperienceAndItsOrigin() {
        compose.onNodeWithTag("navigation_diary").performClick()
        compose.onNodeWithContentDescription(text(R.string.new_experience)).performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasTestTag("save_experience") and androidx.compose.ui.test.isEnabled())
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("product_query").performTextInput("Bozza sintetica ricreata")
        androidx.test.espresso.Espresso.closeSoftKeyboard()
        compose.activityRule.scenario.recreate()
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasTestTag("save_experience") and androidx.compose.ui.test.isEnabled())
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("product_query").assertIsDisplayed()
        compose.onNodeWithTag("product_query").assertTextContains("Bozza sintetica ricreata")
        // Restoring focus can reopen the IME. Wait for its actual inset before testing Back;
        // Espresso's closeSoftKeyboard can race the restored input connection on API 37.
        compose.activityRule.scenario.onActivity { activity ->
            androidx.core.view.WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                .hide(androidx.core.view.WindowInsetsCompat.Type.ime())
        }
        compose.waitUntil(5_000) {
            var hidden = false
            compose.activityRule.scenario.onActivity { activity ->
                hidden = androidx.core.view.ViewCompat.getRootWindowInsets(activity.window.decorView)
                    ?.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime()) == false
            }
            hidden
        }
        pressSystemBack()
        compose.onNodeWithTag("confirm_discard").performClick()
        compose.onNodeWithTag("navigation_diary").assertIsSelected()
    }

    @Test
    fun homeShortcutsOpenTheCorrespondingSections() {
        compose.onNodeWithText(text(R.string.explore_products)).performScrollTo().performClick()
        compose.onNodeWithTag("navigation_products").assertIsSelected()
        compose.onNodeWithTag("navigation_home").performClick()
        compose.onNodeWithText(text(R.string.explore_venues)).performScrollTo().performClick()
        compose.onNodeWithTag("navigation_venues").assertIsSelected()
        compose.onNodeWithContentDescription(text(R.string.settings_title)).assertDoesNotExist()
    }
}
