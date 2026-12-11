
package com.example.kostliv.feature.todo

import com.example.kostliv.data.remote.SupabaseClient
import com.example.kostliv.feature.todo.model.TodoItem
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException

private suspend fun <T> safeTaskCall(
    block: suspend () -> T
): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}

class TaskRepository {

    private val client = SupabaseClient.client
    private val appZone = ZoneId.of("Asia/Jakarta")
    private val indonesia = Locale("id", "ID")

    private val deadlineFormatter =
        DateTimeFormatter.ofPattern(
            "d MMMM yyyy '•' HH.mm",
            indonesia
        )

    private val timeFormatter =
        DateTimeFormatter.ofPattern("HH.mm", indonesia)

    private fun requireUserId(): String =
        client.auth.currentUserOrNull()?.id
            ?: error("Silakan login terlebih dahulu")

    private fun priorityToDatabase(priority: String): String =
        when (priority.trim().lowercase()) {
            "tinggi", "high" -> "high"
            "rendah", "low" -> "low"
            else -> "medium"
        }

    private fun priorityFromDatabase(priority: String?): String =
        when (priority?.trim()?.lowercase()) {
            "high", "tinggi" -> "Tinggi"
            "low", "rendah" -> "Rendah"
            else -> "Sedang"
        }

    private fun deadlineToTimestamp(deadline: String): String? {
        if (deadline.isBlank()) return null

        val localDateTime = LocalDateTime.parse(
            deadline.trim(),
            deadlineFormatter
        )

        return OffsetDateTime.of(
            localDateTime,
            ZoneOffset.ofHours(7)
        ).toString()
    }

    private fun timestampToDeadline(timestamp: String?): String {
        if (timestamp.isNullOrBlank()) return ""

        return runCatching {
            OffsetDateTime.parse(timestamp)
                .atZoneSameInstant(appZone)
                .toLocalDateTime()
                .format(deadlineFormatter)
        }.getOrDefault("")
    }

    private fun timestampToTime(timestamp: String?): String {
        if (timestamp.isNullOrBlank()) return ""

        return runCatching {
            OffsetDateTime.parse(timestamp)
                .atZoneSameInstant(appZone)
                .toLocalTime()
                .format(timeFormatter)
        }.getOrDefault("")
    }

    private fun TaskDto.toTodoItem(): TodoItem {
        val formattedDeadline = timestampToDeadline(dueDate)

        return TodoItem(
            id = id,
            title = title,
            time = timestampToTime(dueDate),
            category = "Tugas kuliah",
            isCompleted = isCompleted,
            deadline = formattedDeadline,
            priority = priorityFromDatabase(priority),
            description = description.orEmpty(),
            label = "Tugas kuliah",
            completedAt = ""
        )
    }

    suspend fun getTasks(): Result<List<TodoItem>> =
        safeTaskCall {
            val userId = requireUserId()

            client.from("tasks")
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                    order("due_date", Order.ASCENDING)
                }
                .decodeList<TaskDto>()
                .map { it.toTodoItem() }
        }

    suspend fun addTask(task: TodoItem): Result<Unit> =
        safeTaskCall {
            val userId = requireUserId()

            client.from("tasks").insert(
                UpsertTaskRequest(
                    id = task.id,
                    userId = userId,
                    title = task.title.trim(),
                    description = task.description.trim(),
                    isCompleted = task.isCompleted,
                    priority = priorityToDatabase(task.priority),
                    dueDate = deadlineToTimestamp(task.deadline)
                )
            )
        }

    suspend fun updateTask(task: TodoItem): Result<Unit> =
        safeTaskCall {
            val userId = requireUserId()

            client.from("tasks").update(
                UpsertTaskRequest(
                    id = task.id,
                    userId = userId,
                    title = task.title.trim(),
                    description = task.description.trim(),
                    isCompleted = task.isCompleted,
                    priority = priorityToDatabase(task.priority),
                    dueDate = deadlineToTimestamp(task.deadline)
                )
            ) {
                filter {
                    eq("id", task.id)
                    eq("user_id", userId)
                }
            }
        }

    suspend fun deleteTask(id: String): Result<Unit> =
        safeTaskCall {
            val userId = requireUserId()

            client.from("tasks").delete {
                filter {
                    eq("id", id)
                    eq("user_id", userId)
                }
            }
        }
}
