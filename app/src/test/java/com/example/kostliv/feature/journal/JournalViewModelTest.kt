package com.example.kostliv.feature.journal

import com.example.kostliv.feature.journal.model.JournalEntry
import com.example.kostliv.feature.journal.model.JournalUpdatePayload
import com.example.kostliv.feature.journal.model.MoodType
import com.example.kostliv.feature.journal.model.toUpdatePayload
import com.example.kostliv.feature.journal.repository.InvalidRecordDetail
import com.example.kostliv.feature.journal.repository.JournalFetchResult
import com.example.kostliv.feature.journal.repository.JournalRepository
import com.example.kostliv.feature.journal.viewmodel.JournalUiEvent
import com.example.kostliv.feature.journal.viewmodel.JournalViewModel
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

open class FakeJournalRepository(
    initialEntries: List<JournalEntry> = emptyList(),
    var activeUserId: String? = "test_user_id"
) : JournalRepository {

    val entries = initialEntries.toMutableList()
    var shouldFailGet: Boolean = false
    var shouldFailAdd: Boolean = false
    var shouldFailUpdate: Boolean = false
    var shouldFailDelete: Boolean = false
    var invalidRecordCountToReturn: Int = 0
    var invalidRecordDetailsToReturn: List<InvalidRecordDetail> = emptyList()

    override fun getCurrentUserId(): String? = activeUserId

    override suspend fun getJournals(): Result<JournalFetchResult> {
        if (shouldFailGet) {
            return Result.failure(RuntimeException("Koneksi gagal saat memuat jurnal."))
        }
        return Result.success(
            JournalFetchResult(
                entries = entries.toList(),
                invalidRecordCount = invalidRecordCountToReturn,
                invalidRecordDetails = invalidRecordDetailsToReturn
            )
        )
    }

    override suspend fun addJournal(
        entry: JournalEntry,
        imageBytes: ByteArray?,
        imageFileName: String?,
        imageMimeType: String?
    ): Result<JournalEntry> {
        if (shouldFailAdd) {
            return Result.failure(RuntimeException("Gagal menyimpan ke database."))
        }
        val saved = if (entries.any { it.id == entry.id }) {
            entry.copy(id = UUID.randomUUID().toString())
        } else {
            entry
        }
        entries.add(0, saved)
        return Result.success(saved)
    }

    override suspend fun updateJournal(
        updatedEntry: JournalEntry,
        newImageBytes: ByteArray?,
        newImageFileName: String?,
        newImageMimeType: String?,
        removeExistingImage: Boolean
    ): Result<JournalEntry> {
        if (shouldFailUpdate) {
            return Result.failure(RuntimeException("Gagal memperbarui ke database."))
        }
        val index = entries.indexOfFirst { it.id == updatedEntry.id }
        if (index == -1) {
            return Result.failure(NoSuchElementException("Catatan jurnal tidak ditemukan."))
        }
        val existing = entries[index]
        val saved = updatedEntry.copy(createdAt = existing.createdAt)
        entries[index] = saved
        return Result.success(saved)
    }

    override suspend fun deleteJournal(id: String): Result<Unit> {
        if (shouldFailDelete) {
            return Result.failure(RuntimeException("Gagal menghapus dari database."))
        }
        val removed = entries.removeAll { it.id == id }
        if (!removed) {
            return Result.failure(NoSuchElementException("Catatan jurnal dengan id '$id' tidak ditemukan."))
        }
        return Result.success(Unit)
    }
}

class JournalViewModelTest {

    private fun sampleEntries(): List<JournalEntry> {
        val now = java.util.Calendar.getInstance()
        val curDay = now.get(java.util.Calendar.DAY_OF_MONTH)
        val curMonth = now.get(java.util.Calendar.MONTH) + 1
        val curYear = now.get(java.util.Calendar.YEAR)

        return listOf(
            JournalEntry(
                id = "sample_1",
                title = "Mulai Kuliah Minggu Ini",
                content = "Hari pertama minggu ini cukup padat.",
                mood = MoodType.TIRED,
                day = curDay,
                month = curMonth,
                year = curYear,
                createdAt = System.currentTimeMillis() - 100000
            ),
            JournalEntry(
                id = "sample_2",
                title = "Pagi yang Tenang",
                content = "Suasana kosan pagi ini adem banget.",
                mood = MoodType.NORMAL,
                day = curDay,
                month = curMonth,
                year = curYear,
                createdAt = System.currentTimeMillis() - 50000
            ),
            JournalEntry(
                id = "sample_3",
                title = "Makan Malam Bareng Teman Kos",
                content = "Malam ini diajak makan bareng sama anak-anak kos.",
                mood = MoodType.HAPPY,
                day = curDay,
                month = curMonth,
                year = curYear,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    private fun createTestViewModel(
        initialEntries: List<JournalEntry> = sampleEntries(),
        fakeRepo: FakeJournalRepository = FakeJournalRepository(initialEntries)
    ): Pair<JournalViewModel, FakeJournalRepository> {
        val viewModel = JournalViewModel(
            repository = fakeRepo,
            enableAutoSessionSync = false,
            initialEntries = initialEntries,
            coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        )
        return Pair(viewModel, fakeRepo)
    }

    // =========================================================================
    // 11 UNIT TEST ASLI (DIPERTAHANKAN 100%)
    // =========================================================================

    @Test
    fun initialDummyData_isLoadedCorrectly() {
        val (viewModel, _) = createTestViewModel()
        val state = viewModel.uiState.value

        assertTrue(state.entries.isNotEmpty())
        assertEquals(7, state.weeklySummary.size)
        assertNull(state.selectedMoodFilter)
    }

    @Test
    fun addJournal_addsNewEntryAndResetsMoodFilterToNull() {
        val (viewModel, _) = createTestViewModel()
        viewModel.selectMoodFilter(MoodType.TIRED)
        assertEquals(MoodType.TIRED, viewModel.uiState.value.selectedMoodFilter)

        val initialSize = viewModel.uiState.value.entries.size
        val timestampBefore = System.currentTimeMillis()

        val newEntry = JournalEntry(
            id = UUID.randomUUID().toString(),
            title = "Belajar untuk Ujian",
            content = "Hari ini produktif belajar di perpustakaan.",
            mood = MoodType.HAPPY,
            day = 6,
            month = 11,
            year = 2026,
            createdAt = System.currentTimeMillis(),
            photoUri = "content://media/external/images/media/101"
        )

        viewModel.addJournal(newEntry)
        val state = viewModel.uiState.value

        assertEquals(initialSize + 1, state.entries.size)
        assertNull(state.selectedMoodFilter)

        val added = viewModel.getJournalById(newEntry.id)
        assertNotNull(added)
        assertEquals("Belajar untuk Ujian", added?.title)
        assertEquals("Hari ini produktif belajar di perpustakaan.", added?.content)
        assertEquals(MoodType.HAPPY, added?.mood)
        assertEquals(6, added?.day)
        assertEquals(11, added?.month)
        assertEquals(2026, added?.year)
        assertEquals("content://media/external/images/media/101", added?.photoUri)
        assertTrue(added!!.createdAt >= timestampBefore)
    }

    @Test
    fun addJournal_multipleEntriesHaveUniqueIds() {
        val (viewModel, _) = createTestViewModel()

        val entry1 = JournalEntry(
            id = UUID.randomUUID().toString(),
            title = "Cerita 1",
            content = "Isi cerita 1",
            mood = MoodType.NORMAL,
            day = 5,
            month = 11,
            year = 2026
        )

        val entry2 = JournalEntry(
            id = UUID.randomUUID().toString(),
            title = "Cerita 2",
            content = "Isi cerita 2",
            mood = MoodType.STRESSED,
            day = 5,
            month = 11,
            year = 2026
        )

        assertNotEquals(entry1.id, entry2.id)

        viewModel.addJournal(entry1)
        viewModel.addJournal(entry2)

        assertNotNull(viewModel.getJournalById(entry1.id))
        assertNotNull(viewModel.getJournalById(entry2.id))
    }

    @Test
    fun journalEntry_formattedDateAndDisplayTitle() {
        val entryWithTitle = JournalEntry(
            title = "Masak Sendiri",
            content = "Akhirnya bisa masak nasi goreng.",
            mood = MoodType.HAPPY,
            day = 6,
            month = 11,
            year = 2026
        )

        assertEquals("Masak Sendiri", entryWithTitle.displayTitle)
        assertEquals("6 November 2026", entryWithTitle.formattedDate)

        val entryWithoutTitle = JournalEntry(
            title = "",
            content = "Cerita tanpa judul.",
            mood = MoodType.TIRED,
            day = 10,
            month = 12,
            year = 2026
        )

        assertEquals("Jurnal 10 Desember", entryWithoutTitle.displayTitle)
        assertEquals("10 Desember 2026", entryWithoutTitle.formattedDate)
    }

    @Test
    fun updateJournal_updatesTitleContentMoodDate() {
        val (viewModel, _) = createTestViewModel()
        val original = viewModel.uiState.value.entries.first()

        val updated = original.copy(
            title = "Judul Hasil Edit",
            content = "Isi cerita hasil edit",
            mood = MoodType.STRESSED,
            day = 15,
            month = 12,
            year = 2026
        )

        viewModel.updateJournal(updated)

        val fetched = viewModel.getJournalById(original.id)
        assertNotNull(fetched)
        assertEquals("Judul Hasil Edit", fetched?.title)
        assertEquals("Isi cerita hasil edit", fetched?.content)
        assertEquals(MoodType.STRESSED, fetched?.mood)
        assertEquals(15, fetched?.day)
        assertEquals(12, fetched?.month)
        assertEquals(2026, fetched?.year)
    }

    @Test
    fun updateJournal_preservesOriginalIdAndCreatedAt() {
        val (viewModel, _) = createTestViewModel()
        val original = viewModel.uiState.value.entries.first()
        val originalCreatedAt = original.createdAt

        val updatedAttempt = original.copy(
            title = "Perubahan Judul",
            createdAt = 123456789L
        )

        viewModel.updateJournal(updatedAttempt)

        val fetched = viewModel.getJournalById(original.id)
        assertNotNull(fetched)
        assertEquals(original.id, fetched?.id)
        assertEquals(originalCreatedAt, fetched?.createdAt)
    }

    @Test
    fun updateJournal_doesNotDuplicateEntries() {
        val (viewModel, _) = createTestViewModel()
        val initialSize = viewModel.uiState.value.entries.size
        val original = viewModel.uiState.value.entries.first()

        val updated = original.copy(content = "Content updated tanpa duplikasi")
        viewModel.updateJournal(updated)

        assertEquals(initialSize, viewModel.uiState.value.entries.size)
    }

    @Test
    fun deleteJournal_removesEntryById() {
        val (viewModel, _) = createTestViewModel()
        val initialSize = viewModel.uiState.value.entries.size
        val targetId = viewModel.uiState.value.entries.first().id

        viewModel.deleteJournal(targetId)

        assertEquals(initialSize - 1, viewModel.uiState.value.entries.size)
        assertNull(viewModel.getJournalById(targetId))
    }

    @Test
    fun getJournalById_returnsNullAfterEntryIsDeleted() {
        val (viewModel, _) = createTestViewModel()
        val targetId = viewModel.uiState.value.entries.last().id

        assertNotNull(viewModel.getJournalById(targetId))
        viewModel.deleteJournal(targetId)
        assertNull(viewModel.getJournalById(targetId))
    }

    @Test
    fun weeklySummary_recalculatedAfterUpdateAndDelete() {
        val (viewModel, _) = createTestViewModel()
        val target = viewModel.uiState.value.entries.first()

        viewModel.deleteJournal(target.id)

        val updatedWeekly = viewModel.uiState.value.weeklySummary
        assertEquals(7, updatedWeekly.size)

        val daySummary = updatedWeekly.find {
            it.day == target.day && it.month == target.month && it.year == target.year
        }
        assertNotNull(daySummary)
    }

    @Test
    fun updateJournal_nonExistentId_doesNotChangeData() {
        val (viewModel, _) = createTestViewModel()
        val initialEntries = viewModel.uiState.value.entries

        val dummyNonExistent = JournalEntry(
            id = "non_existent_id_99999",
            title = "Dummy",
            content = "Dummy content",
            mood = MoodType.HAPPY,
            day = 1,
            month = 1,
            year = 2026
        )

        viewModel.updateJournal(dummyNonExistent)

        assertEquals(initialEntries, viewModel.uiState.value.entries)
    }

    // =========================================================================
    // TAHAP 2 PENGUJIAN BARU (INTEGRASI REPOSITORY, SESSION, EVENT, & ERROR)
    // =========================================================================

    @Test
    fun fetchJournals_success_loadsEntriesAndRecalculatesWeeklySummary() {
        val fakeRepo = FakeJournalRepository(sampleEntries())
        val viewModel = JournalViewModel(
            repository = fakeRepo,
            enableAutoSessionSync = false,
            initialEntries = emptyList(),
            coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        )

        viewModel.fetchJournals()
        val state = viewModel.uiState.value

        assertEquals(3, state.entries.size)
        assertEquals(7, state.weeklySummary.size)
        org.junit.Assert.assertFalse(state.isLoading)
        assertNull(state.errorMessage)
    }

    @Test
    fun fetchJournals_emptyResult_consideredSuccessWithoutError() {
        val fakeRepo = FakeJournalRepository(emptyList())
        val viewModel = JournalViewModel(
            repository = fakeRepo,
            enableAutoSessionSync = false,
            initialEntries = emptyList(),
            coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        )

        viewModel.fetchJournals()
        val state = viewModel.uiState.value

        assertTrue(state.entries.isEmpty())
        org.junit.Assert.assertFalse(state.isLoading)
        assertNull(state.errorMessage)
    }

    @Test
    fun fetchJournals_failure_setsErrorMessageAndStopsLoading() {
        val fakeRepo = FakeJournalRepository(sampleEntries())
        fakeRepo.shouldFailGet = true
        val viewModel = JournalViewModel(
            repository = fakeRepo,
            enableAutoSessionSync = false,
            initialEntries = emptyList(),
            coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        )

        viewModel.fetchJournals()
        val state = viewModel.uiState.value

        assertTrue(state.entries.isEmpty())
        org.junit.Assert.assertFalse(state.isLoading)
        assertEquals("Koneksi gagal saat memuat jurnal.", state.errorMessage)
    }

    @Test
    fun fetchJournals_doesNotDuplicateWhenAlreadyLoaded() {
        var callCount = 0
        val fakeRepo = object : FakeJournalRepository(sampleEntries()) {
            override suspend fun getJournals(): Result<JournalFetchResult> {
                callCount++
                return super.getJournals()
            }
        }
        val viewModel = JournalViewModel(
            repository = fakeRepo,
            enableAutoSessionSync = false,
            initialEntries = emptyList(),
            coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        )

        viewModel.fetchJournals()
        assertEquals(1, callCount)

        // Panggilan kedua tidak menduplikasi request
        viewModel.fetchJournals()
        assertEquals(1, callCount)
    }

    @Test
    fun fetchJournals_retryAfterFailure_succeeds() {
        val fakeRepo = FakeJournalRepository(sampleEntries())
        fakeRepo.shouldFailGet = true
        val viewModel = JournalViewModel(
            repository = fakeRepo,
            enableAutoSessionSync = false,
            initialEntries = emptyList(),
            coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        )

        viewModel.fetchJournals()
        assertNotNull(viewModel.uiState.value.errorMessage)

        // Perbaiki koneksi dan coba lagi (Retry)
        fakeRepo.shouldFailGet = false
        viewModel.fetchJournals()

        assertEquals(3, viewModel.uiState.value.entries.size)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun accountSwitch_clearsOldDataImmediatelyAndLoadsNewAccount() {
        val fakeRepo = FakeJournalRepository(sampleEntries(), activeUserId = "user_A")
        val viewModel = JournalViewModel(
            repository = fakeRepo,
            enableAutoSessionSync = false,
            initialEntries = emptyList(),
            coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        )

        viewModel.loadJournalsForUser("user_A")
        assertEquals(3, viewModel.uiState.value.entries.size)

        // Ganti akun ke user_B yang memiliki data berbeda
        fakeRepo.entries.clear()
        fakeRepo.entries.add(
            JournalEntry(
                id = "b_1",
                title = "Akun B Khusus",
                content = "Cerita Akun B",
                mood = MoodType.HAPPY,
                day = 1,
                month = 1,
                year = 2026
            )
        )
        fakeRepo.activeUserId = "user_B"

        viewModel.loadJournalsForUser("user_B")

        assertEquals(1, viewModel.uiState.value.entries.size)
        assertEquals("Akun B Khusus", viewModel.uiState.value.entries.first().title)
    }

    @Test
    fun accountSwitch_staleRequestFromOldAccountDoesNotOverwriteNewAccount() {
        val fakeRepo = FakeJournalRepository(sampleEntries(), activeUserId = "user_A")
        val viewModel = JournalViewModel(
            repository = fakeRepo,
            enableAutoSessionSync = false,
            initialEntries = emptyList(),
            coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        )

        // Panggil untuk user_A lalu langsung alihkan ke user_B
        viewModel.loadJournalsForUser("user_A")
        fakeRepo.entries.clear()
        viewModel.loadJournalsForUser("user_B")

        // Data akun B yang kosong tidak tertimpa data akun A
        assertTrue(viewModel.uiState.value.entries.isEmpty())
    }

    @Test
    fun logout_clearData_clearsAllStateAndLoadedFlags() {
        val fakeRepo = FakeJournalRepository(sampleEntries(), activeUserId = "user_A")
        val viewModel = JournalViewModel(
            repository = fakeRepo,
            enableAutoSessionSync = false,
            initialEntries = emptyList(),
            coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        )

        viewModel.loadJournalsForUser("user_A")
        assertEquals(3, viewModel.uiState.value.entries.size)

        // Logout
        viewModel.clearData()

        assertTrue(viewModel.uiState.value.entries.isEmpty())
        assertNull(viewModel.uiState.value.selectedMoodFilter)
        assertNull(viewModel.uiState.value.selectedGraphDay)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun addJournal_success_emitsSaveSuccessUiEvent() {
        val (viewModel, _) = createTestViewModel(initialEntries = emptyList())
        var eventReceived: JournalUiEvent? = null

        val collectJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined).launch {
            viewModel.uiEvent.collect { eventReceived = it }
        }

        val newEntry = JournalEntry(
            id = "new_save_id",
            title = "Jurnal Baru Berhasil",
            content = "Isi jurnal baru.",
            mood = MoodType.HAPPY,
            day = 5,
            month = 11,
            year = 2026
        )

        viewModel.addJournal(newEntry)

        assertEquals(JournalUiEvent.SaveSuccess, eventReceived)
        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(1, viewModel.uiState.value.entries.size)

        collectJob.cancel()
    }

    @Test
    fun addJournal_failure_doesNotEmitSaveSuccessAndSetsErrorMessage() {
        val fakeRepo = FakeJournalRepository(emptyList())
        fakeRepo.shouldFailAdd = true
        val (viewModel, _) = createTestViewModel(fakeRepo = fakeRepo, initialEntries = emptyList())
        var eventReceived: JournalUiEvent? = null

        val collectJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined).launch {
            viewModel.uiEvent.collect { eventReceived = it }
        }

        val newEntry = JournalEntry(
            id = "new_save_id",
            title = "Jurnal Gagal",
            content = "Isi jurnal gagal.",
            mood = MoodType.HAPPY,
            day = 5,
            month = 11,
            year = 2026
        )

        viewModel.addJournal(newEntry)

        assertNull(eventReceived)
        assertEquals("Gagal menyimpan ke database.", viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.entries.isEmpty())

        collectJob.cancel()
    }

    @Test
    fun updateJournal_success_emitsUpdateSuccessUiEvent() {
        val (viewModel, _) = createTestViewModel()
        var eventReceived: JournalUiEvent? = null

        val collectJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined).launch {
            viewModel.uiEvent.collect { eventReceived = it }
        }

        val target = viewModel.uiState.value.entries.first()
        val updated = target.copy(content = "Konten telah berhasil diedit.")

        viewModel.updateJournal(updated)

        assertEquals(JournalUiEvent.UpdateSuccess(target.id), eventReceived)
        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals("Konten telah berhasil diedit.", viewModel.getJournalById(target.id)?.content)

        collectJob.cancel()
    }

    @Test
    fun updateJournal_failure_doesNotEmitUpdateSuccessAndSetsErrorMessage() {
        val fakeRepo = FakeJournalRepository(sampleEntries())
        fakeRepo.shouldFailUpdate = true
        val (viewModel, _) = createTestViewModel(fakeRepo = fakeRepo)
        var eventReceived: JournalUiEvent? = null

        val collectJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined).launch {
            viewModel.uiEvent.collect { eventReceived = it }
        }

        val target = viewModel.uiState.value.entries.first()
        viewModel.updateJournal(target.copy(content = "Perubahan gagal"))

        assertNull(eventReceived)
        assertEquals("Gagal memperbarui ke database.", viewModel.uiState.value.errorMessage)

        collectJob.cancel()
    }

    @Test
    fun deleteJournal_success_emitsDeleteSuccessUiEvent() {
        val (viewModel, _) = createTestViewModel()
        var eventReceived: JournalUiEvent? = null

        val collectJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined).launch {
            viewModel.uiEvent.collect { eventReceived = it }
        }

        val targetId = viewModel.uiState.value.entries.first().id
        viewModel.deleteJournal(targetId)

        assertEquals(JournalUiEvent.DeleteSuccess, eventReceived)
        assertNull(viewModel.uiState.value.errorMessage)
        assertNull(viewModel.getJournalById(targetId))

        collectJob.cancel()
    }

    @Test
    fun deleteJournal_failure_doesNotEmitDeleteSuccess() {
        val fakeRepo = FakeJournalRepository(sampleEntries())
        fakeRepo.shouldFailDelete = true
        val (viewModel, _) = createTestViewModel(fakeRepo = fakeRepo)
        var eventReceived: JournalUiEvent? = null

        val collectJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined).launch {
            viewModel.uiEvent.collect { eventReceived = it }
        }

        val targetId = viewModel.uiState.value.entries.first().id
        viewModel.deleteJournal(targetId)

        assertNull(eventReceived)
        assertEquals("Gagal menghapus dari database.", viewModel.uiState.value.errorMessage)

        collectJob.cancel()
    }

    @Test
    fun fetchJournals_withInvalidRecords_loadsValidAndReportsInvalidCount() {
        val fakeRepo = FakeJournalRepository(sampleEntries())
        fakeRepo.invalidRecordCountToReturn = 2
        fakeRepo.invalidRecordDetailsToReturn = listOf(
            InvalidRecordDetail("bad_id_1", "IllegalArgumentException", "INVALID_MOOD"),
            InvalidRecordDetail("bad_id_2", "DateTimeParseException", "INVALID_TIMESTAMP")
        )

        val viewModel = JournalViewModel(
            repository = fakeRepo,
            enableAutoSessionSync = false,
            initialEntries = emptyList(),
            coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        )

        viewModel.fetchJournals()
        val state = viewModel.uiState.value

        // 3 record valid tetap berhasil dimuat
        assertEquals(3, state.entries.size)
        // Pesan error informatif tentang record yang tidak valid muncul
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("2 catatan jurnal"))
    }

    @Test
    fun clearErrorMessage_resetsErrorMessageToNull() {
        val fakeRepo = FakeJournalRepository(sampleEntries())
        fakeRepo.shouldFailGet = true
        val viewModel = JournalViewModel(
            repository = fakeRepo,
            enableAutoSessionSync = false,
            initialEntries = emptyList(),
            coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        )

        viewModel.fetchJournals()
        assertNotNull(viewModel.uiState.value.errorMessage)

        viewModel.clearErrorMessage()
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun refreshJournals_forcesReloadEvenIfAlreadyLoaded() {
        var callCount = 0
        val fakeRepo = object : FakeJournalRepository(sampleEntries()) {
            override suspend fun getJournals(): Result<JournalFetchResult> {
                callCount++
                return super.getJournals()
            }
        }
        val viewModel = JournalViewModel(
            repository = fakeRepo,
            enableAutoSessionSync = false,
            initialEntries = emptyList(),
            coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        )

        viewModel.fetchJournals()
        assertEquals(1, callCount)

        viewModel.refreshJournals()
        assertEquals(2, callCount)
    }

    @Test
    fun journalUpdatePayload_withNullPhotoPath_encodesExplicitNullInJson() {
        val entry = JournalEntry(
            id = "test-uuid-123",
            title = "Tes Judul",
            content = "Tes Isi Cerita",
            mood = MoodType.HAPPY,
            day = 6,
            month = 11,
            year = 2026,
            photoUri = null
        )
        val payload = entry.toUpdatePayload(photoPath = null)
        val jsonString = kotlinx.serialization.json.Json.encodeToString(JournalUpdatePayload.serializer(), payload)

        // Memastikan "photo_path":null disertakan secara eksplisit pada payload JSON
        assertTrue(jsonString.contains("\"photo_path\":null") || jsonString.contains("\"photo_path\": null"))
    }
}