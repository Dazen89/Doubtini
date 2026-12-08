package it.dos.doubtini.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaletteTest {
    @Test
    fun approvedWineAndGoldColorsArePreserved() {
        assertEquals(Color(0xFFFAF6F8), LightColorScheme.background)
        assertEquals(Color(0xFFF0E7EC), LightColorScheme.surface)
        assertEquals(Color(0xFF763E54), LightColorScheme.primary)
        assertEquals(Color.White, LightColorScheme.onPrimary)
        assertEquals(Color(0xFF89601F), LightColorScheme.tertiary)
        assertEquals(Color(0xFF17151B), DarkColorScheme.background)
        assertEquals(Color(0xFF29252E), DarkColorScheme.surface)
        assertEquals(Color(0xFFD8B1CA), DarkColorScheme.primary)
        assertEquals(Color(0xFF392635), DarkColorScheme.onPrimary)
        assertEquals(Color(0xFFE4B66C), DarkColorScheme.tertiary)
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
