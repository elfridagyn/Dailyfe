package com.example.kostliv.feature.journal.model

import androidx.compose.ui.graphics.Color

enum class MoodType(
    val label: String,
    val emoji: String,
    val accentColor: Color,
    val pastelBgColor: Color
) {
    HAPPY(
        label = "Senang",
        emoji = "😊",
        accentColor = Color(0xFFE98FA8),
        pastelBgColor = Color(0xFFFDECEF)
    ),
    NORMAL(
        label = "Biasa",
        emoji = "😐",
        accentColor = Color(0xFFAFC8E8),
        pastelBgColor = Color(0xFFEDF3FA)
    ),
    TIRED(
        label = "Lelah",
        emoji = "😴",
        accentColor = Color(0xFFC8B5E8),
        pastelBgColor = Color(0xFFF2EDFA)
    ),
    STRESSED(
        label = "Stres",
        emoji = "😣",
        accentColor = Color(0xFFF4A58A),
        pastelBgColor = Color(0xFFFDF0EB)
    )
}
