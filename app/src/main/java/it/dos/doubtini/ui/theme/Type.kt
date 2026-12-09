package it.dos.doubtini.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import it.dos.doubtini.R

// Unmodified static TTFs: offline, including API 24. Copyright/OFL in assets/licenses.
val Editorial = FontFamily(Font(R.font.playfair_regular), Font(R.font.playfair_bold, FontWeight.Bold))
val Interface = FontFamily(Font(R.font.inter_regular), Font(R.font.inter_semibold, FontWeight.SemiBold))
private fun editorial(size: Int, line: Int) = TextStyle(fontFamily = Editorial,
    fontSize = size.sp, lineHeight = line.sp, letterSpacing = 0.sp)
private fun interfaceStyle(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = Interface, fontSize = size.sp, lineHeight = line.sp,
        fontWeight = weight, letterSpacing = 0.sp, fontFeatureSettings = "tnum")

val Typography = Typography(
    displayLarge = editorial(48, 56), displayMedium = editorial(40, 48), displaySmall = editorial(36, 44),
    headlineLarge = editorial(32, 40), headlineMedium = editorial(28, 36), headlineSmall = editorial(24, 32),
    titleLarge = editorial(22, 30), titleMedium = interfaceStyle(16, 24, FontWeight.SemiBold),
    titleSmall = interfaceStyle(14, 20, FontWeight.SemiBold),
    bodyLarge = interfaceStyle(16, 24), bodyMedium = interfaceStyle(14, 22), bodySmall = interfaceStyle(12, 18),
    labelLarge = interfaceStyle(14, 20, FontWeight.SemiBold),
    labelMedium = interfaceStyle(12, 18, FontWeight.SemiBold), labelSmall = interfaceStyle(11, 16, FontWeight.SemiBold),
)
