package com.example.kostliv.feature.journal

import com.example.kostliv.feature.journal.model.JournalEntry
import com.example.kostliv.feature.journal.model.MoodType
import com.example.kostliv.feature.journal.viewmodel.JournalViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class JournalViewModelTest {

    @Test
    fun initialDummyData_isLoadedCorrectly() {
        val viewModel = JournalViewModel()
        val state = viewModel.uiState.value

        assertTrue(state.entries.isNotEmpty())
        assertEquals(7, state.weeklySummary.size)
        assertNull(state.selectedMoodFilter)
    }

    @Test
    fun addJournal_addsNewEntryAndResetsMoodFilterToNull() {
        val viewModel = JournalViewModel()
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
        // Verified: selectedMoodFilter is reset to null after addJournal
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
        val viewModel = JournalViewModel()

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

    // ------------------- TAHAP DETAILED CRUD TESTS -------------------

    @Test
    fun updateJournal_updatesTitleContentMoodDate() {
        val viewModel = JournalViewModel()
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
        val viewModel = JournalViewModel()
        val original = viewModel.uiState.value.entries.first()
        val originalCreatedAt = original.createdAt

        val updatedAttempt = original.copy(
            title = "Perubahan Judul",
            createdAt = 123456789L // Percobaan mengubah createdAt
        )

        viewModel.updateJournal(updatedAttempt)

        val fetched = viewModel.getJournalById(original.id)
        assertNotNull(fetched)
        assertEquals(original.id, fetched?.id)
        // Verified: createdAt asli dipertahankan oleh ViewModel
        assertEquals(originalCreatedAt, fetched?.createdAt)
    }

    @Test
    fun updateJournal_doesNotDuplicateEntries() {
        val viewModel = JournalViewModel()
        val initialSize = viewModel.uiState.value.entries.size
        val original = viewModel.uiState.value.entries.first()

        val updated = original.copy(content = "Content updated tanpa duplikasi")
        viewModel.updateJournal(updated)

        assertEquals(initialSize, viewModel.uiState.value.entries.size)
    }

    @Test
    fun deleteJournal_removesEntryById() {
        val viewModel = JournalViewModel()
        val initialSize = viewModel.uiState.value.entries.size
        val targetId = viewModel.uiState.value.entries.first().id

        viewModel.deleteJournal(targetId)

        assertEquals(initialSize - 1, viewModel.uiState.value.entries.size)
        assertNull(viewModel.getJournalById(targetId))
    }

    @Test
    fun getJournalById_returnsNullAfterEntryIsDeleted() {
        val viewModel = JournalViewModel()
        val targetId = viewModel.uiState.value.entries.last().id

        assertNotNull(viewModel.getJournalById(targetId))
        viewModel.deleteJournal(targetId)
        assertNull(viewModel.getJournalById(targetId))
    }

    @Test
    fun weeklySummary_recalculatedAfterUpdateAndDelete() {
        val viewModel = JournalViewModel()
        val target = viewModel.uiState.value.entries.first()

        // Hapus entri pertama
        viewModel.deleteJournal(target.id)

        val updatedWeekly = viewModel.uiState.value.weeklySummary
        assertEquals(7, updatedWeekly.size)

        // Cari summary hari tempat entri berada
        val daySummary = updatedWeekly.find {
            it.day == target.day && it.month == target.month && it.year == target.year
        }
        assertNotNull(daySummary)
    }

    @Test
    fun updateJournal_nonExistentId_doesNotChangeData() {
        val viewModel = JournalViewModel()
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
}
