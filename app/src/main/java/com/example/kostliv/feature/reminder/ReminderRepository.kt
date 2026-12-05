
package com.example.kostliv.feature.reminder

import com.example.kostliv.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException

private suspend fun <T> safeReminderCall(
    block: suspend () -> T
): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}

class ReminderRepository {

    private val client = SupabaseClient.client
    private val appZone = ZoneId.of("Asia/Jakarta")
    private val locale = Locale.forLanguageTag("id-ID")

    private val inputFormatter =
        DateTimeFormatter.ofPattern("d MMMM yyyy HH.mm", locale)

    private val dateFormatter =
        DateTimeFormatter.ofPattern("d MMMM yyyy", locale)

    private val timeFormatter =
        DateTimeFormatter.ofPattern("HH.mm", locale)

    private fun requireUserId(): String =
        client.auth.currentUserOrNull()?.id
            ?: error("Silakan login terlebih dahulu")

    private fun toTimestamp(date: String, time: String): String {
        val localDateTime = LocalDateTime.parse(
            "$date $time",
            inputFormatter
        )
        return localDateTime.atZone(appZone)
            .toOffsetDateTime()
            .toString()
    }

    private fun toReminder(dto: ReminderDto): Reminder {
        val dateTime = OffsetDateTime.parse(dto.remindAt)
            .atZoneSameInstant(appZone)

        return Reminder(
            id = dto.id,
            title = dto.title,
            type = ReminderType.valueOf(dto.type),
            date = dateTime.format(dateFormatter),
            time = dateTime.format(timeFormatter),
            repeat = ReminderRepeat.valueOf(dto.repeat),
            amount = dto.amount?.toLong(),
            isActive = dto.isActive
        )
    }

    suspend fun getReminders(): Result<List<Reminder>> =
        safeReminderCall {
            val userId = requireUserId()

            client.from("reminders")
                .select {
                    filter { eq("user_id", userId) }
                    order("remind_at", Order.ASCENDING)
                }
                .decodeList<ReminderDto>()
                .map(::toReminder)
        }

    suspend fun addReminder(reminder: Reminder): Result<Reminder> =
        safeReminderCall {
            val userId = requireUserId()

            val savedReminder = client.from("reminders")
                .insert(
                    UpsertReminderRequest(
                        userId = userId,
                        title = reminder.title,
                        remindAt = toTimestamp(reminder.date, reminder.time),
                        type = reminder.type.name,
                        repeat = reminder.repeat.name,
                        amount = reminder.amount?.toDouble(),
                        isActive = reminder.isActive
                    )
                ) {
                    select()
                }
                .decodeSingle<ReminderDto>()

            toReminder(savedReminder)
        }

    suspend fun updateReminder(reminder: Reminder): Result<Unit> =
        safeReminderCall {
            val userId = requireUserId()

            client.from("reminders").update(
                UpsertReminderRequest(
                    userId = userId,
                    title = reminder.title,
                    remindAt = toTimestamp(reminder.date, reminder.time),
                    type = reminder.type.name,
                    repeat = reminder.repeat.name,
                    amount = reminder.amount?.toDouble(),
                    isActive = reminder.isActive
                )
            ) {
                filter {
                    eq("id", reminder.id)
                    eq("user_id", userId)
                }
            }
            Unit
        }

    suspend fun deleteReminder(id: String): Result<Unit> =
        safeReminderCall {
            val userId = requireUserId()

            client.from("reminders").delete {
                filter {
                    eq("id", id)
                    eq("user_id", userId)
                }
            }
            Unit
        }
}
