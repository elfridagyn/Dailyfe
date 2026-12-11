
package com.example.kostliv.feature.todo.model

// Data class untuk merepresentasikan Tugas (To-Do)
data class TodoItem(
    val id: String,
    val title: String,
    val time: String,
    val category: String,
    val isCompleted: Boolean = false,
    val deadline: String = time,
    val priority: String = category,
    val description: String = "",
    val label: String = "Tugas kuliah",
    val completedAt: String = ""
)

// Data class untuk merepresentasikan Jadwal Kuliah
data class ScheduleItem(
    val id: String,
    val courseName: String,
    val day: String,
    val time: String,
    val room: String,
    val lecturer: String = "",
    val startTime: String = time,
    val endTime: String = "",
    val reminderMinutes: Int = 30
)
