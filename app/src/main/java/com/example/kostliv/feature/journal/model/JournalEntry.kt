package com.example.kostliv.feature.journal.model

import java.util.UUID

data class JournalEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val content: String,
    val mood: MoodType,
    val day: Int,
    val month: Int,
    val year: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val photoUri: String? = null
) {
    val displayTitle: String
        get() = title.ifBlank { "Jurnal $day ${monthNameIndo(month)}" }

    val formattedDate: String
        get() = "$day ${monthNameIndo(month)} $year"
}

fun monthNameIndo(month: Int): String = when (month) {
    1 -> "Januari"
    2 -> "Februari"
    3 -> "Maret"
    4 -> "April"
    5 -> "Mei"
    6 -> "Juni"
    7 -> "Juli"
    8 -> "Agustus"
    9 -> "September"
    10 -> "Oktober"
    11 -> "November"
    12 -> "Desember"
    else -> "November"
}

fun monthNameShortIndo(month: Int): String = when (month) {
    1 -> "Jan"
    2 -> "Feb"
    3 -> "Mar"
    4 -> "Apr"
    5 -> "Mei"
    6 -> "Jun"
    7 -> "Jul"
    8 -> "Agu"
    9 -> "Sep"
    10 -> "Okt"
    11 -> "Nov"
    12 -> "Des"
    else -> "Nov"
}
