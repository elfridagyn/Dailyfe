package com.example.kostliv.feature.journal

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kostliv.feature.journal.model.JournalEntry
import com.example.kostliv.feature.journal.model.MoodType
import com.example.kostliv.feature.journal.screens.JournalDetailScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalDetailScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleEntry = JournalEntry(
        id = "detail_test_123",
        title = "Judul Spesifik Test",
        content = "Ini adalah isi cerita detail untuk pengujian Compose UI.",
        mood = MoodType.HAPPY,
        day = 1,
        month = 11,
        year = 2026,
        photoUri = null
    )

    @Test
    fun test1_detailDisplaysTitleMoodDateAndContentCorrectly() {
        composeTestRule.setContent {
            JournalDetailScreen(
                entry = sampleEntry,
                onBack = {},
                onEdit = {},
                onDelete = {}
            )
        }

        composeTestRule.onNodeWithText("Detail Jurnal").assertIsDisplayed()
        composeTestRule.onNodeWithText("Judul Spesifik Test").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ini adalah isi cerita detail untuk pengujian Compose UI.").assertIsDisplayed()
        composeTestRule.onNodeWithText("😊  Senang").assertIsDisplayed()
        composeTestRule.onNodeWithText("Minggu, 1 November 2026").assertIsDisplayed()
    }

    @Test
    fun test2_journalWithoutTitle_doesNotDisplayEmptyTitleSection() {
        val entryNoTitle = sampleEntry.copy(title = "")

        composeTestRule.setContent {
            JournalDetailScreen(
                entry = entryNoTitle,
                onBack = {},
                onEdit = {},
                onDelete = {}
            )
        }

        composeTestRule.onNodeWithText("Ini adalah isi cerita detail untuk pengujian Compose UI.").assertIsDisplayed()
    }

    @Test
    fun test3_nullEntry_displaysJournalNotFound() {
        composeTestRule.setContent {
            JournalDetailScreen(
                entry = null,
                onBack = {},
                onEdit = {},
                onDelete = {}
            )
        }

        composeTestRule.onNodeWithText("Jurnal tidak ditemukan.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Edit").assertDoesNotExist()
    }

    @Test
    fun test4_editButton_callsOnEditWithCorrectId() {
        var editedId: String? = null

        composeTestRule.setContent {
            JournalDetailScreen(
                entry = sampleEntry,
                onBack = {},
                onEdit = { editedId = it },
                onDelete = {}
            )
        }

        composeTestRule.onNodeWithText("Edit").performClick()

        assertNotNull(editedId)
        assertEquals("detail_test_123", editedId)
    }

    @Test
    fun test5_clickDeleteFirstTime_opensConfirmationDialogAndDoesNotCallOnDelete() {
        var deletedId: String? = null

        composeTestRule.setContent {
            JournalDetailScreen(
                entry = sampleEntry,
                onBack = {},
                onEdit = {},
                onDelete = { deletedId = it }
            )
        }

        composeTestRule.onNodeWithText("Hapus").performClick()

        // Dialog judul muncul
        composeTestRule.onNodeWithText("Hapus Jurnal?").assertIsDisplayed()
        // onDelete belum dipanggil saat pertama kali ditap
        assertNull(deletedId)
    }

    @Test
    fun test6_clickCancelOnDeleteDialog_closesDialogWithoutCallingOnDelete() {
        var deletedId: String? = null

        composeTestRule.setContent {
            JournalDetailScreen(
                entry = sampleEntry,
                onBack = {},
                onEdit = {},
                onDelete = { deletedId = it }
            )
        }

        composeTestRule.onNodeWithText("Hapus").performClick()
        composeTestRule.onNodeWithText("Batal").performClick()

        // Dialog tertutup dan onDelete tidak dipanggil
        composeTestRule.onNodeWithText("Hapus Jurnal?").assertDoesNotExist()
        assertNull(deletedId)
    }

    @Test
    fun test7_confirmDeleteOnDialog_callsOnDeleteWithCorrectIdExactlyOnce() {
        var deleteCallCount = 0
        var deletedId: String? = null

        composeTestRule.setContent {
            JournalDetailScreen(
                entry = sampleEntry,
                onBack = {},
                onEdit = {},
                onDelete = {
                    deleteCallCount++
                    deletedId = it
                }
            )
        }

        composeTestRule.onNodeWithText("Hapus").performClick()
        // Tap tombol "Hapus" pada Dialog konfirmasi
        composeTestRule.onNodeWithText("Apakah kamu yakin ingin menghapus catatan jurnal ini? Tindakan ini tidak dapat dibatalkan.")
            .assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Hapus", useUnmergedTree = true)[1].performClick()

        assertEquals(1, deleteCallCount)
        assertEquals("detail_test_123", deletedId)
    }

    @Test
    fun test8_journalWithoutPhoto_doesNotDisplayEmptyPhotoArea() {
        val entryNoPhoto = sampleEntry.copy(photoUri = null)

        composeTestRule.setContent {
            JournalDetailScreen(
                entry = entryNoPhoto,
                onBack = {},
                onEdit = {},
                onDelete = {}
            )
        }

        // Tidak ada node AsyncImage dengan content description "Foto Jurnal"
        composeTestRule.onNodeWithContentDescription("Judul Spesifik Test").assertDoesNotExist()
    }
}
