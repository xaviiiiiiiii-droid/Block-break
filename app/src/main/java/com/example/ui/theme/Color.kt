package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Deep Arcade Night Palette
val NightBgTop = Color(0xFF0C1024)
val NightBgBottom = Color(0xFF182046)
val SurfaceBoard = Color(0xFF1A2245)
val SurfaceBoardBorder = Color(0xFF2D396B)
val CellEmpty = Color(0xFF101630)
val CellEmptyBorder = Color(0xFF212B54)
val CardGlass = Color(0xFF202A54)
val CardGlassElevated = Color(0xFF283466)

// Brand & Accents
val ElectricCyan = Color(0xFF00D2FF)
val GoldenAmber = Color(0xFFFFB703)
val CoralFlame = Color(0xFFFF4D6D)
val EmeraldMint = Color(0xFF2EC4B6)
val RoyalViolet = Color(0xFF9B5DE5)
val LimeBurst = Color(0xFF8AC926)
val TangerinePop = Color(0xFFFB5607)

val TextPrimary = Color(0xFFF6F8FF)
val TextSecondary = Color(0xFFB3BEE2)
val TextMuted = Color(0xFF7D8AB8)

// Glossy Block Color Pairs (Base, Light Highlight, Deep Shadow)
data class BlockVisualPalette(
  val base: Color,
  val highlight: Color,
  val shadow: Color,
)

val BlockPalettes =
  listOf(
    BlockVisualPalette(
      base = Color(0xFFFF4D6D),
      highlight = Color(0xFFFF8FA3),
      shadow = Color(0xFFB5173B),
    ), // 0: Coral Red
    BlockVisualPalette(
      base = Color(0xFFFFB703),
      highlight = Color(0xFFFFDA6B),
      shadow = Color(0xFFC27C00),
    ), // 1: Amber Gold
    BlockVisualPalette(
      base = Color(0xFF00BBF9),
      highlight = Color(0xFF6BE0FF),
      shadow = Color(0xFF0077B6),
    ), // 2: Electric Cyan
    BlockVisualPalette(
      base = Color(0xFF2EC4B6),
      highlight = Color(0xFF78E3D8),
      shadow = Color(0xFF178076),
    ), // 3: Emerald
    BlockVisualPalette(
      base = Color(0xFF9B5DE5),
      highlight = Color(0xFFC79BF7),
      shadow = Color(0xFF632EA8),
    ), // 4: Violet
    BlockVisualPalette(
      base = Color(0xFF8AC926),
      highlight = Color(0xFFB7E868),
      shadow = Color(0xFF5A8A10),
    ), // 5: Lime
    BlockVisualPalette(
      base = Color(0xFFFB5607),
      highlight = Color(0xFFFF935C),
      shadow = Color(0xFFB03400),
    ), // 6: Tangerine
  )
