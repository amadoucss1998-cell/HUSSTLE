package com.freedomstudio.hustle

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Palette: deep ink background + "sunset" brand gradient + mint for money.
val Ink = Color(0xFF09090F)
val Ink2 = Color(0xFF11111C)
val Ink3 = Color(0xFF1A1A2B)
val Violet = Color(0xFF8B5CF6)
val Pink = Color(0xFFEC4899)
val Amber = Color(0xFFF59E0B)
val Mint = Color(0xFF2DD4BF)
val Sky = Color(0xFF38BDF8)
val Rose = Color(0xFFF43F5E)
val TextHi = Color(0xFFF8F8FC)
val TextMid = Color(0xE6FFFFFF)
val TextLo = Color(0xB8FFFFFF)
val Stroke = Color(0x24FFFFFF)

val Sunset: Brush get() = Brush.linearGradient(listOf(Violet, Pink, Amber))
val SunsetV: Brush get() = Brush.verticalGradient(listOf(Violet, Pink))
val MintGrad: Brush get() = Brush.linearGradient(listOf(Color(0xFF10B981), Mint, Sky))

val Jakarta = FontFamily(
    Font(R.font.jakarta_regular, FontWeight.Normal),
    Font(R.font.jakarta_medium, FontWeight.Medium),
    Font(R.font.jakarta_semibold, FontWeight.SemiBold),
    Font(R.font.jakarta_bold, FontWeight.Bold),
    Font(R.font.jakarta_extrabold, FontWeight.ExtraBold),
)

private val base = Typography()

private val HustleType = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold),
    displayMedium = base.displayMedium.copy(fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold),
    displaySmall = base.displaySmall.copy(fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold),
    headlineLarge = base.headlineLarge.copy(fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold),
    headlineMedium = base.headlineMedium.copy(fontFamily = Jakarta, fontWeight = FontWeight.Bold),
    headlineSmall = base.headlineSmall.copy(fontFamily = Jakarta, fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontFamily = Jakarta, fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontFamily = Jakarta, fontWeight = FontWeight.SemiBold),
    titleSmall = base.titleSmall.copy(fontFamily = Jakarta, fontWeight = FontWeight.SemiBold),
    bodyLarge = base.bodyLarge.copy(fontFamily = Jakarta, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 25.sp),
    bodyMedium = base.bodyMedium.copy(fontFamily = Jakarta, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 22.sp),
    bodySmall = base.bodySmall.copy(fontFamily = Jakarta, fontWeight = FontWeight.Medium, fontSize = 13.5.sp, lineHeight = 19.sp),
    labelLarge = base.labelLarge.copy(fontFamily = Jakarta, fontWeight = FontWeight.SemiBold),
    labelMedium = base.labelMedium.copy(fontFamily = Jakarta, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
    labelSmall = base.labelSmall.copy(fontFamily = Jakarta, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
)

@Composable
fun HustleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Violet, onPrimary = Color.White,
            primaryContainer = Color(0xFF2B1D55), onPrimaryContainer = TextHi,
            secondary = Pink, onSecondary = Color.White,
            tertiary = Amber, onTertiary = Color.Black,
            background = Ink, onBackground = TextHi,
            surface = Ink2, onSurface = TextHi,
            surfaceVariant = Ink3, onSurfaceVariant = TextMid,
            surfaceContainer = Ink2, surfaceContainerHigh = Ink3, surfaceContainerHighest = Color(0xFF232338),
            outline = Color(0x33FFFFFF), outlineVariant = Stroke,
            error = Rose, onError = Color.White,
        ),
        typography = HustleType,
        content = content,
    )
}
