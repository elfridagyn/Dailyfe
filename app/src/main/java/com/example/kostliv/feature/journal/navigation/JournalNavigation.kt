package com.example.kostliv.feature.journal.navigation

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kostliv.feature.journal.screens.AddJournalScreen
import com.example.kostliv.feature.journal.screens.EditJournalScreen
import com.example.kostliv.feature.journal.screens.JournalDetailScreen
import com.example.kostliv.feature.journal.screens.JournalScreen
import com.example.kostliv.feature.journal.viewmodel.JournalViewModel

/**
 * Definisi rute string terpusat untuk modul Journal.
 */
object JournalNavRoutes {
    const val OVERVIEW = "journal"
    const val FORM = "journal_form"
    const val DETAIL = "journal_detail/{journalId}"
    const val EDIT = "journal_edit/{journalId}"

    fun detail(journalId: String) = "journal_detail/$journalId"
    fun edit(journalId: String) = "journal_edit/$journalId"
}

/**
 * Extension function NavGraphBuilder untuk mendaftarkan rute Journal ke NavHost utama.
 * Mematuhi arsitektur Single NavController dan Single NavHost yang dikendalikan oleh Router utama.
 */
fun NavGraphBuilder.journalGraph(
    navController: NavController,
    journalViewModel: JournalViewModel,
    readBytesAndNameFromUri: (Context, String?) -> Triple<ByteArray?, String?, String?>
) {
    composable(JournalNavRoutes.OVERVIEW) {
        val uiState by journalViewModel.uiState.collectAsState()
        JournalScreen(
            uiState = uiState,
            onCardClick = { id -> navController.navigate(JournalNavRoutes.detail(id)) },
            onMoodFilterSelected = { mood -> journalViewModel.selectMoodFilter(mood) },
            onDayChartClick = { daySummary -> journalViewModel.selectGraphDay(daySummary) },
            onAddNewJournal = { navController.navigate(JournalNavRoutes.FORM) },
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(JournalNavRoutes.FORM) {
        val context = LocalContext.current
        AddJournalScreen(
            onBack = { navController.popBackStack() },
            onSave = { newEntry ->
                val (bytes, fileName, mimeType) = readBytesAndNameFromUri(context, newEntry.photoUri)
                journalViewModel.addJournal(newEntry, bytes, fileName, mimeType)
            }
        )
    }

    composable(
        route = JournalNavRoutes.DETAIL,
        arguments = listOf(navArgument("journalId") { type = NavType.StringType })
    ) { backStackEntry ->
        val journalId = backStackEntry.arguments?.getString("journalId")
        val uiState by journalViewModel.uiState.collectAsState()
        val currentEntry = uiState.entries.find { it.id == journalId }

        JournalDetailScreen(
            entry = currentEntry,
            onBack = { navController.popBackStack() },
            onEdit = { id -> navController.navigate(JournalNavRoutes.edit(id)) },
            onDelete = { id -> journalViewModel.deleteJournal(id) }
        )
    }

    composable(
        route = JournalNavRoutes.EDIT,
        arguments = listOf(navArgument("journalId") { type = NavType.StringType })
    ) { backStackEntry ->
        val context = LocalContext.current
        val journalId = backStackEntry.arguments?.getString("journalId")
        val uiState by journalViewModel.uiState.collectAsState()
        val currentEntry = uiState.entries.find { it.id == journalId }

        EditJournalScreen(
            entry = currentEntry,
            onBack = { navController.popBackStack() },
            onSave = { updatedEntry ->
                val oldPhotoUri = currentEntry?.photoUri
                val newPhotoUri = updatedEntry.photoUri
                val removeImage = oldPhotoUri != null && newPhotoUri == null
                val isNewImage = newPhotoUri != null && newPhotoUri != oldPhotoUri && newPhotoUri.startsWith("content://")

                val (bytes, fileName, mimeType) = if (isNewImage) {
                    readBytesAndNameFromUri(context, newPhotoUri)
                } else {
                    Triple(null, null, null)
                }

                journalViewModel.updateJournal(
                    updatedEntry = updatedEntry,
                    newImageBytes = bytes,
                    newImageFileName = fileName,
                    newImageMimeType = mimeType,
                    removeExistingImage = removeImage
                )
                journalViewModel.selectMoodFilter(null)
            }
        )
    }
}
