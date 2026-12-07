package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.game.model.ColorGroup

// Core Midnight Indigo Palette (RichRoll dark tabletop aesthetic)
val MidnightCanvas = Color(0xFF120F1F)
val MidnightBoardCenter = Color(0xFF161327)
val MidnightSurface = Color(0xFF1E1A33)
val MidnightSurfaceElevated = Color(0xFF282344)
val MidnightTile = Color(0xFF26213F)
val MidnightTileBorder = Color(0xFF3A3361)

// Luminous Accents
val ElectricViolet = Color(0xFF7C6CF6)
val ElectricVioletBright = Color(0xFF9B8CFF)
val ActionCobalt = Color(0xFF3B82F6)
val ActionCobaltDark = Color(0xFF2563EB)
val NeonGoLime = Color(0xFFA3E635)
val CashMint = Color(0xFF4ADE80)
val TreasureAmber = Color(0xFFF59E0B)
val SurprisePink = Color(0xFFEC4899)
val UtilityTeal = Color(0xFF0EA5E9)
val AirportSlate = Color(0xFF64748B)
val DangerCoral = Color(0xFFEF4444)
val GoldCrown = Color(0xFFFACC15)

val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFFB6B0D2)
val TextMuted = Color(0xFF7E77A1)

// 6 Expressive Player Colors (Gold, Orchid, Mint, Sky, Coral, Tangerine)
val PlayerPalette = listOf(
    Color(0xFFFACC15), // 0: Sunbeam Gold
    Color(0xFFE879F9), // 1: Orchid Pink
    Color(0xFF5EEAD4), // 2: Mint Cyan
    Color(0xFF38BDF8), // 3: Electric Sky
    Color(0xFFFB7185), // 4: Coral Rose
    Color(0xFFFB923C)  // 5: Sunset Orange
)

fun playerColor(colorId: Int): Color =
    PlayerPalette[((colorId % PlayerPalette.size) + PlayerPalette.size) % PlayerPalette.size]

fun groupColor(group: ColorGroup): Color = when (group) {
    ColorGroup.BRAZIL -> Color(0xFF22C55E)
    ColorGroup.ISRAEL -> Color(0xFF38BDF8)
    ColorGroup.ITALY -> Color(0xFFEC4899)
    ColorGroup.GERMANY -> Color(0xFFF97316)
    ColorGroup.CHINA -> Color(0xFFEF4444)
    ColorGroup.FRANCE -> Color(0xFFEAB308)
    ColorGroup.UK -> Color(0xFF10B981)
    ColorGroup.USA -> Color(0xFF6366F1)
    ColorGroup.AIRPORT -> Color(0xFF94A3B8)
    ColorGroup.UTILITY -> Color(0xFF22D3EE)
    ColorGroup.NONE -> ElectricViolet
}
