
package com.example.kostliv.feature.reminder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.content.Context

class ReminderViewModel : ViewModel() {

    private val repository = ReminderRepository()

    private val _reminders = MutableStateFlow<List<Reminder>>(emptyList())
    val reminders: StateFlow<List<Reminder>> = _reminders.asStateFlow()

    private val _filter = MutableStateFlow<ReminderType?>(null)
    val filter: StateFlow<ReminderType?> = _filter.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val filteredReminders: StateFlow<List<Reminder>> =
        combine(_reminders, _filter) { list, type ->
            if (type == null) list
            else list.filter { it.type == type }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    init {
        loadReminders()
    }

    fun loadReminders() {
        viewModelScope.launch {
            repository.getReminders()
                .onSuccess {
                    _reminders.value = it
                    _error.value = null
                }
                .onFailure {
                    _error.value = it.message
                }
        }
    }

    fun setFilter(type: ReminderType?) {
        _filter.value = type
    }

    fun toggleActive(id: String, context: Context) {
        val oldReminder = _reminders.value.find { it.id == id } ?: return
        val updated = oldReminder.copy(isActive = !oldReminder.isActive)

        _reminders.value = _reminders.value.map {
            if (it.id == id) updated else it
        }

        viewModelScope.launch {
            repository.updateReminder(updated)
                .onSuccess {
                    if (updated.isActive) {
                        ReminderScheduler.schedule(context, updated)
                    } else {
                        ReminderScheduler.cancel(context, id)
                    }
                    loadReminders()
                }
                .onFailure {
                    _reminders.value = _reminders.value.map {
                        if (it.id == id) oldReminder else it
                    }
                    _error.value = it.message
                }
        }
    }

    fun getReminder(id: String): Reminder? {
        return _reminders.value.find { it.id == id }
    }

    fun updateReminder(
        reminder: Reminder,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.updateReminder(reminder)
                .onSuccess {
                    loadReminders()
                    onSuccess()
                }
                .onFailure {
                    _error.value = it.message
                }
        }
    }



    fun deleteReminder(id: String, context: Context, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteReminder(id)
                .onSuccess {
                    ReminderScheduler.cancel(context, id)
                    loadReminders()
                    onSuccess()
                }
                .onFailure {
                    _error.value = it.message
                }
        }
    }

    fun addReminder(
        reminder: Reminder,
        onSuccess: (Reminder) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.addReminder(reminder)
                .onSuccess { savedReminder ->
                    loadReminders()
                    onSuccess(savedReminder)
                }
                .onFailure {
                    android.util.Log.e(
                        "ReminderDebug",
                        "Gagal menyimpan reminder",
                        it
                    )
                    _error.value = it.message ?: it.toString()
                }
        }
    }
}
