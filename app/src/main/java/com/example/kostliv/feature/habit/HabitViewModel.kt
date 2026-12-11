package com.example.kostliv.feature.habit

import com.example.kostliv.data.ActionType
import com.example.kostliv.data.ActivityNotificationManager
import com.example.kostliv.data.NotificationCategory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class HabitViewModel(
    private val repo: HabitRepository = HabitRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState: StateFlow<HabitUiState> = _uiState.asStateFlow()

    private val indonesianLocale = Locale.forLanguageTag("id-ID")
    private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", indonesianLocale)

    private var loadJob: Job? = null

    init {
        syncState(
            allHabits = emptyList(),
            selectedDate = LocalDate.now(),
            weekStart = LocalDate.now().with(DayOfWeek.MONDAY)
        )
        loadHabits()
    }

    fun loadHabits() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.getHabits()
                .onSuccess { list ->
                    syncState(
                        allHabits = list,
                        selectedDate = _uiState.value.selectedDate,
                        weekStart = _uiState.value.currentWeekStart,
                        isLoading = false,
                        errorMessage = null
                    )
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.toFriendlyMessage()
                        )
                    }
                }
        }
    }

    fun selectDate(date: LocalDate) {
        syncState(
            allHabits = _uiState.value.allHabits,
            selectedDate = date,
            weekStart = _uiState.value.currentWeekStart
        )
    }

    fun previousWeek() {
        val newWeekStart = _uiState.value.currentWeekStart.minusWeeks(1)
        val newSelectedDate = _uiState.value.selectedDate.minusWeeks(1)
        syncState(
            allHabits = _uiState.value.allHabits,
            selectedDate = newSelectedDate,
            weekStart = newWeekStart
        )
    }

    fun nextWeek() {
        val newWeekStart = _uiState.value.currentWeekStart.plusWeeks(1)
        val newSelectedDate = _uiState.value.selectedDate.plusWeeks(1)
        syncState(
            allHabits = _uiState.value.allHabits,
            selectedDate = newSelectedDate,
            weekStart = newWeekStart
        )
    }

    fun toggleCheckHabit(id: String, date: LocalDate = _uiState.value.selectedDate) {
        val targetHabit = _uiState.value.allHabits.find { it.id == id } ?: return
        val willBeCompleted = date !in targetHabit.completedDates
        val previousHabits = _uiState.value.allHabits

        val optimisticList = previousHabits.map { habit ->
            if (habit.id == id) {
                val updatedDates = if (willBeCompleted) {
                    habit.completedDates + date
                } else {
                    habit.completedDates - date
                }
                habit.copy(completedDates = updatedDates)
            } else {
                habit
            }
        }

        syncState(
            allHabits = optimisticList,
            selectedDate = _uiState.value.selectedDate,
            weekStart = _uiState.value.currentWeekStart
        )

        ActivityNotificationManager.addNotification(
            title = if (willBeCompleted) "Habit Selesai" else "Habit Diperbarui",
            message = "${if (willBeCompleted) "Menyelesaikan" else "Membatalkan"} habit '${targetHabit.title}'",
            category = NotificationCategory.HABIT,
            actionType = ActionType.UPDATE
        )

        viewModelScope.launch {
            repo.setHabitCompleted(id, date, willBeCompleted)
                .onFailure { e ->
                    syncState(
                        allHabits = previousHabits,
                        selectedDate = _uiState.value.selectedDate,
                        weekStart = _uiState.value.currentWeekStart,
                        errorMessage = e.toFriendlyMessage()
                    )
                }
        }
    }

    fun selectHabitForDetail(habit: HabitItem) {
        _uiState.update {
            it.copy(
                selectedHabitId = habit.id,
                currentScreen = HabitScreenType.DETAIL
            )
        }
    }

    fun openAddForm() {
        _uiState.update {
            it.copy(
                selectedHabitId = null,
                currentScreen = HabitScreenType.FORM_ADD
            )
        }
    }

    fun openEditForm(habit: HabitItem) {
        _uiState.update {
            it.copy(
                selectedHabitId = habit.id,
                currentScreen = HabitScreenType.FORM_EDIT
            )
        }
    }

    fun navigateBackToOverview() {
        _uiState.update {
            it.copy(currentScreen = HabitScreenType.OVERVIEW, errorMessage = null)
        }
    }

    fun saveHabit(
        title: String,
        target: String,
        selectedDays: Set<DayOfWeek>,
        colorInt: Int = 0xFFE98FA8.toInt()
    ) {
        if (title.isBlank()) return
        val validDays = selectedDays.ifEmpty { DayOfWeek.entries.toSet() }
        val currentHabit = _uiState.value.selectedHabit

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (currentHabit != null) {
                repo.updateHabit(
                    id = currentHabit.id,
                    title = title,
                    targetText = target,
                    selectedDays = validDays,
                    colorInt = colorInt
                )
            } else {
                repo.addHabit(
                    title = title,
                    targetText = target,
                    selectedDays = validDays,
                    colorInt = colorInt
                )
            }

            result
                .onSuccess {
                    ActivityNotificationManager.addNotification(
                        title = if (currentHabit != null) "Habit Diubah" else "Habit Ditambahkan",
                        message = "${if (currentHabit != null) "Mengubah" else "Menambahkan"} habit '$title'",
                        category = NotificationCategory.HABIT,
                        actionType = if (currentHabit != null) ActionType.EDIT else ActionType.ADD
                    )
                    _uiState.update { it.copy(currentScreen = HabitScreenType.OVERVIEW) }
                    loadHabits()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.toFriendlyMessage()
                        )
                    }
                }
        }
    }

    fun deleteHabit(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.deleteHabit(id)
                .onSuccess {
                    ActivityNotificationManager.addNotification(
                        title = "Habit Dihapus",
                        message = "Menghapus habit",
                        category = NotificationCategory.HABIT,
                        actionType = ActionType.DELETE
                    )
                    _uiState.update {
                        it.copy(
                            currentScreen = HabitScreenType.OVERVIEW,
                            selectedHabitId = null
                        )
                    }
                    loadHabits()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.toFriendlyMessage()
                        )
                    }
                }
        }
    }

    private fun syncState(
        allHabits: List<HabitItem>,
        selectedDate: LocalDate,
        weekStart: LocalDate,
        screen: HabitScreenType = _uiState.value.currentScreen,
        clearSelectedHabit: Boolean = false,
        isLoading: Boolean = _uiState.value.isLoading,
        errorMessage: String? = _uiState.value.errorMessage
    ) {
        val weekDays = (0L..6L).map { offset ->
            val date = weekStart.plusDays(offset)
            DaySelector(
                date = date,
                dayName = getShortDayName(date.dayOfWeek),
                dateNumber = date.dayOfMonth.toString()
            )
        }

        val visibleForDate = allHabits.filter { it.isScheduledFor(selectedDate) }
        val completedForDate = visibleForDate.count { it.isCompletedOn(selectedDate) }

        val endOfWeek = weekStart.plusDays(6)
        val rangeLabel = if (weekStart.month == endOfWeek.month) {
            "${weekStart.dayOfMonth} - ${endOfWeek.dayOfMonth} ${endOfWeek.format(monthYearFormatter)}"
        } else {
            "${weekStart.dayOfMonth} ${weekStart.format(DateTimeFormatter.ofPattern("MMM", indonesianLocale))} - ${endOfWeek.dayOfMonth} ${endOfWeek.format(monthYearFormatter)}"
        }

        _uiState.update {
            it.copy(
                isLoading = isLoading,
                errorMessage = errorMessage,
                allHabits = allHabits,
                visibleHabits = visibleForDate,
                weekDays = weekDays,
                weekRangeLabel = rangeLabel,
                completedCount = completedForDate,
                totalCount = visibleForDate.size,
                selectedDate = selectedDate,
                currentWeekStart = weekStart,
                currentScreen = screen,
                selectedHabitId = if (clearSelectedHabit) null else it.selectedHabitId
            )
        }
    }

    private fun getShortDayName(day: DayOfWeek): String {
        return when (day) {
            DayOfWeek.MONDAY -> "Sen"
            DayOfWeek.TUESDAY -> "Sel"
            DayOfWeek.WEDNESDAY -> "Rab"
            DayOfWeek.THURSDAY -> "Kam"
            DayOfWeek.FRIDAY -> "Jum"
            DayOfWeek.SATURDAY -> "Sab"
            DayOfWeek.SUNDAY -> "Min"
        }
    }
}

private fun Throwable.toFriendlyMessage(): String {
    val msg = message.orEmpty()
    return when {
        this is IOException -> "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
        msg.contains("Silakan login", ignoreCase = true) -> msg
        msg.contains("row-level security", ignoreCase = true) -> "Akses ditolak. Pastikan Anda sudah login."
        else -> "Terjadi kesalahan: ${msg.ifBlank { "Silakan coba lagi." }}"
    }
}