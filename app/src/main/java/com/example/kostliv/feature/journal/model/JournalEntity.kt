package com.example.kostliv.feature.journal.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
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
    val createdAt: String? = null,
    @SerialName("photo_path")
    val photoPath: String? = null
)

/**
 * Payload DTO untuk INSERT ke tabel Supabase `public.journals`.
 * Menyertakan `id` agar konsisten dengan path Supabase Storage (`userId/journalId/filename.jpg`).
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class JournalInsertPayload(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val title: String? = null,
    val content: String,
    val mood: String? = null,
    @SerialName("journal_date")
    val journalDate: String,
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    @SerialName("photo_path")
    val photoPath: String? = null
)

/**
 * Payload DTO untuk UPDATE tabel Supabase `public.journals`.
 * `user_id` dan `created_at` dipertahankan oleh database.
 * `@EncodeDefault` memastikan `"photo_path": null` selalu dikirim ke Supabase Postgrest saat nilainya null.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class JournalUpdatePayload(
    val title: String? = null,
    val content: String,
    val mood: String? = null,
    @SerialName("journal_date")
    val journalDate: String,
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    @SerialName("photo_path")
    val photoPath: String? = null
)

fun JournalEntry.toInsertPayload(userId: String, photoPath: String?): JournalInsertPayload {
    val formattedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    return JournalInsertPayload(
        id = id,
        userId = userId,
        title = title.ifBlank { null },
        content = content,
        mood = mood.toDatabaseMood(),
        journalDate = formattedDate,
        photoPath = photoPath?.trim()?.takeIf { it.isNotBlank() && it != "null" }
    )
}

fun JournalEntry.toUpdatePayload(photoPath: String?): JournalUpdatePayload {
    val formattedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    return JournalUpdatePayload(
        title = title.ifBlank { null },
        content = content,
        mood = mood.toDatabaseMood(),
        journalDate = formattedDate,
        photoPath = photoPath?.trim()?.takeIf { it.isNotBlank() && it != "null" }
    )
}

fun JournalEntity.toDomain(resolvedPhotoUrl: String? = null): JournalEntry {
    val cal = Calendar.getInstance()
    val datePart = journalDate?.trim()?.substringBefore("T")
    val parts = datePart?.split("-") ?: emptyList()

    val parsedYear = parts.getOrNull(0)?.toIntOrNull() ?: cal.get(Calendar.YEAR)
    val parsedMonth = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12) ?: (cal.get(Calendar.MONTH) + 1)
    val parsedDay = parts.getOrNull(2)?.take(2)?.toIntOrNull()?.coerceIn(1, 31) ?: cal.get(Calendar.DAY_OF_MONTH)

    val domainMood = mood.toDomainMood()
    val parsedCreatedAt = parseIsoTimestamp(createdAt)

    val cleanPhotoUrl = resolvedPhotoUrl?.trim()?.takeIf { it.isNotBlank() && it != "null" }
    val finalPhotoUri = cleanPhotoUrl

    return JournalEntry(
        id = id,
        title = title.orEmpty(),
        content = content,
        mood = domainMood,
        day = parsedDay,
        month = parsedMonth,
        year = parsedYear,
        createdAt = parsedCreatedAt,
        photoUri = finalPhotoUri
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
