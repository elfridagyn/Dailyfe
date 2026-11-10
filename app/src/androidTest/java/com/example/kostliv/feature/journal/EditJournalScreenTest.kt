package com.example.kostliv.feature.journal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kostliv.feature.journal.model.JournalEntry
import com.example.kostliv.feature.journal.model.MoodType
import com.example.kostliv.feature.journal.screens.EditJournalScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EditJournalScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleEntry = JournalEntry(
        id = "existing_id_999",
        title = "Judul Awal",
        content = "Isi cerita awal sebelum diedit",
        mood = MoodType.NORMAL,
        day = 1,
        month = 11,
        year = 2026,
        createdAt = 1700000000000L,
        photoUri = null
    )

    @Test
    fun test1_oldDataPreFilledCorrectly() {
        composeTestRule.setContent {
            EditJournalScreen(
                entry = sampleEntry,
                onBack = {},
                onSave = {}
            )
        }

        // Verifikasi data awal terisi di form
        composeTestRule.onNodeWithText("Judul Awal").assertIsDisplayed()
        composeTestRule.onNodeWithText("Isi cerita awal sebelum diedit").assertIsDisplayed()
        composeTestRule.onNodeWithText("Biasa").assertIsDisplayed()
        composeTestRule.onNodeWithText("1 November 2026").assertIsDisplayed()
    }

    @Test
    fun test2_editingTitleAndContent_savesUpdatedValues() {
        var savedJournal: JournalEntry? = null

        composeTestRule.setContent {
            EditJournalScreen(
                entry = sampleEntry,
                onBack = {},
                onSave = { savedJournal = it }
            )
        }

        // Edit Judul
        composeTestRule.onNodeWithText("Judul Awal").performTextClearance()
        composeTestRule.onNodeWithText("Beri judul ceritamu").performTextInput("Judul Baru")

        // Edit Cerita
        composeTestRule.onNodeWithText("Isi cerita awal sebelum diedit").performTextClearance()
        composeTestRule.onNodeWithText("Tidak perlu sempurna. Tulis saja apa yang kamu rasakan hari ini...")
            .performTextInput("Isi cerita baru setelah diedit")

        // Simpan
        composeTestRule.onNodeWithText("Simpan Perubahan").performClick()

        assertNotNull(savedJournal)
        assertEquals("Judul Baru", savedJournal?.title)
        assertEquals("Isi cerita baru setelah diedit", savedJournal?.content)
    }

    @Test
    fun test3_changingMood_savesNewMood() {
        var savedJournal: JournalEntry? = null

        composeTestRule.setContent {
            EditJournalScreen(
                entry = sampleEntry,
                onBack = {},
                onSave = { savedJournal = it }
            )
        }

        // Ubah mood dari Biasa ke Stres
        composeTestRule.onNodeWithText("Stres").performClick()
        composeTestRule.onNodeWithText("Simpan Perubahan").performClick()

        assertNotNull(savedJournal)
        assertEquals(MoodType.STRESSED, savedJournal?.mood)
    }

    @Test
    fun test4_saveWithEmptyContent_doesNotCallOnSaveAndShowsError() {
        var savedJournal: JournalEntry? = null

        composeTestRule.setContent {
            EditJournalScreen(
                entry = sampleEntry,
                onBack = {},
                onSave = { savedJournal = it }
            )
        }

        // Kosongkan cerita
        composeTestRule.onNodeWithText("Isi cerita awal sebelum diedit").performTextClearance()
        composeTestRule.onNodeWithText("Simpan Perubahan").performClick()

        // Verifikasi error
        composeTestRule.onNodeWithText("Isi cerita wajib diisi.").assertIsDisplayed()
        assertNull(savedJournal)
    }

    @Test
    fun test5_titleCanBeCleared() {
        var savedJournal: JournalEntry? = null

        composeTestRule.setContent {
            EditJournalScreen(
                entry = sampleEntry,
                onBack = {},
                onSave = { savedJournal = it }
            )
        }

        // Kosongkan judul
        composeTestRule.onNodeWithText("Judul Awal").performTextClearance()
        composeTestRule.onNodeWithText("Simpan Perubahan").performClick()

        assertNotNull(savedJournal)
        assertEquals("", savedJournal?.title)
        assertEquals("Isi cerita awal sebelum diedit", savedJournal?.content)
    }

    @Test
    fun test6_idAndCreatedAtRemainIdenticalAfterEdit() {
        var savedJournal: JournalEntry? = null

        composeTestRule.setContent {
            EditJournalScreen(
                entry = sampleEntry,
                onBack = {},
                onSave = { savedJournal = it }
            )
        }

        composeTestRule.onNodeWithText("Simpan Perubahan").performClick()

        assertNotNull(savedJournal)
        assertEquals(sampleEntry.id, savedJournal?.id)
        assertEquals(sampleEntry.createdAt, savedJournal?.createdAt)
    }

    @Test
    fun test7_clickBackButton_doesNotCallOnSave() {
        var backClicked = false
        var savedJournal: JournalEntry? = null

        composeTestRule.setContent {
            EditJournalScreen(
                entry = sampleEntry,
                onBack = { backClicked = true },
                onSave = { savedJournal = it }
            )
        }

        composeTestRule.onNodeWithContentDescription("Batal").performClick()

        assertTrue(backClicked)
        assertNull(savedJournal)
    }

    @Test
    fun test8_nullEntry_showsJournalNotFoundMessage() {
        composeTestRule.setContent {
            EditJournalScreen(
                entry = null,
                onBack = {},
                onSave = {}
            )
        }

        composeTestRule.onNodeWithText("Jurnal tidak ditemukan.").assertIsDisplayed()
    }

    @Test
    fun test9_changingEntryWithDifferentId_updatesFormStateWithoutLeaking() {
        val entry1 = sampleEntry
        val entry2 = JournalEntry(
            id = "entry_222",
            title = "Judul Entry Kedua",
            content = "Konten entry kedua",
            mood = MoodType.HAPPY,
            day = 5,
            month = 11,
            year = 2026
        )

        var currentEntry by mutableStateOf(entry1)

        composeTestRule.setContent {
            EditJournalScreen(
                entry = currentEntry,
                onBack = {},
                onSave = {}
            )
        }

        // Verifikasi entry1 tampil
        composeTestRule.onNodeWithText("Judul Awal").assertIsDisplayed()

        // Ganti entry ke entry2
        currentEntry = entry2

        // Verifikasi entry2 tampil dan state diperbarui
        composeTestRule.onNodeWithText("Judul Entry Kedua").assertIsDisplayed()
        composeTestRule.onNodeWithText("Konten entry kedua").assertIsDisplayed()
    }
}
