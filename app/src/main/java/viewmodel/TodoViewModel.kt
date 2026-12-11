
package com.example.kostliv.feature.todo.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

data class TaskItem(
    val id: Int,
    val title: String,
    val deadline: String,
    val priority: String,
    val isCompleted: Boolean = false
)

data class ScheduleItem(
    val id: Int,
    val courseName: String,
    val day: String,
    val startTime: String,
    val endTime: String,
    val room: String
)

class TodoViewModel : ViewModel() {

    // =========================
    // DATA TO-DO LIST
    // =========================

    private val _tasks = mutableStateListOf(
        TaskItem(
            1,
            "Laporan praktikum Basis Data",
            "Tenggat 23.59",
            "Tinggi"
        ),
        TaskItem(
            2,
            "Baca materi UX",
            "Tenggat 20.00",
            "Sedang"
        ),
        TaskItem(
            3,
            "Kirim tugas Mobile",
            "Selesai",
            "Selesai",
            true
        )
    )

    val tasks: List<TaskItem>
        get() = _tasks

    private var nextTaskId = 4

    fun addTask(
        title: String,
        deadline: String,
        priority: String
    ) {
        if (title.isBlank()) return

        _tasks.add(
            TaskItem(
                id = nextTaskId++,
                title = title,
                deadline = deadline,
                priority = priority
            )
        )
    }

    fun updateTask(
        taskId: Int,
        title: String,
        deadline: String,
        priority: String
    ) {
        val index = _tasks.indexOfFirst { it.id == taskId }

        if (index != -1 && title.isNotBlank()) {
            _tasks[index] = _tasks[index].copy(
                title = title,
                deadline = deadline,
                priority = priority
            )
        }
    }

    fun deleteTask(taskId: Int) {
        _tasks.removeAll { it.id == taskId }
    }

    fun toggleTaskCompletion(taskId: Int) {
        val index = _tasks.indexOfFirst { it.id == taskId }

        if (index != -1) {
            val task = _tasks[index]

            _tasks[index] = task.copy(
                isCompleted = !task.isCompleted
            )
        }
    }

    // =========================
    // DATA JADWAL KULIAH
    // =========================

    private val _schedules = mutableStateListOf(
        ScheduleItem(
            1,
            "Pemrograman Aplikasi Mobile",
            "Senin",
            "08.00",
            "10.30",
            "Lab Komputer 2"
        ),
        ScheduleItem(
            2,
            "Basis Data",
            "Senin",
            "13.00",
            "14.40",
            "Ruang F2.3"
        )
    )

    val schedules: List<ScheduleItem>
        get() = _schedules

    private var nextScheduleId = 3

    fun addSchedule(
        courseName: String,
        day: String,
        startTime: String,
        endTime: String,
        room: String
    ) {
        if (courseName.isBlank()) return

        _schedules.add(
            ScheduleItem(
                id = nextScheduleId++,
                courseName = courseName,
                day = day,
                startTime = startTime,
                endTime = endTime,
                room = room
            )
        )
    }

    fun updateSchedule(
        scheduleId: Int,
        courseName: String,
        day: String,
        startTime: String,
        endTime: String,
        room: String
    ) {
        val index = _schedules.indexOfFirst {
            it.id == scheduleId
        }

        if (index != -1 && courseName.isNotBlank()) {
            _schedules[index] = _schedules[index].copy(
                courseName = courseName,
                day = day,
                startTime = startTime,
                endTime = endTime,
                room = room
            )
        }
    }

    fun deleteSchedule(scheduleId: Int) {
        _schedules.removeAll {
            it.id == scheduleId
        }
    }
}
