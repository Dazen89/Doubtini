package it.dos.doubtini.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal val DarkColorScheme = darkColorScheme(
    primary = Amber, onPrimary = Midnight,
    primaryContainer = Color(0xFF49351F), onPrimaryContainer = Ivory,
    // Wine is a decorative accent/container, never small text on Midnight.
    secondary = Wine, onSecondary = Ivory,
    secondaryContainer = Wine, onSecondaryContainer = Ivory,
    tertiary = Amber, onTertiary = Midnight,
    tertiaryContainer = Color(0xFF49351F), onTertiaryContainer = Ivory,
    background = Midnight, onBackground = Ivory,
    surface = DarkSurface, onSurface = Ivory,
    surfaceVariant = Color(0xFF36312A), onSurfaceVariant = Color(0xFFC9BDAA),
    outline = Color(0xFF9B8B76), outlineVariant = Color(0xFF51483D),
    surfaceDim = Midnight, surfaceBright = Color(0xFF3B352D),
    surfaceContainerLowest = Color(0xFF0D0D0D), surfaceContainerLow = Color(0xFF191816),
    surfaceContainer = DarkSurface, surfaceContainerHigh = Color(0xFF2B2823),
    surfaceContainerHighest = Color(0xFF36312A),
    inverseSurface = LightSurface, inverseOnSurface = LightInk, inversePrimary = LightAmber,
    surfaceTint = Amber,
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6), scrim = Color.Black,
)

internal val LightColorScheme = lightColorScheme(
    primary = LightAmber, onPrimary = Color.White,
    primaryContainer = Color(0xFFF0D7B5), onPrimaryContainer = Color(0xFF432A12),
    secondary = Wine, onSecondary = Color.White,
    secondaryContainer = Color(0xFFEEDBDD), onSecondaryContainer = Color(0xFF43282E),
    tertiary = LightAmber, onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF0D7B5), onTertiaryContainer = Color(0xFF432A12),
    background = LightBackground, onBackground = LightInk,
    surface = LightSurface, onSurface = LightInk,
    surfaceVariant = Color(0xFFE5D9C9), onSurfaceVariant = Color(0xFF645443),
    outline = Color(0xFF8A755D), outlineVariant = Color(0xFFD0BEA7),
    surfaceDim = Color(0xFFE1D6C8), surfaceBright = LightBackground,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF6EEE3),
    surfaceContainer = LightSurface, surfaceContainerHigh = Color(0xFFEADFD0),
    surfaceContainerHighest = Color(0xFFE3D7C6),
    inverseSurface = DarkSurface, inverseOnSurface = Ivory, inversePrimary = Amber,
    surfaceTint = LightAmber,
    error = Color(0xFFBA1A1A), onError = Color.White,
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002), scrim = Color.Black,
)

val DoubtiniShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp), small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(20.dp), extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun DoubtiniTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography, shapes = DoubtiniShapes, content = content)
}
