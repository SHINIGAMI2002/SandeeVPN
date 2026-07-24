package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Primary Palette: Ink-on-Paper Manga
val PaperBackground = Color(0xFFF4F1EA) // Off-white paper
val PaperSurface = Color(0xFFFAF8F5)    // Slightly lighter panel paper
val PaperSurfaceVariant = Color(0xFFEBE7DF) // Secondary panel paper

val InkBlack = Color(0xFF121212)       // Pure black ink
val InkDark = Color(0xFF242424)        // Dark ink
val InkHairline = Color(0xFF444444)    // Detail stroke
val InkMuted = Color(0xFF686868)       // Muted text/lines

// Single Spot Color: Live / Active states ONLY
val SpotRed = Color(0xFFE63946)        // Crimson vermilion spot color
val SpotRedBg = Color(0xFFFFECEC)      // Active paper tint

// Aliases for compatibility
val DarkBackground = PaperBackground
val DarkSurface = PaperSurface
val DarkSurfaceVariant = PaperSurfaceVariant

val NeonCyan = SpotRed
val NeonCyanDim = SpotRed
val EmeraldGreen = SpotRed
val ElectricPurple = InkBlack
val WarningCoral = SpotRed
val WarningOrange = SpotRed

val TextPrimary = InkBlack
val TextSecondary = InkDark
val TextMuted = InkMuted

val CardBorder = InkBlack
val GlowingCyan = Color(0x30E63946)
val GlowingGreen = Color(0x30E63946)
val GlowingRed = Color(0x30E63946)
