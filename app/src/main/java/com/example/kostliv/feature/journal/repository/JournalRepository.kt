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
 * Interface Repository untuk operasi Supabase Database `public.journals` & Storage `journal-images`.
 */
interface JournalRepository {
    suspend fun getJournals(): Result<JournalFetchResult>
    suspend fun addJournal(
        entry: JournalEntry,
        imageBytes: ByteArray? = null,
        imageFileName: String? = null,
        imageMimeType: String? = null
    ): Result<JournalEntry>
    suspend fun updateJournal(
        updatedEntry: JournalEntry,
        newImageBytes: ByteArray? = null,
        newImageFileName: String? = null,
        newImageMimeType: String? = null,
        removeExistingImage: Boolean = false
    ): Result<JournalEntry>
    suspend fun deleteJournal(id: String): Result<Unit>
    fun getCurrentUserId(): String?
}
