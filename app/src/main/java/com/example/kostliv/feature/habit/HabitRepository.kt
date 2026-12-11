package com.example.kostliv.feature.habit

import com.example.kostliv.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import kotlin.coroutines.cancellation.CancellationException

private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

class HabitRepository {

    private val client = SupabaseClient.client
    private val appZone: ZoneId = ZoneId.of("Asia/Jakarta")

    private val habitColumns = Columns.raw(
        "id, name, description, frequency, habit_logs(log_date, is_completed)"
    )

    private val paletteInts = listOf(
        0xFFE98FA8.toInt(),
        0xFFF4A58A.toInt(),
        0xFF81C784.toInt(),
        0xFF64B5F6.toInt(),
        0xFFBA68C8.toInt()
    )

    private fun requireUserId(): String =
        client.auth.currentUserOrNull()?.id ?: error("Silakan login terlebih dahulu")

    private fun todayWib(): LocalDate = LocalDate.now(appZone)

    suspend fun getHabits(): Result<List<HabitItem>> = safeCall {
        val userId = requireUserId()

        val dtos = client.from("habits")
            .select(columns = habitColumns) {
                filter { eq("user_id", userId) }
                order("created_at", Order.ASCENDING)
            }
            .decodeList<HabitDto>()

        dtos.mapIndexed { index, dto -> dto.toHabitItem(index) }
    }

    suspend fun addHabit(
        title: String,
        targetText: String,
        selectedDays: Set<DayOfWeek>,
        colorInt: Int
    ): Result<Unit> = safeCall {
        val userId = requireUserId()
        val validDays = selectedDays.ifEmpty { DayOfWeek.entries.toSet() }

        client.from("habits").insert(
            UpsertHabitRequest(
                userId = userId,
                name = title.trim(),
                description = encodeDescription(targetText.trim(), colorInt, validDays),
                frequency = if (validDays.size == 7) "daily" else "weekly"
            )
        )
        Unit
    }

    suspend fun updateHabit(
        id: String,
        title: String,
        targetText: String,
        selectedDays: Set<DayOfWeek>,
        colorInt: Int
    ): Result<Unit> = safeCall {
        val userId = requireUserId()
        val validDays = selectedDays.ifEmpty { DayOfWeek.entries.toSet() }

        client.from("habits").update(
            UpsertHabitRequest(
                userId = userId,
                name = title.trim(),
                description = encodeDescription(targetText.trim(), colorInt, validDays),
                frequency = if (validDays.size == 7) "daily" else "weekly"
            )
        ) {
            filter { eq("id", id) }
        }
        Unit
    }

    suspend fun deleteHabit(id: String): Result<Unit> = safeCall {
        client.from("habits").delete {
            filter { eq("id", id) }
        }
        Unit
    }

    suspend fun setHabitCompleted(
        habitId: String,
        date: LocalDate,
        completed: Boolean
    ): Result<Unit> = safeCall {
        val userId = requireUserId()
        val dateString = date.toString()

        if (completed) {
            // Hapus baris lama untuk tanggal yang sama terlebih dahulu agar tidak bentrok unique constraint, lalu insert baru
            runCatching {
                client.from("habit_logs").delete {
                    filter {
                        eq("habit_id", habitId)
                        eq("log_date", dateString)
                    }
                }
            }
            client.from("habit_logs").insert(
                NewHabitLogRequest(
                    userId = userId,
                    habitId = habitId,
                    logDate = dateString,
                    isCompleted = true
                )
            )
        } else {
            client.from("habit_logs").delete {
                filter {
                    eq("habit_id", habitId)
                    eq("log_date", dateString)
                }
            }
        }
        Unit
    }

    private fun HabitDto.toHabitItem(index: Int): HabitItem {
        val fallbackColor = paletteInts[index % paletteInts.size]
        val (parsedTarget, parsedColor, parsedDays) = decodeDescription(
            raw = description.orEmpty(),
            fallbackColor = fallbackColor,
            frequencyHint = frequency
        )

        val parsedDates = habitLogs
            .mapNotNull { log ->
                runCatching { LocalDate.parse(log.logDate) }.getOrNull()
            }
            .toSet()

        return HabitItem(
            id = id,
            title = name,
            frequencyText = formatFrequencyText(parsedDays),
            selectedDays = parsedDays,
            completedDates = parsedDates,
            targetText = parsedTarget,
            colorInt = parsedColor
        )
    }

    private fun encodeDescription(target: String, colorInt: Int, days: Set<DayOfWeek>): String {
        return "$target|$colorInt|${encodeDays(days)}"
    }

    private fun decodeDescription(
        raw: String,
        fallbackColor: Int,
        frequencyHint: String?
    ): Triple<String, Int, Set<DayOfWeek>> {
        val parts = raw.split("|")
        return when {
            parts.size >= 3 -> {
                val targetPart = parts[0].ifBlank { "1 kali" }
                val colorPart = parts[1].toIntOrNull() ?: fallbackColor
                val daysPart = decodeDays(parts[2])
                Triple(targetPart, colorPart, daysPart)
            }
            parts.size == 2 -> {
                val targetPart = parts[0].ifBlank { "1 kali" }
                val colorPart = parts[1].toIntOrNull() ?: fallbackColor
                Triple(targetPart, colorPart, DayOfWeek.entries.toSet())
            }
            else -> {
                val defaultDays = if (frequencyHint == "weekly") {
                    setOf(todayWib().dayOfWeek)
                } else {
                    DayOfWeek.entries.toSet()
                }
                Triple(raw.ifBlank { "1 kali" }, fallbackColor, defaultDays)
            }
        }
    }

    private fun encodeDays(days: Set<DayOfWeek>): String {
        val valid = days.ifEmpty { DayOfWeek.entries.toSet() }
        return DayOfWeek.entries
            .filter { it in valid }
            .joinToString(",") { day ->
                when (day) {
                    DayOfWeek.MONDAY -> "MON"
                    DayOfWeek.TUESDAY -> "TUE"
                    DayOfWeek.WEDNESDAY -> "WED"
                    DayOfWeek.THURSDAY -> "THU"
                    DayOfWeek.FRIDAY -> "FRI"
                    DayOfWeek.SATURDAY -> "SAT"
                    DayOfWeek.SUNDAY -> "SUN"
                }
            }
    }

    private fun decodeDays(raw: String): Set<DayOfWeek> {
        val mapped = raw.split(",")
            .mapNotNull { token ->
                when (token.trim().uppercase()) {
                    "MON", "SEN" -> DayOfWeek.MONDAY
                    "TUE", "SEL" -> DayOfWeek.TUESDAY
                    "WED", "RAB" -> DayOfWeek.WEDNESDAY
                    "THU", "KAM" -> DayOfWeek.THURSDAY
                    "FRI", "JUM" -> DayOfWeek.FRIDAY
                    "SAT", "SAB" -> DayOfWeek.SATURDAY
                    "SUN", "MIN" -> DayOfWeek.SUNDAY
                    else -> null
                }
            }
            .toSet()
        return mapped.ifEmpty { DayOfWeek.entries.toSet() }
    }

    private fun formatFrequencyText(days: Set<DayOfWeek>): String {
        if (days.size == 7) return "Setiap hari"
        return DayOfWeek.entries
            .filter { it in days }
            .joinToString(", ") { day ->
                when (day) {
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
}