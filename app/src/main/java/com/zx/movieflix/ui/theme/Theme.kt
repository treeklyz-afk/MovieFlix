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
    // True OLED Cinema Dark + Signature Crimson Red palette
    val Bg = Color(0xFF050507)
    val BgElevated = Color(0xFF0D0D12)
    val Surface = Color(0xFF131319)
    val SurfaceSoft = Color(0xFF1D1D26)
    val Border = Color(0xFF282834)
    val Primary = Color(0xFFE50914)
    val PrimaryBright = Color(0xFFFF1E2D)
    val PrimaryLight = Color(0xFFFF5C66)
    val AccentPink = Color(0xFFEC4899)
    val Gold = Color(0xFFF59E0B)
    val GoldSoft = Color(0xFFFACC15)
    val Green = Color(0xFF22C55E)
    val Cyan = Color(0xFF22D3EE)
    val Danger = Color(0xFFEF4444)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF9CA3AF)
    val TextMuted = Color(0xFF6B7280)
    val NavBg = Color(0xFF16161E)

    val PosterGradients: List<List<Color>> = listOf(
        listOf(Color(0xFF7F1D1D), Color(0xFF2A090B), Color(0xFF050507)),
        listOf(Color(0xFF1E3A5F), Color(0xFF0B1524), Color(0xFF050507)),
        listOf(Color(0xFF581C87), Color(0xFF1F0A33), Color(0xFF050507)),
        listOf(Color(0xFF9A3412), Color(0xFF311106), Color(0xFF050507)),
        listOf(Color(0xFF115E59), Color(0xFF062422), Color(0xFF050507)),
        listOf(Color(0xFF3730A3), Color(0xFF13113A), Color(0xFF050507)),
        listOf(Color(0xFF831843), Color(0xFF2D0817), Color(0xFF050507)),
        listOf(Color(0xFF854D0E), Color(0xFF2A1805), Color(0xFF050507)),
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
