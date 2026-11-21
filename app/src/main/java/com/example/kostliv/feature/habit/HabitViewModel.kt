package com.example.kostliv.feature.habit

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class HabitViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState: StateFlow<HabitUiState> = _uiState.asStateFlow()

    private val indonesianLocale = Locale.forLanguageTag("id-ID")
    private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", indonesianLocale)

    init {
        loadDummyData()
    }

    private fun loadDummyData() {
        val today = LocalDate.now()
        val mondayThisWeek = today.with(DayOfWeek.MONDAY)

        val last7Days = (0L..6L).map { today.minusDays(it) }.toSet()
        val last5Days = (0L..4L).map { today.minusDays(it) }.toSet()
        val last3Days = (1L..3L).map { today.minusDays(it) }.toSet()

        val initialList = listOf(
            HabitItem(
                id = "1",
                title = "Minum 8 gelas air",
                frequencyText = "Setiap hari",
                selectedDays = DayOfWeek.entries.toSet(),
                completedDates = last7Days,
                targetText = "8 gelas per hari"
            ),
            HabitItem(
                id = "2",
                title = "Sarapan",
                frequencyText = "Setiap hari",
                selectedDays = DayOfWeek.entries.toSet(),
                completedDates = last5Days,
                targetText = "1 porsi"
            ),
            HabitItem(
                id = "3",
                title = "Tidur sebelum 23.00",
                frequencyText = "Setiap hari",
                selectedDays = DayOfWeek.entries.toSet(),
                completedDates = setOf(today, today.minusDays(1)),
                targetText = "Jam 22.30"
            ),
            HabitItem(
                id = "4",
                title = "Olahraga 15 menit",
                frequencyText = "Sen, Rab, Jum",
                selectedDays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
                completedDates = last3Days,
                targetText = "15 menit"
            ),
            HabitItem(
                id = "5",
                title = "Membaca buku",
                frequencyText = "Setiap hari",
                selectedDays = DayOfWeek.entries.toSet(),
                completedDates = setOf(today.minusDays(1), today.minusDays(2)),
                targetText = "10 halaman"
            )
        )

        syncState(
            allHabits = initialList,
            selectedDate = today,
            weekStart = mondayThisWeek
        )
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
        val updated = _uiState.value.allHabits.map { habit ->
            if (habit.id == id) {
                val updatedDates = if (date in habit.completedDates) {
                    habit.completedDates - date
                } else {
                    habit.completedDates + date
                }
                habit.copy(completedDates = updatedDates)
            } else {
                habit
            }
        }
        syncState(
            allHabits = updated,
            selectedDate = _uiState.value.selectedDate,
            weekStart = _uiState.value.currentWeekStart
        )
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
            it.copy(currentScreen = HabitScreenType.OVERVIEW)
        }
    }

    fun saveHabit(
        title: String,
        target: String,
        selectedDays: Set<DayOfWeek>,
        colorInt: Int = 0xFFE98FA8.toInt()
    ) {
        val validDays = selectedDays.ifEmpty { DayOfWeek.entries.toSet() }
        val frequencyText = formatFrequencyText(validDays)
        val currentHabit = _uiState.value.selectedHabit

        val updatedList = if (currentHabit != null) {
            _uiState.value.allHabits.map {
                if (it.id == currentHabit.id) {
                    it.copy(
                        title = title,
                        targetText = target,
                        frequencyText = frequencyText,
                        selectedDays = validDays,
                        colorInt = colorInt
                    )
                } else {
                    it
                }
            }
        } else {
            _uiState.value.allHabits + HabitItem(
                id = System.currentTimeMillis().toString(),
                title = title,
                frequencyText = frequencyText,
                selectedDays = validDays,
                completedDates = emptySet(),
                targetText = target,
                colorInt = colorInt
            )
        }

        syncState(
            allHabits = updatedList,
            selectedDate = _uiState.value.selectedDate,
            weekStart = _uiState.value.currentWeekStart,
            screen = HabitScreenType.OVERVIEW
        )
    }

    fun deleteHabit(id: String) {
        val updatedList = _uiState.value.allHabits.filterNot { it.id == id }
        syncState(
            allHabits = updatedList,
            selectedDate = _uiState.value.selectedDate,
            weekStart = _uiState.value.currentWeekStart,
            screen = HabitScreenType.OVERVIEW,
            clearSelectedHabit = true
        )
    }

    private fun syncState(
        allHabits: List<HabitItem>,
        selectedDate: LocalDate,
        weekStart: LocalDate,
        screen: HabitScreenType = _uiState.value.currentScreen,
        clearSelectedHabit: Boolean = false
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

    private fun formatFrequencyText(days: Set<DayOfWeek>): String {
        if (days.size == 7) return "Setiap hari"
        val ordered = DayOfWeek.entries.filter { it in days }
        return ordered.joinToString(", ") { getShortDayName(it) }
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