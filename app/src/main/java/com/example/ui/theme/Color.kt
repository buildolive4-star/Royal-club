package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Royal Vibe Luxury Palette
val BgMidnight = Color(0xFF090817)
val PrimaryDark = Color(0xFF120D29)
val SecondaryPurple = Color(0xFF281451)
val RoyalPurple = Color(0xFF7038DB)
val LuxuryGold = Color(0xFFFFD36A)
val BrightGold = Color(0xFFFFE594)
val DarkGold = Color(0xFFB88632)
val NeonPink = Color(0xFFFF4FAD)
val PremiumBlue = Color(0xFF1B5B9D)

// Surfaces & Glassmorphism
val GlassSurface = Color(0xCC160F33)
val GlassSurfaceElevated = Color(0xE622154C)
val GlassBorderPurple = Color(0x669B6BFF)
val GlassBorderGold = Color(0x99FFD36A)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFC5BBE3)
val TextMuted = Color(0xFF8C7FB3)

// Status & Medals
val LiveCrimson = Color(0xFFFF2E63)
val EmeraldOnline = Color(0xFF2EE59D)
val SilverMedal = Color(0xFFDCE6F7)
val BronzeMedal = Color(0xFFE08C52)
val DangerRed = Color(0xFFFF4D6D)

// Reusable Luxury Brushes
val GoldLinearBrush = Brush.horizontalGradient(
    colors = listOf(Color(0xFFFFE28A), Color(0xFFFFC145), Color(0xFFD99326))
)

val PurpleNeonBrush = Brush.horizontalGradient(
    colors = listOf(Color(0xFF7038DB), Color(0xFFB935D9), Color(0xFFFF4FAD))
)

val RoyalBackdropBrush = Brush.verticalGradient(
    colors = listOf(Color(0xFF140B33), Color(0xFF0B081C), Color(0xFF090817))
)

val GoldBorderBrush = Brush.linearGradient(
    colors = listOf(Color(0xFFFFE594), Color(0xFFB88632), Color(0xFFFFD36A))
)
