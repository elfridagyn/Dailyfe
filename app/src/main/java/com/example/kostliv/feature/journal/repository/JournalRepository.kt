package com.example.kostliv.feature.journal.repository

import com.example.kostliv.feature.journal.model.JournalEntry

/**
 * Metadata kegagalan penguraian per-record tanpa membocorkan data pribadi pengguna.
 */
data class InvalidRecordDetail(
    val id: String,
    val exceptionType: String,
    val category: String
)

/**
 * Hasil pemuatan jurnal yang memuat entri valid serta ringkasan record bermasalah.
 */
data class JournalFetchResult(
    val entries: List<JournalEntry> = emptyList(),
    val invalidRecordCount: Int = 0,
    val invalidRecordDetails: List<InvalidRecordDetail> = emptyList()
)

/**
 * Interface Repository untuk operasi Supabase Database `public.journals`.
 */
interface JournalRepository {
    suspend fun getJournals(): Result<JournalFetchResult>
    suspend fun addJournal(entry: JournalEntry): Result<JournalEntry>
    suspend fun updateJournal(updatedEntry: JournalEntry): Result<JournalEntry>
    suspend fun deleteJournal(id: String): Result<Unit>
    fun getCurrentUserId(): String?
}
