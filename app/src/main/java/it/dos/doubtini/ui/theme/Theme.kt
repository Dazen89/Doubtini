package it.dos.doubtini.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

internal val DarkColorScheme = darkColorScheme(
    primary = DarkWine,
    onPrimary = Color(0xFF392635),
    primaryContainer = Color(0xFF543345),
    onPrimaryContainer = Color(0xFFF5D6E8),
    secondary = Color(0xFFD3BEC9),
    onSecondary = Color(0xFF392D35),
    secondaryContainer = Color(0xFF4D3D47),
    onSecondaryContainer = Color(0xFFF0DBE6),
    tertiary = DarkGold,
    onTertiary = Color(0xFF422D09),
    tertiaryContainer = Color(0xFF5C431B),
    onTertiaryContainer = Color(0xFFFFDEAA),
    background = DarkBackground,
    onBackground = Color(0xFFEDE0E7),
    surface = DarkSurface,
    onSurface = Color(0xFFEDE0E7),
    surfaceVariant = Color(0xFF4E424A),
    onSurfaceVariant = Color(0xFFD1C2CB),
    outline = Color(0xFF9A8D96),
    outlineVariant = Color(0xFF4E424A),
    surfaceDim = DarkBackground,
    surfaceBright = Color(0xFF3B353E),
    surfaceContainerLowest = Color(0xFF120F15),
    surfaceContainerLow = Color(0xFF211D25),
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = Color(0xFF332E37),
    surfaceContainerHighest = Color(0xFF3E3842),
    inverseSurface = LightSurface,
    inverseOnSurface = Color(0xFF352C32),
    inversePrimary = Wine,
    surfaceTint = DarkWine,
)

internal val LightColorScheme = lightColorScheme(
    primary = Wine,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF1D8E4),
    onPrimaryContainer = Color(0xFF3D1D2B),
    secondary = Color(0xFF6D5765),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEEDDE6),
    onSecondaryContainer = Color(0xFF362832),
    tertiary = LightGold,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF7E0BA),
    onTertiaryContainer = Color(0xFF362300),
    background = LightBackground,
    onBackground = Color(0xFF261E24),
    surface = LightSurface,
    onSurface = Color(0xFF261E24),
    surfaceVariant = Color(0xFFE8DCE3),
    onSurfaceVariant = Color(0xFF54464F),
    outline = Color(0xFF85747F),
    outlineVariant = Color(0xFFD5C5CF),
    surfaceDim = Color(0xFFE4D9DF),
    surfaceBright = LightBackground,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7EFF3),
    surfaceContainer = LightSurface,
    surfaceContainerHigh = Color(0xFFECE1E7),
    surfaceContainerHighest = Color(0xFFE6DBE1),
    inverseSurface = DarkSurface,
    inverseOnSurface = LightSurface,
    inversePrimary = DarkWine,
    surfaceTint = Wine,
)

@Composable
fun DoubtiniTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // Keep the approved identity, including on devices that support dynamic colors.
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}
