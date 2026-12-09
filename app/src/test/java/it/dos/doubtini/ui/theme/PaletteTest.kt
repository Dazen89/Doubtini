package it.dos.doubtini.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaletteTest {
    @Test
    fun approvedMidnightAmberColorsArePreserved() {
        assertEquals(Color(0xFFFAF5ED), LightColorScheme.background)
        assertEquals(Color(0xFFF1E7DA), LightColorScheme.surface)
        assertEquals(Color(0xFF89531B), LightColorScheme.primary)
        assertEquals(Color.White, LightColorScheme.onPrimary)
        assertEquals(Color(0xFF89531B), LightColorScheme.tertiary)
        assertEquals(Color(0xFF121212), DarkColorScheme.background)
        assertEquals(Color(0xFF211F1C), DarkColorScheme.surface)
        assertEquals(Color(0xFFD5A05B), DarkColorScheme.primary)
        assertEquals(Color(0xFF121212), DarkColorScheme.onPrimary)
        assertEquals(Color(0xFFD5A05B), DarkColorScheme.tertiary)
    }

    @Test
    fun textAndSelectionColorsMeetNormalTextContrastInBothThemes() {
        listOf(LightColorScheme, DarkColorScheme).forEach { scheme ->
            textPairs(scheme).forEach { (foreground, background) ->
                val a = foreground.luminance()
                val b = background.luminance()
                val contrast = (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
                assertTrue("Contrast $contrast for $foreground on $background", contrast >= 4.5f)
            }
        }
    }

    @Test
    fun controlsAndAllUsedTextRolesHaveSufficientContrast() {
        listOf(LightColorScheme, DarkColorScheme).forEach { s ->
            val text = listOf(s.onSecondary to s.secondary, s.onTertiaryContainer to s.tertiaryContainer,
                s.onError to s.error, s.onErrorContainer to s.errorContainer,
                s.inverseOnSurface to s.inverseSurface, s.primary to s.surface,
                s.primary to s.primaryContainer, s.onSurfaceVariant to s.surfaceContainerHighest,
                s.onSurface to s.surfaceContainerHigh)
            text.forEach { (front, back) -> assertContrast(front, back, 4.5f) }
            listOf(s.background, s.surface, s.primaryContainer).forEach { surface ->
                assertContrast(s.outline, surface, 3f)
            }
        }
    }

    private fun assertContrast(front: Color, back: Color, minimum: Float) {
        val ratio = (maxOf(front.luminance(), back.luminance()) + .05f) /
            (minOf(front.luminance(), back.luminance()) + .05f)
        assertTrue("Contrast $ratio < $minimum for $front on $back", ratio >= minimum)
    }

    private fun textPairs(s: ColorScheme) = listOf(
        s.onBackground to s.background,
        s.onSurface to s.background,
        s.onSurface to s.surface,
        s.onSurfaceVariant to s.surface,
        s.onSurfaceVariant to s.background,
        s.primary to s.background,
        s.onPrimary to s.primary,
        s.onPrimaryContainer to s.primaryContainer,
        s.onSecondaryContainer to s.secondaryContainer,
        s.onTertiary to s.tertiary,
        s.tertiary to s.background,
    )
}
