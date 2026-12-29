package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AccentTheme

data class VibeAccentPalette(
    val primary: Color,
    val secondary: Color,
    val glow: Color
)

val LocalVibeAccent = staticCompositionLocalOf {
    VibeAccentPalette(
        primary = ElectricPurple,
        secondary = VibrantOrchid,
        glow = Color(0xFF6B21A8)
    )
}

fun accentPaletteFor(theme: AccentTheme): VibeAccentPalette = when (theme) {
    AccentTheme.PURPLE -> VibeAccentPalette(ElectricPurple, VibrantOrchid, Color(0xFF6B21A8))
    AccentTheme.MAGENTA -> VibeAccentPalette(NeonPink, Color(0xFFC026D3), Color(0xFF831843))
    AccentTheme.AMBER -> VibeAccentPalette(SunsetAmber, WarmPeach, Color(0xFF78350F))
    AccentTheme.EMERALD -> VibeAccentPalette(EmeraldMint, Color(0xFF14B8A6), Color(0xFF065F46))
    AccentTheme.CYAN -> VibeAccentPalette(ElectricCyan, Color(0xFF3B82F6), Color(0xFF155E75))
}

val VibeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun VibeTheme(
    accentTheme: AccentTheme = AccentTheme.PURPLE,
    content: @Composable () -> Unit
) {
    val palette = accentPaletteFor(accentTheme)
    val colorScheme = darkColorScheme(
        primary = palette.primary,
        onPrimary = Color.White,
        primaryContainer = palette.glow,
        onPrimaryContainer = TextPrimary,
        secondary = palette.secondary,
        onSecondary = Color.White,
        secondaryContainer = SurfaceCardElevated,
        onSecondaryContainer = TextPrimary,
        tertiary = WarmPeach,
        background = ObsidianBg,
        onBackground = TextPrimary,
        surface = SurfaceDark,
        onSurface = TextPrimary,
        surfaceVariant = SurfaceCard,
        onSurfaceVariant = TextSecondary,
        outline = SurfaceGlassStroke,
        error = HeartCrimson,
        onError = Color.White
    )

    CompositionLocalProvider(LocalVibeAccent provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VibeTypography,
            shapes = VibeShapes,
            content = content
        )
    }
}
