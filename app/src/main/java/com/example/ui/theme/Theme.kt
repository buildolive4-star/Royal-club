package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RoyalDarkColorScheme = darkColorScheme(
    primary = LuxuryGold,
    onPrimary = PrimaryDark,
    primaryContainer = SecondaryPurple,
    onPrimaryContainer = LuxuryGold,
    secondary = RoyalPurple,
    onSecondary = TextPrimary,
    secondaryContainer = Color(0xFF331B66),
    onSecondaryContainer = TextPrimary,
    tertiary = NeonPink,
    onTertiary = TextPrimary,
    background = BgMidnight,
    onBackground = TextPrimary,
    surface = PrimaryDark,
    onSurface = TextPrimary,
    surfaceVariant = GlassSurface,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorderPurple,
    error = DangerRed,
    onError = TextPrimary
)

private val RoyalAmethystColorScheme = RoyalDarkColorScheme.copy(
    background = Color(0xFF140B33),
    surface = Color(0xFF1D1147),
    primaryContainer = Color(0xFF3A1D73)
)

@Composable
fun RoyalVibeTheme(
    royalAmethystMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val scheme = if (royalAmethystMode) RoyalAmethystColorScheme else RoyalDarkColorScheme
    MaterialTheme(
        colorScheme = scheme,
        typography = RoyalTypography,
        content = content
    )
}
