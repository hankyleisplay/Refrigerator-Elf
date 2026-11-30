package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core Brand Palette (Japanese-Nordic Warm Cream & Lake Teal)
val TealPrimary = Color(0xFF0F766E)
val TealLight = Color(0xFF14B8A6)
val TealGlowDark = Color(0xFF2DD4BF)
val SoftTealContainer = Color(0xFFE6F7F4)

val WarmCreamBg = Color(0xFFFAF8F5)
val WarmCardWhite = Color(0xFFFFFFFF)
val WarmSurfaceSubtle = Color(0xFFF3F1EC)

val DarkSlateBg = Color(0xFF0F171A)
val DarkSlateCard = Color(0xFF172328)
val DarkSlateSubtle = Color(0xFF203037)

val TerracottaAccent = Color(0xFFE07A5F)
val TerracottaSoft = Color(0xFFFDECE7)
val OrangeSecondary = Color(0xFFF97316)

// Status Semantic Colors
val FreshGreen = Color(0xFF10B981)
val ExpiringAmber = Color(0xFFD97706)
val ExpiredRed = Color(0xFFE11D48)

val FreezerBlue = Color(0xFF0284C7)
val PantryPlum = Color(0xFF7C3AED)

@Immutable
data class FridgeExtendedColors(
    val cardElevated: Color,
    val subtleSurface: Color,
    val cardBorder: Color,
    val freshContainer: Color,
    val onFreshContainer: Color,
    val expiringContainer: Color,
    val onExpiringContainer: Color,
    val expiredContainer: Color,
    val onExpiredContainer: Color,
    val coldZoneContainer: Color,
    val onColdZoneContainer: Color,
    val freezerZoneContainer: Color,
    val onFreezerZoneContainer: Color,
    val pantryZoneContainer: Color,
    val onPantryZoneContainer: Color,
    val spiritCardBg: Color,
    val spiritCardBorder: Color,
    val spiritBubbleBg: Color,
    val onSpiritBubble: Color,
    val toastBg: Color,
    val toastBorder: Color,
    val onToast: Color
)

val LightFridgeExtendedColors = FridgeExtendedColors(
    cardElevated = WarmCardWhite,
    subtleSurface = WarmSurfaceSubtle,
    cardBorder = Color(0xFFE6E4DF),
    freshContainer = Color(0xFFE6F9F1),
    onFreshContainer = Color(0xFF065F46),
    expiringContainer = Color(0xFFFEF3C7),
    onExpiringContainer = Color(0xFF92400E),
    expiredContainer = Color(0xFFFFE4E8),
    onExpiredContainer = Color(0xFF9F1239),
    coldZoneContainer = Color(0xFFE0F7F4),
    onColdZoneContainer = Color(0xFF0F766E),
    freezerZoneContainer = Color(0xFFE0F2FE),
    onFreezerZoneContainer = Color(0xFF0369A1),
    pantryZoneContainer = Color(0xFFF3E8FF),
    onPantryZoneContainer = Color(0xFF6D28D9),
    spiritCardBg = Color(0xFFFFFCF7),
    spiritCardBorder = Color(0xFFF5DFB8),
    spiritBubbleBg = Color(0xFFF3FAF8),
    onSpiritBubble = Color(0xFF134E4A),
    toastBg = Color(0xFF134E4A),
    toastBorder = Color(0xFF2DD4BF),
    onToast = Color(0xFFF0FDFA)
)

val DarkFridgeExtendedColors = FridgeExtendedColors(
    cardElevated = DarkSlateCard,
    subtleSurface = DarkSlateSubtle,
    cardBorder = Color(0xFF283A42),
    freshContainer = Color(0xFF0B3B2E),
    onFreshContainer = Color(0xFF6EE7B7),
    expiringContainer = Color(0xFF422C08),
    onExpiringContainer = Color(0xFFFCD34D),
    expiredContainer = Color(0xFF451220),
    onExpiredContainer = Color(0xFFFDA4AF),
    coldZoneContainer = Color(0xFF113D3A),
    onColdZoneContainer = Color(0xFF5EEAD4),
    freezerZoneContainer = Color(0xFF10324A),
    onFreezerZoneContainer = Color(0xFF7DD3FC),
    pantryZoneContainer = Color(0xFF2E1B4B),
    onPantryZoneContainer = Color(0xFFD8B4FE),
    spiritCardBg = Color(0xFF1A282E),
    spiritCardBorder = Color(0xFF2E4750),
    spiritBubbleBg = Color(0xFF123332),
    onSpiritBubble = Color(0xFFCCFBF1),
    toastBg = Color(0xFF1E3A3A),
    toastBorder = Color(0xFF2DD4BF),
    onToast = Color(0xFFECFDF5)
)

val LocalFridgeColors = staticCompositionLocalOf { LightFridgeExtendedColors }
