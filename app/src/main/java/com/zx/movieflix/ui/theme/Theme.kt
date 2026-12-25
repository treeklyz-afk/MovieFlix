package com.zx.movieflix.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.zx.movieflix.R

val PoppinsFontFamily = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
    Font(R.font.poppins_extrabold, FontWeight.ExtraBold),
)

val MovieFlixTypography = Typography(
    displayLarge = TextStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 38.sp),
    displayMedium = TextStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 32.sp),
    headlineLarge = TextStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    headlineMedium = TextStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 25.sp),
    titleLarge = TextStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 23.sp),
    titleMedium = TextStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp),
    titleSmall = TextStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    bodyLarge = TextStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Normal, fontSize = 11.5.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp),
    labelSmall = TextStyle(fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Medium, fontSize = 10.sp, lineHeight = 13.sp),
)

object AppColors {
    val Bg = Color(0xFF070511)
    val BgElevated = Color(0xFF100C21)
    val Surface = Color(0xFF17122B)
    val SurfaceSoft = Color(0xFF211B3C)
    val Border = Color(0xFF2D2550)
    val Primary = Color(0xFF7C3AED)
    val PrimaryBright = Color(0xFF9333EA)
    val PrimaryLight = Color(0xFFC084FC)
    val AccentPink = Color(0xFFEC4899)
    val Gold = Color(0xFFF59E0B)
    val GoldSoft = Color(0xFFFACC15)
    val Green = Color(0xFF22C55E)
    val Cyan = Color(0xFF22D3EE)
    val Danger = Color(0xFFEF4444)
    val TextPrimary = Color(0xFFF8F7FF)
    val TextSecondary = Color(0xFFA6A0C2)
    val TextMuted = Color(0xFF736D90)
    val NavBg = Color(0xFF0C0919)

    val PosterGradients: List<List<Color>> = listOf(
        listOf(Color(0xFF6D28D9), Color(0xFF311042), Color(0xFF070511)),
        listOf(Color(0xFFB91C1C), Color(0xFF450A0A), Color(0xFF070511)),
        listOf(Color(0xFF0369A1), Color(0xFF0C1E35), Color(0xFF070511)),
        listOf(Color(0xFFC2410C), Color(0xFF431407), Color(0xFF070511)),
        listOf(Color(0xFF0F766E), Color(0xFF082F2E), Color(0xFF070511)),
        listOf(Color(0xFFA21CAF), Color(0xFF3B0764), Color(0xFF070511)),
        listOf(Color(0xFF4338CA), Color(0xFF1E1B4B), Color(0xFF070511)),
        listOf(Color(0xFFB45309), Color(0xFF451A03), Color(0xFF070511)),
    )

    fun gradientFor(seed: String): List<Color> {
        val idx = (seed.hashCode().let { if (it == Int.MIN_VALUE) 0 else kotlin.math.abs(it) }) % PosterGradients.size
        return PosterGradients[idx]
    }
}

private val MovieFlixDarkScheme = darkColorScheme(
    primary = AppColors.Primary,
    onPrimary = Color.White,
    secondary = AppColors.PrimaryBright,
    onSecondary = Color.White,
    tertiary = AppColors.Gold,
    background = AppColors.Bg,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.BgElevated,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = AppColors.Surface,
    onSurfaceVariant = AppColors.TextSecondary,
    outline = AppColors.Border,
    error = AppColors.Danger,
)

@Composable
fun MovieFlixTheme(content: @Composable () -> Unit) {
    val currentDensity = LocalDensity.current
    val clampedDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale.coerceIn(0.88f, 1.08f)
    )
    CompositionLocalProvider(LocalDensity provides clampedDensity) {
        MaterialTheme(
            colorScheme = MovieFlixDarkScheme,
            typography = MovieFlixTypography,
            content = content
        )
    }
}
