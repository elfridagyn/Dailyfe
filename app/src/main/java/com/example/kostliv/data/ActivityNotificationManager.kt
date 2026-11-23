package com.example.kostliv.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class NotificationCategory {
    FINANCE, HABIT, TODO, SPLITBILL, JOURNAL, PROFILE
}

enum class ActionType {
    ADD, EDIT, DELETE, UPDATE
}

@Serializable
data class ActivityNotification(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val categoryName: String = NotificationCategory.FINANCE.name,
    val actionTypeName: String = ActionType.ADD.name,
    val isRead: Boolean = false
) {
    val category: NotificationCategory
        get() = runCatching { NotificationCategory.valueOf(categoryName) }.getOrDefault(NotificationCategory.FINANCE)

    val actionType: ActionType
        get() = runCatching { ActionType.valueOf(actionTypeName) }.getOrDefault(ActionType.ADD)

    val formattedTime: String
        get() = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(timestamp))
}

object ActivityNotificationManager {
    private var prefs: SharedPreferences? = null
    private val json = Json { ignoreUnknownKeys = true }

    private val _notifications = MutableStateFlow<List<ActivityNotification>>(emptyList())
    val notifications: StateFlow<List<ActivityNotification>> = _notifications.asStateFlow()

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences("dailyfe_activity_notifs", Context.MODE_PRIVATE)
            loadFromPrefs()
        }
    }

    private fun loadFromPrefs() {
        val raw = prefs?.getString("notifications_json", null)
        if (!raw.isNullOrBlank()) {
            try {
                val loaded = json.decodeFromString<List<ActivityNotification>>(raw)
                _notifications.value = loaded.sortedByDescending { it.timestamp }
            } catch (_: Exception) {
                seedInitialNotifications()
            }
        } else {
            seedInitialNotifications()
        }
    }

    private fun saveToPrefs() {
        try {
            val encoded = json.encodeToString(_notifications.value)
            prefs?.edit()?.putString("notifications_json", encoded)?.apply()
        } catch (_: Exception) {}
    }

    private fun seedInitialNotifications() {
        val now = System.currentTimeMillis()
        val sample = listOf(
            ActivityNotification(
                title = "Selamat Datang di Dailyfe",
                message = "Aplikasi siap membantu kelola keuangan, habit, dan aktivitasmu.",
                timestamp = now - 3600000,
                categoryName = NotificationCategory.PROFILE.name,
                actionTypeName = ActionType.UPDATE.name
            ),
            ActivityNotification(
                title = "Pemberitahuan Aktivitas",
                message = "Setiap kali kamu menambah, mengedit, atau menghapus data fitur, pemberitahuan akan otomatis tercatat di sini.",
                timestamp = now - 1800000,
                categoryName = NotificationCategory.TODO.name,
                actionTypeName = ActionType.ADD.name
            )
        )
        _notifications.value = sample
        saveToPrefs()
    }

    fun addNotification(
        title: String,
        message: String,
        category: NotificationCategory,
        actionType: ActionType
    ) {
        val newNotif = ActivityNotification(
            title = title,
            message = message,
            timestamp = System.currentTimeMillis(),
            categoryName = category.name,
            actionTypeName = actionType.name
        )
        _notifications.value = listOf(newNotif) + _notifications.value
        saveToPrefs()
    }

    fun clearAll() {
        _notifications.value = emptyList()
        saveToPrefs()
    }

    fun deleteNotification(id: String) {
        _notifications.value = _notifications.value.filterNot { it.id == id }
        saveToPrefs()
    }
}
