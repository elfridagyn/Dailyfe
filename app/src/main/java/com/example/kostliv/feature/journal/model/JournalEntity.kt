package com.example.kostliv.feature.journal.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.OffsetDateTime
import java.util.Calendar
import java.util.Locale

/**
 * Entity DTO untuk membaca data dari tabel Supabase `public.journals`.
 */
@Serializable
data class JournalEntity(
    val id: String,
    @SerialName("user_id")
    val userId: String? = null,
    val title: String? = null,
    val content: String,
    val mood: String? = null,
    @SerialName("journal_date")
    val journalDate: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
)

/**
 * Payload DTO untuk INSERT ke tabel Supabase `public.journals`.
 * `id` dan `created_at` sengaja tidak disertakan karena di-generate oleh database default.
 */
@Serializable
data class JournalInsertPayload(
    @SerialName("user_id")
    val userId: String,
    val title: String? = null,
    val content: String,
    val mood: String? = null,
    @SerialName("journal_date")
    val journalDate: String
)

/**
 * Payload DTO untuk UPDATE tabel Supabase `public.journals`.
 * `user_id` dan `created_at` dipertahankan oleh database.
 */
@Serializable
data class JournalUpdatePayload(
    val title: String? = null,
    val content: String,
    val mood: String? = null,
    @SerialName("journal_date")
    val journalDate: String
)

fun JournalEntry.toInsertPayload(userId: String): JournalInsertPayload {
    val formattedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    return JournalInsertPayload(
        userId = userId,
        title = title.ifBlank { null },
        content = content,
        mood = mood.toDatabaseMood(),
        journalDate = formattedDate
    )
}

fun JournalEntry.toUpdatePayload(): JournalUpdatePayload {
    val formattedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    return JournalUpdatePayload(
        title = title.ifBlank { null },
        content = content,
        mood = mood.toDatabaseMood(),
        journalDate = formattedDate
    )
}

fun JournalEntity.toDomain(): JournalEntry {
    val cal = Calendar.getInstance()
    val datePart = journalDate?.trim()?.substringBefore("T")
    val parts = datePart?.split("-") ?: emptyList()

    val parsedYear = parts.getOrNull(0)?.toIntOrNull() ?: cal.get(Calendar.YEAR)
    val parsedMonth = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12) ?: (cal.get(Calendar.MONTH) + 1)
    val parsedDay = parts.getOrNull(2)?.take(2)?.toIntOrNull()?.coerceIn(1, 31) ?: cal.get(Calendar.DAY_OF_MONTH)

    val domainMood = mood.toDomainMood()
    val parsedCreatedAt = parseIsoTimestamp(createdAt)

    return JournalEntry(
        id = id,
        title = title.orEmpty(),
        content = content,
        mood = domainMood,
        day = parsedDay,
        month = parsedMonth,
        year = parsedYear,
        createdAt = parsedCreatedAt,
        photoUri = null
    )
}

/**
 * Pemetaan Mood 1:1 antara Enum Aplikasi dan String Constraint Database.
 */
fun MoodType.toDatabaseMood(): String = when (this) {
    MoodType.HAPPY -> "happy"
    MoodType.NORMAL -> "normal"
    MoodType.TIRED -> "tired"
    MoodType.STRESSED -> "stressed"
}

/**
 * Pemetaan Mood dari String Database ke Enum Aplikasi.
 * Nilai null, kosong, atau tidak dikenal ditangani secara eksplisit dengan melempar IllegalArgumentException
 * tanpa menggunakan fallback otomatis (seperti HAPPY).
 */
fun String?.toDomainMood(): MoodType = when (this?.trim()?.lowercase()) {
    "happy" -> MoodType.HAPPY
    "normal" -> MoodType.NORMAL
    "tired" -> MoodType.TIRED
    "stressed" -> MoodType.STRESSED
    null, "" -> throw IllegalArgumentException("Nilai mood dari database tidak boleh kosong atau null.")
    else -> throw IllegalArgumentException("Nilai mood tidak dikenal dari database: '$this'")
}

/**
 * Helper untuk mengurai ISO 8601 timestamp string dari Supabase `created_at`
 * menjadi epoch milliseconds Long secara presisi.
 * Melempar IllegalArgumentException secara eksplisit jika null, kosong, atau format tidak valid
 * tanpa menggunakan fallback waktu perangkat.
 */
private fun parseIsoTimestamp(isoString: String?): Long {
    if (isoString.isNullOrBlank()) {
        throw IllegalArgumentException("Timestamp created_at dari database tidak boleh kosong atau null.")
    }
    return try {
        Instant.parse(isoString).toEpochMilli()
    } catch (e1: Exception) {
        try {
            OffsetDateTime.parse(isoString).toInstant().toEpochMilli()
        } catch (_: Exception) {
            throw IllegalArgumentException("Format timestamp created_at tidak valid: '$isoString'", e1)
        }
    }
}
