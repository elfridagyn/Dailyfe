package com.example.kostliv.feature.habit

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HabitViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState: StateFlow<HabitUiState> = _uiState.asStateFlow()

    init {
        loadDummyData()
    }

    private fun loadDummyData() {
        val initialList = listOf(
            HabitItem("1", "Minum 8 gelas air", "Setiap hari", streakDays = 7, isCompletedToday = true, targetText = "8 gelas per hari"),
            HabitItem("2", "Sarapan", "Setiap hari", streakDays = 5, isCompletedToday = true, targetText = "1 porsi"),
            HabitItem("3", "Tidur sebelum 23.00", "Setiap hari", streakDays = 4, isCompletedToday = true, targetText = "Jam 22.30"),
            HabitItem("4", "Olahraga 15 menit", "3 kali seminggu", streakDays = 3, isCompletedToday = false, targetText = "15 menit"),
            HabitItem("5", "Membaca buku", "Setiap hari", streakDays = 2, isCompletedToday = false, targetText = "10 halaman")
        )
        updateState(initialList)
    }

    fun selectDay(dayNumber: String) {
        _uiState.update { it.copy(selectedDateNumber = dayNumber) }
    }

    fun toggleCheckHabit(id: String) {
        val updated = _uiState.value.habits.map { habit ->
            if (habit.id == id) {
                val newStatus = !habit.isCompletedToday
                val newStreak = if (newStatus) habit.streakDays + 1 else (habit.streakDays - 1).coerceAtLeast(0)
                habit.copy(isCompletedToday = newStatus, streakDays = newStreak)
            } else habit
        }
        updateState(updated)
    }

    fun selectHabitForDetail(habit: HabitItem) {
        _uiState.update { it.copy(selectedHabit = habit, currentScreen = HabitScreenType.DETAIL) }
    }

    fun openAddForm() {
        _uiState.update { it.copy(selectedHabit = null, currentScreen = HabitScreenType.FORM_ADD) }
    }

    fun openEditForm(habit: HabitItem) {
        _uiState.update { it.copy(selectedHabit = habit, currentScreen = HabitScreenType.FORM_EDIT) }
    }

    fun navigateBackToOverview() {
        _uiState.update { it.copy(currentScreen = HabitScreenType.OVERVIEW) }
    }

    fun saveHabit(title: String, target: String, frequency: String, colorInt: Int = 0xFFE98FA8.toInt()) {
        val currentHabit = _uiState.value.selectedHabit
        val updatedList = if (currentHabit != null) {
            _uiState.value.habits.map {
                if (it.id == currentHabit.id) it.copy(title = title, targetText = target, frequencyText = frequency, colorInt = colorInt) else it
            }
        } else {
            _uiState.value.habits + HabitItem(
                id = System.currentTimeMillis().toString(),
                title = title,
                frequencyText = frequency,
                streakDays = 0,
                targetText = target,
                isCompletedToday = false,
                colorInt = colorInt
            )
        }
        updateState(updatedList)
        navigateBackToOverview()
    }

    fun deleteHabit(id: String) {
        val updatedList = _uiState.value.habits.filterNot { it.id == id }
        updateState(updatedList)
        navigateBackToOverview()
    }

    private fun updateState(list: List<HabitItem>) {
        val completed = list.count { it.isCompletedToday }
        _uiState.update {
            it.copy(
                habits = list,
                completedCount = completed,
                totalCount = list.size
            )
        }
    }
}