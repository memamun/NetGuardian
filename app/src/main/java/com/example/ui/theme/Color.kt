package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ==========================================
// Centralized Material 3 Design System Colors
// ==========================================

// Brand palette: graphite + deep teal. Brand (action) is kept separate
// from status colours (protected green / blocked coral / warning amber),
// following premium privacy-app practice: colour means state, not decoration.
val SleekPrimary = Color(0xFF0E7C86)
val SleekPrimaryContainer = Color(0xFFD7F0F2)
val SleekOnPrimaryContainer = Color(0xFF07333A)
val SleekPrimaryText = Color(0xFF07333A)
val SleekBodyText = Color(0xFF141A1C)
val SleekMutedText = Color(0xFF5B666B)

// Light Surfaces & Outlines (M3 Tone-based Containers)
val SleekBackground = Color(0xFFF7F8F7)
val SleekSurface = Color(0xFFFFFFFF)
val SleekSurfaceVariant = Color(0xFFEEF2F1)
val SleekCardBackground = Color(0xFFEEF2F1)
val SleekBorder = Color(0xFFD8DEDC)
val SleekDivider = Color(0x66D8DEDC)

val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFFFFFFF)
val LightSurfaceContainer = Color(0xFFEEF2F1)
val LightSurfaceContainerHigh = Color(0xFFE6ECEA)
val LightSurfaceContainerHighest = Color(0xFFDCE5E2)

// Dark Theme Surfaces & Outlines (Slate Obsidian & Deep Navy)
val DarkBackground = Color(0xFF0B1114)
val DarkSurface = Color(0xFF121A1E)
val DarkSurfaceVariant = Color(0xFF1B262B)
val DarkSurfaceElevated = Color(0xFF223137)
val DarkCardBackground = Color(0xFF172126)
val DarkBorder = Color(0xFF2C3A40)
val DarkDivider = Color(0xFF243238)

val DarkSurfaceContainerLowest = Color(0xFF080D0F)
val DarkSurfaceContainerLow = Color(0xFF172126)
val DarkSurfaceContainer = Color(0xFF172126)
val DarkSurfaceContainerHigh = Color(0xFF1E2A30)
val DarkSurfaceContainerHighest = Color(0xFF243238)

// Scrim (32% opacity per M3 specification)
val M3Scrim = Color(0x52000000)

// Dark Theme Primary & Secondary
val DarkPrimary = Color(0xFF5FD3DC)
val DarkOnPrimary = Color(0xFF04333A)
val DarkPrimaryContainer = Color(0xFF0B3D44)
val DarkOnPrimaryContainer = Color(0xFFD2F4F6)

val DarkSecondary = Color(0xFF9FC6C9)
val DarkOnSecondary = Color(0xFF123A3E)
val DarkSecondaryContainer = Color(0xFF1D3438)
val DarkOnSecondaryContainer = Color(0xFFD9ECEB)

// Dark Theme Text Colors
val DarkTextPrimary = Color(0xFFEDF3F2)
val DarkTextSecondary = Color(0xFFC7D2D0)
val DarkTextMuted = Color(0xFF93A5A3)

// Semantic Security & Protection Status Tokens
// 1. Safe / Active / Allowed
// Darkened from 0xFF0E8A54 (4.39:1 on white) so small success text and
// white-on-success buttons clear WCAG AA 4.5:1 (now 5.39:1 on white).
val LightSafeGreen = Color(0xFF0B7A4B)
val LightSuccessContainer = Color(0xFFD1FAE5)
val LightOnSuccessContainer = Color(0xFF065F46)

val DarkSafeGreen = Color(0xFF34D399)
val DarkSuccessContainer = Color(0xFF093E23)
val DarkOnSuccessContainer = Color(0xFFA7F3D0)

// 2. Blocked / Error / Attention
val SleekBlockedRed = Color(0xFFC2413A)
val SleekBlockedContainer = Color(0xFFFFDAD6)
val SleekOnBlockedContainer = Color(0xFF410002)

val DarkBlockedRed = Color(0xFFFF6B6B)
val DarkBlockedContainer = Color(0xFF4A1015)
val DarkOnBlockedContainer = Color(0xFFFFDAD6)

// 3. Allowed Blue (Network Active)
val SleekAllowedBlue = Color(0xFF0E7C86)
val SleekAllowedContainer = Color(0xFFD7F0F2)
val SleekAllowedGreen = LightSafeGreen

val DarkAllowedContainer = Color(0xFF0B3D44)
val DarkOnAllowedContainer = Color(0xFFD2F4F6)

// 4. Warning / Attention Needed
// Darkened from 0xFFD97706 (3.19:1 on white, 2.86:1 on its container) so
// warning text/buttons clear WCAG AA 4.5:1 (now 5.02:1 on white).
val StatusWarningAmber = Color(0xFFB45309)
val LightWarningContainer = Color(0xFFFEF3C7)
val LightOnWarningContainer = Color(0xFF78350F)

val DarkWarningAmber = Color(0xFFFBBF24)
val DarkWarningContainer = Color(0xFF4D2A00)
val DarkOnWarningContainer = Color(0xFFFEF08A)

// Compatibility & Aliases
val DarkSleekBg = DarkBackground
val DarkSleekSurface = DarkSurface
val DarkSleekCard = DarkSurfaceVariant
val DarkSleekBorder = DarkBorder
val DarkSleekPrimary = DarkPrimary
val DarkSleekPrimaryContainer = DarkPrimaryContainer

val CyanElectric = SleekPrimary
val CyanGlow = SleekPrimaryContainer
val CyanDeep = Color(0xFF09565E)

val IndigoSoft = Color(0xFFA8E0E4)
val IndigoDeep = SleekPrimary
val IndigoMuted = Color(0xFF07333A)

val StatusSafeGreen = LightSafeGreen
val StatusBlockedRed = SleekBlockedRed
val SleekInactiveContainer = Color(0xFFEDF1F0)




// My design decision (not in M3): brand-specific control outlines, distinct from
// the lower-contrast card/divider palette.
val LightControlOutline = Color(0xFF74777F)
val DarkControlOutline = Color(0xFF8993A3)
