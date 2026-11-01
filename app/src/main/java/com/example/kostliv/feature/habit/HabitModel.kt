package com.example.kostliv.feature.habit

enum class HabitScreenType {
    OVERVIEW, DETAIL, FORM_ADD, FORM_EDIT
}

data class HabitItem(
    val id: String,
    val title: String,
    val frequencyText: String,
    val streakDays: Int,
    val isCompletedToday: Boolean = false,
    val targetText: String = "8 gelas per hari",
    val colorInt: Int = 0xFFE98FA8.toInt() // Menggunakan Int ARGB
)

data class DaySelector(
    val dayName: String,
    val dateNumber: String
)

data class HabitUiState(
    val habits: List<HabitItem> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val selectedHabit: HabitItem? = null,
    val selectedDateNumber: String = "8",
    val currentScreen: HabitScreenType = HabitScreenType.OVERVIEW
)