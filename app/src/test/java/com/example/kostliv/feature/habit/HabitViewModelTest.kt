package com.example.kostliv.feature.habit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class HabitViewModelTest {

    private lateinit var viewModel: HabitViewModel

    @Before
    fun setUp() {
        viewModel = HabitViewModel()
    }

    @Test
    fun initialState_loadsDummyHabitsAndCurrentWeek() {
        val state = viewModel.uiState.value
        assertEquals(5, state.allHabits.size)
        assertEquals(7, state.weekDays.size)
        assertEquals(HabitScreenType.OVERVIEW, state.currentScreen)
    }

    @Test
    fun saveHabit_withSpecificDay_onlyAppearsOnThatDayOfWeek() {
        val wednesday = LocalDate.now().with(DayOfWeek.WEDNESDAY)
        val thursday = LocalDate.now().with(DayOfWeek.THURSDAY)

        viewModel.saveHabit(
            title = "Rapat Organisasi",
            target = "1 kali",
            selectedDays = setOf(DayOfWeek.WEDNESDAY)
        )

        // Cek hari Rabu -> harus muncul
        viewModel.selectDate(wednesday)
        assertTrue(viewModel.uiState.value.visibleHabits.any { it.title == "Rapat Organisasi" })

        // Cek hari Kamis -> tidak boleh muncul
        viewModel.selectDate(thursday)
        assertFalse(viewModel.uiState.value.visibleHabits.any { it.title == "Rapat Organisasi" })
    }

    @Test
    fun toggleCheckHabit_updatesCompletionPerSpecificDate() {
        val monday = LocalDate.now().with(DayOfWeek.MONDAY)
        val tuesday = LocalDate.now().with(DayOfWeek.TUESDAY)

        viewModel.saveHabit(
            title = "Belajar Kotlin",
            target = "1 jam",
            selectedDays = DayOfWeek.entries.toSet()
        )
        val habitId = viewModel.uiState.value.allHabits.last().id

        // Centang khusus di hari Senin
        viewModel.toggleCheckHabit(habitId, monday)

        val updatedHabit = viewModel.uiState.value.allHabits.first { it.id == habitId }
        assertTrue(updatedHabit.isCompletedOn(monday))
        assertFalse(updatedHabit.isCompletedOn(tuesday))
    }

    @Test
    fun nextAndPreviousWeek_shiftsWeekDaysBySevenDays() {
        val initialStart = viewModel.uiState.value.currentWeekStart

        viewModel.nextWeek()
        assertEquals(initialStart.plusWeeks(1), viewModel.uiState.value.currentWeekStart)

        viewModel.previousWeek()
        assertEquals(initialStart, viewModel.uiState.value.currentWeekStart)
    }

    @Test
    fun deleteHabit_removesItemAndNavigatesToOverview() {
        val targetHabit = viewModel.uiState.value.allHabits.first()
        viewModel.selectHabitForDetail(targetHabit)
        assertEquals(HabitScreenType.DETAIL, viewModel.uiState.value.currentScreen)

        viewModel.deleteHabit(targetHabit.id)

        val state = viewModel.uiState.value
        assertEquals(4, state.allHabits.size)
        assertFalse(state.allHabits.any { it.id == targetHabit.id })
        assertEquals(HabitScreenType.OVERVIEW, state.currentScreen)
    }
}