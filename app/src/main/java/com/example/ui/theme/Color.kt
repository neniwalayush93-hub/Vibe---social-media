package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Obsidian / Deep Violet Dark Palette (matched to reference screenshots)
val ObsidianBg = Color(0xFF0B0714)
val DeepPlumBg = Color(0xFF1A0D2E)
val MidnightViolet = Color(0xFF281145)
val SurfaceDark = Color(0xFF161122)
val SurfaceCard = Color(0xFF1F1830)
val SurfaceCardElevated = Color(0xFF2A2140)
val SurfaceGlass = Color(0xFF251B3A).copy(alpha = 0.78f)
val SurfaceGlassStroke = Color(0xFFFFFFFF).copy(alpha = 0.12f)
val NavPillBg = Color(0xFF241E2E).copy(alpha = 0.94f)

val TextPrimary = Color(0xFFF7F5FF)
val TextSecondary = Color(0xFFB5AACB)
val TextMuted = Color(0xFF7E7396)

// Signature Accents
val ElectricPurple = Color(0xFFA855F7)
val VibrantOrchid = Color(0xFFC026D3)
val SoftLavender = Color(0xFFBFA8FF)
val NeonPink = Color(0xFFEC4899)
val WarmPeach = Color(0xFFFDBA74)
val SunsetAmber = Color(0xFFF59E0B)
val EmeraldMint = Color(0xFF10B981)
val ElectricCyan = Color(0xFF06B6D4)
val HeartCrimson = Color(0xFFFF4D6D)
val LiveBadgePurple = Color(0xFF9333EA)

// Signature Auth Button Gradient (lavender -> peach from Screenshot #3)
val AuthGradientBrush = Brush.horizontalGradient(
    colors = listOf(Color(0xFF9B95FF), Color(0xFFD6C9F5), Color(0xFFFAB972))
)

// Subtle ambient background glow for top of Discover / Search / Profile
fun ambientScreenBrush(glowColor: Color): Brush = Brush.verticalGradient(
    colors = listOf(
        glowColor.copy(alpha = 0.42f),
        Color(0xFF190E2B),
        ObsidianBg,
        ObsidianBg
    )
)

fun bannerBrush(bannerKey: String, primary: Color, secondary: Color): Brush = when (bannerKey) {
    "royal_purple" -> Brush.horizontalGradient(listOf(Color(0xFF6D28D9), Color(0xFFA855F7), Color(0xFFEC4899)))
    "neon_pink" -> Brush.horizontalGradient(listOf(Color(0xFFBE185D), Color(0xFFEC4899), Color(0xFFFB7185)))
    "sunset_amber" -> Brush.horizontalGradient(listOf(Color(0xFF7C2D12), Color(0xFFEA580C), Color(0xFFFDBA74)))
    "ocean_cyan" -> Brush.horizontalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0284C7), Color(0xFF22D3EE)))
    "midnight_emerald" -> Brush.horizontalGradient(listOf(Color(0xFF064E3B), Color(0xFF059669), Color(0xFF34D399)))
    else -> Brush.horizontalGradient(listOf(primary, secondary))
}
