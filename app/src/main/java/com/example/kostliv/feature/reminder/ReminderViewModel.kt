package com.example.kostliv.feature.reminder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ReminderViewModel : ViewModel() {

    private var nextId = 6

    private val _reminders = MutableStateFlow(
        listOf(
            Reminder(1, "Bayar kos", ReminderType.TAGIHAN, "5 November 2026", "08.00", ReminderRepeat.BULANAN, 750_000),
            Reminder(2, "Token listrik", ReminderType.TAGIHAN, "10 November 2026", "09.00", ReminderRepeat.BULANAN, 50_000),
            Reminder(3, "Wi-Fi kos", ReminderType.TAGIHAN, "11 November 2026", "10.00", ReminderRepeat.SEKALI, 100_000),
            Reminder(4, "Jemput laundry", ReminderType.KEGIATAN, "11 November 2026", "16.00", ReminderRepeat.SEKALI),
            Reminder(5, "Isi galon", ReminderType.KEGIATAN, "12 November 2026", "17.00", ReminderRepeat.MINGGUAN, isActive = false)
        )
    )
    val reminders: StateFlow<List<Reminder>> = _reminders.asStateFlow()

    // null = tab "Semua"
    private val _filter = MutableStateFlow<ReminderType?>(null)
    val filter: StateFlow<ReminderType?> = _filter.asStateFlow()

    val filteredReminders: StateFlow<List<Reminder>> =
        combine(_reminders, _filter) { list, type ->
            if (type == null) list else list.filter { it.type == type }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(type: ReminderType?) {
        _filter.value = type
    }

    fun toggleActive(id: Int) {
        _reminders.value = _reminders.value.map {
            if (it.id == id) it.copy(isActive = !it.isActive) else it
        }
    }

    fun getReminder(id: Int): Reminder? = _reminders.value.find { it.id == id }

    fun addReminder(reminder: Reminder) {
        _reminders.value = _reminders.value + reminder.copy(id = nextId++)
    }

    fun updateReminder(reminder: Reminder) {
        _reminders.value = _reminders.value.map {
            if (it.id == reminder.id) reminder else it
        }
    }

    fun deleteReminder(id: Int) {
        _reminders.value = _reminders.value.filterNot { it.id == id }
    }
}