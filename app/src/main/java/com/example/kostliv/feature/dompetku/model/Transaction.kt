package com.example.kostliv.feature.dompetku.model

import android.net.Uri

data class Transaction(
    val id: String,
    val type: TransactionType,
    val title: String,
    val amount: Long,
    val category: TransactionCategory,
    val day: Int,
    val month: Int,
    val year: Int,
    val notes: String,
    val receiptUri: Uri? = null,
    val receiptFileName: String? = null,
    val hasSampleReceipt: Boolean = false
) {
    val fullDateFormatted: String
        get() = "$day ${monthNameFull(month)} $year"

    val shortDateFormatted: String
        get() = "$day ${monthNameShort(month)}"

    val displayNotes: String
        get() = notes.ifBlank { title }
}

fun monthNameFull(month: Int): String = when (month) {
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

fun monthNameShort(month: Int): String = when (month) {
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
