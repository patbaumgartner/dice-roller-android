package com.patbaumgartner.android.diceroller.ui.theme

import androidx.compose.ui.graphics.Color

val BrandCyan = Color(0xFF00AFE1)
val OnBrandCyan = Color(0xFF04202B)
val BrandCyanDeep = Color(0xFF0079A3)
val BrandCyanLight = Color(0xFF66D7F5)

// Light theme — warm off-white, like the original.
val Porcelain = Color(0xFFFAF8F5)
val PorcelainRaised = Color(0xFFFFFFFF)
val Bone = Color(0xFFECF1EF)
val BoneMuted = Color(0xFF97A5A2)
val Ink = Color(0xFF14181A)
val InkMuted = Color(0xFF5C6669)

// Dark theme — deep charcoal.
val Graphite = Color(0xFF0E1211)
val GraphiteRaised = Color(0xFF161C1B)

// Derived scheme tints, shared across the fleet. They live here so Color.kt
// stays the single palette source instead of scattering hex literals through
// the scheme builders in Theme.kt.
val CyanContainer = Color(0xFFD7F3FC)
val CyanContainerDark = Color(0xFF123642)
val OutlineMuted = Color(0xFF6C797E)
val OutlineFaint = Color(0xFFCEDDE2)
val OutlineMutedDark = Color(0xFF8A9BA1)
val OutlineFaintDark = Color(0xFF3B4B51)
val SurfaceHighest = Color(0xFFE2E8E8)

// Dice accent colours (used for dice faces and pips).
val DiceRed = Color(0xFFE53935)
val DiceBlue = Color(0xFF1E88E5)
val DiceGreen = Color(0xFF43A047)
val DicePurple = Color(0xFF8E24AA)
val DiceOrange = Color(0xFFFB8C00)
val DiceTeal = Color(0xFF00897B)
val DicePink = Color(0xFFD81B60)
val DiceAmber = Color(0xFFFFB300)
val DiceIndigo = Color(0xFF3949AB)

val Coral = Color(0xFFC2603F)
val CoralLight = Color(0xFFE79274)
val CoralDeep = Color(0xFFAC4B2F)
