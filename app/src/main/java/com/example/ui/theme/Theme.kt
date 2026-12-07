package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RichRollDarkScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF332B66),
    onPrimaryContainer = Color(0xFFE6E1FF),
    secondary = ActionCobalt,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1D355E),
    onSecondaryContainer = Color(0xFFD6E6FF),
    tertiary = CashMint,
    onTertiary = Color(0xFF0A2416),
    background = MidnightCanvas,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = MidnightSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = MidnightTileBorder,
    outlineVariant = Color(0xFF2D274A),
    error = DangerCoral,
    onError = Color.White
)

@Composable
fun RichRollTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RichRollDarkScheme,
        typography = RichRollTypography,
        content = content
    )
}
