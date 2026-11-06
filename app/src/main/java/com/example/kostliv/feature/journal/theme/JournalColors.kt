package com.example.kostliv.feature.journal.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object JournalColors {
    // Primary Dailyfe Palette
    val RosePink = Color(0xFFE98FA8)
    val Peach = Color(0xFFF4A58A)
    val SoftPink = Color(0xFFF5B6C5)
    val LightPeach = Color(0xFFFCE0D5)
    val Background = Color(0xFFFFF7F5)
    val OverviewBackground = Color(0xFFFFF8F4)
    val DarkPlum = Color(0xFF493B45)
    val MutedPink = Color(0xFFB99DA5)

    // Additional Semantic & Neutral Colors for Journal UI
    val CardWhite = Color(0xFFFFFFFF)
    val TextMuted = Color(0xFF8E7A84)
    val BorderLight = Color(0xFFF0E5E9)
    val ChartTrack = Color(0xFFF5EBEF)

    // Gradients
    val HeaderGradient = Brush.verticalGradient(
        colors = listOf(RosePink, Peach)
    )

    val ButtonGradient = Brush.horizontalGradient(
        colors = listOf(RosePink, Peach)
    )
}
