package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.AccentOption

val ObsidianBg = Color(0xFF090B10)
val ObsidianDeep = Color(0xFF05070B)
val SurfaceGlass = Color(0xCC131722)
val SurfaceSolid = Color(0xFF151924)
val SurfaceElevated = Color(0xFF1F2534)
val SurfaceCard = Color(0xB8181D29)
val BorderSubtle = Color(0x26FFFFFF)
val BorderFocusedSoft = Color(0x66FFFFFF)
val TextPrimary = Color(0xFFF5F7FA)
val TextSecondary = Color(0xFFABB5C6)
val TextMuted = Color(0xFF7B8598)
val StatusGreen = Color(0xFF4ADE80)
val StatusAmber = Color(0xFFFBBF24)
val StatusRed = Color(0xFFF87171)

// Accents
val AccentAmber = Color(0xFFF4B860)
val AccentAmberOn = Color(0xFF1F1403)
val AccentAmberContainer = Color(0xFF3C2A10)

val AccentCyan = Color(0xFF67E8F9)
val AccentCyanOn = Color(0xFF052229)
val AccentCyanContainer = Color(0xFF10343D)

val AccentEmerald = Color(0xFF52E5A8)
val AccentEmeraldOn = Color(0xFF042216)
val AccentEmeraldContainer = Color(0xFF0E3727)

val AccentCoral = Color(0xFFFF8A7A)
val AccentCoralOn = Color(0xFF2B0C08)
val AccentCoralContainer = Color(0xFF421C16)

// Subtle atmospheric card tints when app has no 16:9 banner
val TileTints =
  listOf(
    Color(0xFF1C2B42),
    Color(0xFF2D223E),
    Color(0xFF1A3336),
    Color(0xFF382622),
    Color(0xFF202B3D),
    Color(0xFF2E2A1E),
    Color(0xFF1F3229),
    Color(0xFF362133),
  )

fun AccentOption.primaryColor(): Color =
  when (this) {
    AccentOption.AMBER -> AccentAmber
    AccentOption.CYAN -> AccentCyan
    AccentOption.EMERALD -> AccentEmerald
    AccentOption.CORAL -> AccentCoral
  }

fun AccentOption.onPrimaryColor(): Color =
  when (this) {
    AccentOption.AMBER -> AccentAmberOn
    AccentOption.CYAN -> AccentCyanOn
    AccentOption.EMERALD -> AccentEmeraldOn
    AccentOption.CORAL -> AccentCoralOn
  }

fun AccentOption.containerColor(): Color =
  when (this) {
    AccentOption.AMBER -> AccentAmberContainer
    AccentOption.CYAN -> AccentCyanContainer
    AccentOption.EMERALD -> AccentEmeraldContainer
    AccentOption.CORAL -> AccentCoralContainer
  }
