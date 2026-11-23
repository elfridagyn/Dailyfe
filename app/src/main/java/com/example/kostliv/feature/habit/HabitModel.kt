package com.example.kostliv.feature.habit

import androidx.compose.runtime.Immutable
import java.time.DayOfWeek
import java.time.LocalDate

enum class HabitScreenType {
    OVERVIEW, DETAIL, FORM_ADD, FORM_EDIT
}

@Immutable
data class HabitItem(
    val id: String,
    val title: String,
    val frequencyText: String,
    val selectedDays: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val completedDates: Set<LocalDate> = emptySet(),
    val targetText: String = "8 gelas per hari",
    val colorInt: Int = 0xFFE98FA8.toInt()
) {
    fun isScheduledFor(date: LocalDate): Boolean {
        return date.dayOfWeek in selectedDays
    }

    fun isCompletedOn(date: LocalDate): Boolean {
        return date in completedDates
    }

    fun calculateCurrentStreak(referenceDate: LocalDate = LocalDate.now()): Int {
        if (completedDates.isEmpty()) return 0
        var streak = 0
        var checkDate = if (referenceDate in completedDates) referenceDate else referenceDate.minusDays(1)
        while (checkDate in completedDates) {
            streak++
            checkDate = checkDate.minusDays(1)
        }
        return streak
    }

    fun calculateLongestStreak(): Int {
        if (completedDates.isEmpty()) return 0
        val sortedDates = completedDates.sorted()
        var maxStreak = 1
        var currentStreak = 1
        for (i in 1 until sortedDates.size) {
            if (sortedDates[i] == sortedDates[i - 1].plusDays(1)) {
                currentStreak++
                if (currentStreak > maxStreak) maxStreak = currentStreak
            } else {
                currentStreak = 1
            }
        }
        return maxStreak
    }
}

@Immutable
data class DaySelector(
    val date: LocalDate,
    val dayName: String,
    val dateNumber: String
)

@Immutable
data class HabitUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val allHabits: List<HabitItem> = emptyList(),
    val visibleHabits: List<HabitItem> = emptyList(),
    val weekDays: List<DaySelector> = emptyList(),
    val weekRangeLabel: String = "",
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val selectedHabitId: String? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val currentWeekStart: LocalDate = LocalDate.now().with(DayOfWeek.MONDAY),
    val currentScreen: HabitScreenType = HabitScreenType.OVERVIEW
) {
    val selectedHabit: HabitItem?
        get() = allHabits.find { it.id == selectedHabitId }
}