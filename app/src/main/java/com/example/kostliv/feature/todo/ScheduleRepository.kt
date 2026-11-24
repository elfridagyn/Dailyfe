
package com.example.kostliv.feature.todo

import com.example.kostliv.data.remote.SupabaseClient
import com.example.kostliv.feature.todo.model.ScheduleItem
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.coroutines.cancellation.CancellationException

private suspend fun <T> safeScheduleCall(
    block: suspend () -> T
): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}

class ScheduleRepository {

    private val client = SupabaseClient.client
    private val appZone = ZoneId.of("Asia/Jakarta")

    // Tanggal acuan tetap untuk jadwal berulang setiap minggu.
    private val referenceMonday = LocalDate.of(2024, 1, 1)

    private val timeFormatter =
        DateTimeFormatter.ofPattern("HH.mm")

    private fun requireUserId(): String =
        client.auth.currentUserOrNull()?.id
            ?: error("Silakan login terlebih dahulu")

    private fun dayOffset(day: String): Long =
        when (day.trim().lowercase()) {
            "senin" -> 0
            "selasa" -> 1
            "rabu" -> 2
            "kamis" -> 3
            "jumat", "jum'at" -> 4
            "sabtu" -> 5
            "minggu" -> 6
            else -> error("Hari kuliah tidak valid: $day")
        }

    private fun toTimestamp(
        day: String,
        time: String
    ): String {
        val date = referenceMonday.plusDays(dayOffset(day))

        val localTime = LocalTime.parse(
            time.trim().replace(".", ":")
        )

        return OffsetDateTime.of(
            date,
            localTime,
            ZoneOffset.ofHours(7)
        ).toString()
    }

    private fun formatTime(timestamp: String?): String {
        if (timestamp.isNullOrBlank()) return ""

        return OffsetDateTime.parse(timestamp)
            .atZoneSameInstant(appZone)
            .toLocalTime()
            .format(timeFormatter)
    }

    private fun ScheduleDto.toScheduleItem(): ScheduleItem {
        val parsedDay = day
            ?.takeIf { it.isNotBlank() }
            ?: runCatching {
                OffsetDateTime.parse(startAt)
                    .atZoneSameInstant(appZone)
                    .dayOfWeek
                    .let {
                        when (it.value) {
                            1 -> "Senin"
                            2 -> "Selasa"
                            3 -> "Rabu"
                            4 -> "Kamis"
                            5 -> "Jumat"
                            6 -> "Sabtu"
                            else -> "Minggu"
                        }
                    }
            }.getOrDefault("Senin")

        val start = formatTime(startAt)
        val end = formatTime(endAt)

        return ScheduleItem(
            id = id,
            courseName = title,
            day = parsedDay,
            time = if (end.isNotBlank()) {
                "$start - $end"
            } else {
                start
            },
            room = location.orEmpty(),
            lecturer = lecturer.orEmpty(),
            startTime = start,
            endTime = end,
            reminderMinutes = 30
        )
    }

    suspend fun getSchedules(): Result<List<ScheduleItem>> =
        safeScheduleCall {
            val userId = requireUserId()

            client.from("schedules")
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                    order("start_at", Order.ASCENDING)
                }
                .decodeList<ScheduleDto>()
                .map { it.toScheduleItem() }
        }

    suspend fun addSchedule(
        schedule: ScheduleItem
    ): Result<Unit> = safeScheduleCall {
        val userId = requireUserId()

        val startAt = toTimestamp(
            schedule.day,
            schedule.startTime
        )

        val startDateTime = OffsetDateTime.parse(startAt)

        var endDateTime = OffsetDateTime.parse(
            toTimestamp(
                schedule.day,
                schedule.endTime
            )
        )

        if (!endDateTime.isAfter(startDateTime)) {
            endDateTime = endDateTime.plusDays(1)
        }

        client.from("schedules").insert(
            UpsertScheduleRequest(
                id = schedule.id,
                userId = userId,
                title = schedule.courseName.trim(),
                description = null,
                startAt = startAt,
                endAt = endDateTime.toString(),
                location = schedule.room.trim(),
                day = schedule.day.trim(),
                lecturer = schedule.lecturer.trim()
            )
        )
    }

    suspend fun updateSchedule(
        schedule: ScheduleItem
    ): Result<Unit> = safeScheduleCall {
        val userId = requireUserId()

        val startAt = toTimestamp(
            schedule.day,
            schedule.startTime
        )

        val startDateTime = OffsetDateTime.parse(startAt)

        var endDateTime = OffsetDateTime.parse(
            toTimestamp(
                schedule.day,
                schedule.endTime
            )
        )

        if (!endDateTime.isAfter(startDateTime)) {
            endDateTime = endDateTime.plusDays(1)
        }

        client.from("schedules").update(
            UpsertScheduleRequest(
                id = schedule.id,
                userId = userId,
                title = schedule.courseName.trim(),
                description = null,
                startAt = startAt,
                endAt = endDateTime.toString(),
                location = schedule.room.trim(),
                day = schedule.day.trim(),
                lecturer = schedule.lecturer.trim()
            )
        ) {
            filter {
                eq("id", schedule.id)
                eq("user_id", userId)
            }
        }
    }

    suspend fun deleteSchedule(
        id: String
    ): Result<Unit> = safeScheduleCall {
        val userId = requireUserId()

        client.from("schedules").delete {
            filter {
                eq("id", id)
                eq("user_id", userId)
            }
        }
    }
}
