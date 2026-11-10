package com.example.kostliv.feature.journal

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kostliv.feature.journal.model.JournalEntry
import com.example.kostliv.feature.journal.model.MoodType
import com.example.kostliv.feature.journal.screens.AddJournalScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AddJournalScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun test1_clickSaveWhenContentIsEmpty_showsErrorAndDoesNotCallOnSave() {
        var savedJournal: JournalEntry? = null

        composeTestRule.setContent {
            AddJournalScreen(
                onBack = {},
                onSave = { savedJournal = it }
            )
        }

        composeTestRule.onNodeWithText("Simpan jurnal").performClick()

        // Verifikasi error message muncul
        composeTestRule.onNodeWithText("Isi cerita wajib diisi.").assertIsDisplayed()

        // Verifikasi onSave tidak dipanggil
        assertNull(savedJournal)
    }

    @Test
    fun test2_fillContentAndClickSave_callsOnSaveWithCorrectEntry() {
        var savedJournal: JournalEntry? = null

        composeTestRule.setContent {
            AddJournalScreen(
                onBack = {},
                onSave = { savedJournal = it }
            )
        }

        val testContent = "Hari ini sangat menyenangkan bisa belajar Compose UI Testing."
        composeTestRule.onNodeWithText("Tidak perlu sempurna. Tulis saja apa yang kamu rasakan hari ini...")
            .performTextInput(testContent)

        composeTestRule.onNodeWithText("Simpan jurnal").performClick()

        assertNotNull(savedJournal)
        assertEquals(testContent, savedJournal?.content)
    }

    @Test
    fun test3_emptyTitle_isAllowed() {
        var savedJournal: JournalEntry? = null

        composeTestRule.setContent {
            AddJournalScreen(
                onBack = {},
                onSave = { savedJournal = it }
            )
        }

        // Judul dibiarkan kosong, hanya isi cerita yang diisi
        val testContent = "Cerita tanpa judul."
        composeTestRule.onNodeWithText("Tidak perlu sempurna. Tulis saja apa yang kamu rasakan hari ini...")
            .performTextInput(testContent)

        composeTestRule.onNodeWithText("Simpan jurnal").performClick()

        assertNotNull(savedJournal)
        assertEquals("", savedJournal?.title)
        assertEquals(testContent, savedJournal?.content)
    }

    @Test
    fun test4_selectDifferentMoodAndSave_updatesMoodInJournalEntry() {
        var savedJournal: JournalEntry? = null

        composeTestRule.setContent {
            AddJournalScreen(
                onBack = {},
                onSave = { savedJournal = it }
            )
        }

        // Pilih mood "Lelah"
        composeTestRule.onNodeWithText("Lelah").performClick()

        val testContent = "Sangat lelah setelah seharian praktikum."
        composeTestRule.onNodeWithText("Tidak perlu sempurna. Tulis saja apa yang kamu rasakan hari ini...")
            .performTextInput(testContent)

        composeTestRule.onNodeWithText("Simpan jurnal").performClick()

        assertNotNull(savedJournal)
        assertEquals(MoodType.TIRED, savedJournal?.mood)
    }

    @Test
    fun test5_typeContentWithLeadingAndTrailingSpaces_isTrimmedOnSave() {
        var savedJournal: JournalEntry? = null

        composeTestRule.setContent {
            AddJournalScreen(
                onBack = {},
                onSave = { savedJournal = it }
            )
        }

        composeTestRule.onNodeWithText("Beri judul ceritamu")
            .performTextInput("  Judul Dengan Spasi  ")

        composeTestRule.onNodeWithText("Tidak perlu sempurna. Tulis saja apa yang kamu rasakan hari ini...")
            .performTextInput("   Cerita dengan spasi di awal dan akhir   ")

        composeTestRule.onNodeWithText("Simpan jurnal").performClick()

        assertNotNull(savedJournal)
        assertEquals("Judul Dengan Spasi", savedJournal?.title)
        assertEquals("Cerita dengan spasi di awal dan akhir", savedJournal?.content)
    }

    @Test
    fun test6_clickBackButton_triggersOnBackCallback() {
        var backClicked = false

        composeTestRule.setContent {
            AddJournalScreen(
                onBack = { backClicked = true },
                onSave = {}
            )
        }

        composeTestRule.onNodeWithContentDescription("Kembali").performClick()

        assertTrue(backClicked)
    }
}
