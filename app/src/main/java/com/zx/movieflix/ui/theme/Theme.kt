package com.zx.movieflix.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

object AppColors {
    val Bg = Color(0xFF090714)
    val BgElevated = Color(0xFF120F24)
    val Surface = Color(0xFF19152E)
    val SurfaceSoft = Color(0xFF211C3B)
    val Border = Color(0xFF2B244B)
    val Primary = Color(0xFF7C3AED)
    val PrimaryBright = Color(0xFF9333EA)
    val PrimaryLight = Color(0xFFC084FC)
    val Gold = Color(0xFFF59E0B)
    val GoldSoft = Color(0xFFFACC15)
    val Green = Color(0xFF22C55E)
    val Danger = Color(0xFFEF4444)
    val TextPrimary = Color(0xFFF8F7FF)
    val TextSecondary = Color(0xFF9E99B8)
    val TextMuted = Color(0xFF6E6989)
    val NavBg = Color(0xFF0D0A1B)

    val PosterGradients: List<List<Color>> = listOf(
        listOf(Color(0xFF6D28D9), Color(0xFF311042), Color(0xFF090714)),
        listOf(Color(0xFFB91C1C), Color(0xFF450A0A), Color(0xFF090714)),
        listOf(Color(0xFF0369A1), Color(0xFF0C1E35), Color(0xFF090714)),
        listOf(Color(0xFFC2410C), Color(0xFF431407), Color(0xFF090714)),
        listOf(Color(0xFF0F766E), Color(0xFF082F2E), Color(0xFF090714)),
        listOf(Color(0xFFA21CAF), Color(0xFF3B0764), Color(0xFF090714)),
        listOf(Color(0xFF4338CA), Color(0xFF1E1B4B), Color(0xFF090714)),
        listOf(Color(0xFFB45309), Color(0xFF451A03), Color(0xFF090714)),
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
    // Clamp system font scaling so dense media cards, badges, and bottom nav
    // stay crisp and responsive on every phone screen width & font setting.
    val currentDensity = LocalDensity.current
    val clampedDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale.coerceIn(0.88f, 1.08f)
    )
    CompositionLocalProvider(LocalDensity provides clampedDensity) {
        MaterialTheme(
            colorScheme = MovieFlixDarkScheme,
            content = content
        )
    }
}
