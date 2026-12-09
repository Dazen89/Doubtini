package it.dos.doubtini

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import it.dos.doubtini.ui.DoubtiniApp
import it.dos.doubtini.ui.theme.DoubtiniTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThemeTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun automaticThemeUsesApprovedLightPalette() = assertSystemPalette(
        Configuration.UI_MODE_NIGHT_NO, Color(0xFF89531B), Color(0xFFFAF5ED),
    )

    @Test
    fun automaticThemeUsesApprovedDarkPalette() = assertSystemPalette(
        Configuration.UI_MODE_NIGHT_YES, Color(0xFFD5A05B), Color(0xFF121212),
    )

    @Test
    fun appRespondsToSystemChangesAndExplicitChoiceOverridesThem() {
        val systemDark = mutableStateOf(false)
        var effectiveDark = true
        compose.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                    if (systemDark.value) Configuration.UI_MODE_NIGHT_YES
                    else Configuration.UI_MODE_NIGHT_NO
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                DoubtiniApp(onDarkThemeChanged = { effectiveDark = it })
            }
        }
        compose.runOnIdle { assertFalse(effectiveDark) }
        compose.runOnIdle { systemDark.value = true }
        compose.runOnIdle { assertTrue(effectiveDark) }
        compose.onNodeWithContentDescription("Impostazioni").performClick()
        compose.onNodeWithText("Chiaro").performClick()
        compose.runOnIdle { assertFalse(effectiveDark) }
        compose.runOnIdle { systemDark.value = false }
        compose.onNodeWithText("Scuro").performClick()
        compose.runOnIdle { assertTrue(effectiveDark) }
        compose.onNodeWithText("Automatico (sistema)").performClick()
        compose.runOnIdle { assertFalse(effectiveDark) }
    }

    private fun assertSystemPalette(nightMode: Int, primary: Color, background: Color) {
        var actualPrimary = Color.Unspecified
        var actualBackground = Color.Unspecified
        compose.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or nightMode
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                DoubtiniTheme {
                    val scheme = MaterialTheme.colorScheme
                    SideEffect {
                        actualPrimary = scheme.primary
                        actualBackground = scheme.background
                    }
                }
            }
        }
        compose.runOnIdle {
            assertEquals(primary, actualPrimary)
            assertEquals(background, actualBackground)
        }
    }

    @Test
    fun compactScreenAndLargeTextKeepSettingsScrollableAndSelectable() {
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 2f)) {
                Box(Modifier.width(320.dp).height(480.dp)) {
                    DoubtiniApp()
                }
            }
        }
        compose.onNodeWithContentDescription("Impostazioni").performClick()
        compose.onNodeWithText("Scuro").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithText("Informazioni").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Indietro").assertIsDisplayed()
    }
}
