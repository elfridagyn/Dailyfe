package com.example.kostliv.feature.journal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kostliv.data.ActionType
import com.example.kostliv.data.ActivityNotificationManager
import com.example.kostliv.data.NotificationCategory
import com.example.kostliv.data.remote.SupabaseClient
import com.example.kostliv.feature.journal.model.JournalEntry
import com.example.kostliv.feature.journal.model.MoodType
import com.example.kostliv.feature.journal.repository.JournalRepository
import com.example.kostliv.feature.journal.repository.JournalRepositoryImpl
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Event navigasi satu kali (One-time UI Event) yang dikirim setelah operasi remote berhasil.
 */
sealed interface JournalUiEvent {
    data object SaveSuccess : JournalUiEvent
    data class UpdateSuccess(val journalId: String) : JournalUiEvent
    data object DeleteSuccess : JournalUiEvent
}

data class DailyMoodSummary(
    val day: Int,
    val month: Int,
    val year: Int,
    val dayLabel: String,
    val journalCount: Int,
    val latestMood: MoodType?,
    val barFraction: Float
)

data class JournalUiState(
    val entries: List<JournalEntry> = emptyList(),
    val selectedMoodFilter: MoodType? = null,
    val weeklySummary: List<DailyMoodSummary> = emptyList(),
    val selectedGraphDay: DailyMoodSummary? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val filteredEntries: List<JournalEntry>
        get() {
            val list = if (selectedMoodFilter == null) {
                entries
            } else {
                entries.filter { it.mood == selectedMoodFilter }
            }
            return list.sortedWith(
                compareByDescending<JournalEntry> { it.year }
                    .thenByDescending { it.month }
                    .thenByDescending { it.day }
                    .thenByDescending { it.createdAt }
            )
        }
}

class JournalViewModel(
    private val repository: JournalRepository = JournalRepositoryImpl(),
    private val enableAutoSessionSync: Boolean = true,
    initialEntries: List<JournalEntry> = emptyList(),
    coroutineScope: kotlinx.coroutines.CoroutineScope? = null
) : ViewModel() {

    private val scope: kotlinx.coroutines.CoroutineScope by lazy {
        coroutineScope ?: viewModelScope
    }

    private val _uiState = MutableStateFlow(
        JournalUiState(
            entries = initialEntries,
            weeklySummary = calculateWeeklySummary(initialEntries)
        )
    )
    val uiState: StateFlow<JournalUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<JournalUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    private var currentLoadedUserId: String? = null
    private var hasLoadedSuccessfullyForUser: String? = null
    private var fetchJob: Job? = null

    init {
        if (enableAutoSessionSync) {
            observeAuthSession()
        }
    }

    private fun observeAuthSession() {
        scope.launch {
            try {
                SupabaseClient.client.auth.sessionStatus.collect { status ->
                    when (status) {
                        is SessionStatus.Authenticated -> {
                            val actualUserId = status.session.user?.id ?: repository.getCurrentUserId()
                            loadJournalsForUser(actualUserId, forceRefresh = false)
                        }
                        is SessionStatus.NotAuthenticated -> {
                            clearData()
                        }
                        else -> Unit
                    }
                }
            } catch (_: Exception) {
                val fallbackUserId = repository.getCurrentUserId()
                loadJournalsForUser(fallbackUserId, forceRefresh = false)
            }
        }
    }

    // ------------------- LOAD & SYNC DATA -------------------

    fun loadJournalsForUser(userId: String?, forceRefresh: Boolean = false) {
        if (userId == null) {
            clearData()
            return
        }

        // Pergantian akun: batalkan request lama dan bersihkan data lama seketika
        if (userId != currentLoadedUserId) {
            fetchJob?.cancel()
            currentLoadedUserId = userId
            hasLoadedSuccessfullyForUser = null
            _uiState.update {
                it.copy(
                    entries = emptyList(),
                    weeklySummary = calculateWeeklySummary(emptyList()),
                    selectedMoodFilter = null,
                    selectedGraphDay = null,
                    isLoading = true,
                    errorMessage = null
                )
            }
        } else {
            // Akun yang sama
            if (!forceRefresh) {
                // Sudah pernah dimuat sukses untuk akun ini (meskipun entries kosong)
                if (hasLoadedSuccessfullyForUser == userId) {
                    return
                }
                // Request sedang berjalan untuk user yang sama
                if (fetchJob?.isActive == true) {
                    return
                }
            }
        }

        val targetUserId = userId
        fetchJob?.cancel()
        fetchJob = scope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getJournals()

            // Perlindungan Stale Request: jika akun berubah saat request berjalan, abaikan hasil
            if (targetUserId != currentLoadedUserId) return@launch

            result.onSuccess { fetchResult ->
                if (targetUserId != currentLoadedUserId) return@onSuccess
                hasLoadedSuccessfullyForUser = targetUserId
                val updatedWeekly = calculateWeeklySummary(fetchResult.entries)

                _uiState.update { state ->
                    state.copy(
                        entries = fetchResult.entries,
                        weeklySummary = updatedWeekly,
                        isLoading = false,
                        errorMessage = if (fetchResult.invalidRecordCount > 0) {
                            "Terdapat ${fetchResult.invalidRecordCount} catatan jurnal yang tidak dapat dimuat karena data tidak valid."
                        } else null,
                        selectedGraphDay = state.selectedGraphDay?.let { selected ->
                            updatedWeekly.find {
                                it.day == selected.day && it.month == selected.month && it.year == selected.year
                            }
                        }
                    )
                }
            }.onFailure { error ->
                if (targetUserId != currentLoadedUserId) return@onFailure
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal memuat jurnal."
                    )
                }
            }
        }
    }

    fun fetchJournals() {
        loadJournalsForUser(repository.getCurrentUserId(), forceRefresh = false)
    }

    fun refreshJournals() {
        loadJournalsForUser(repository.getCurrentUserId(), forceRefresh = true)
    }

    // ------------------- CRUD OPERATIONS -------------------

    fun addJournal(
        entry: JournalEntry,
        imageBytes: ByteArray? = null,
        imageFileName: String? = null,
        imageMimeType: String? = null
    ) {
        scope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.addJournal(entry, imageBytes, imageFileName, imageMimeType)

            result.onSuccess { savedEntry ->
                ActivityNotificationManager.addNotification(
                    title = "Jurnal Ditambahkan",
                    message = "Menambahkan jurnal '${savedEntry.title}'",
                    category = NotificationCategory.JOURNAL,
                    actionType = ActionType.ADD
                )
                val updatedList = listOf(savedEntry) + _uiState.value.entries.filterNot { it.id == savedEntry.id }
                val updatedWeekly = calculateWeeklySummary(updatedList)

                _uiState.update { state ->
                    state.copy(
                        entries = updatedList,
                        weeklySummary = updatedWeekly,
                        selectedMoodFilter = null,
                        isLoading = false,
                        errorMessage = null,
                        selectedGraphDay = state.selectedGraphDay?.let { selected ->
                            updatedWeekly.find {
                                it.day == selected.day && it.month == selected.month && it.year == selected.year
                            }
                        }
                    )
                }
                _uiEvent.send(JournalUiEvent.SaveSuccess)
            }.onFailure { error ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal menyimpan jurnal."
                    )
                }
            }
        }
    }

    fun updateJournal(
        updatedEntry: JournalEntry,
        newImageBytes: ByteArray? = null,
        newImageFileName: String? = null,
        newImageMimeType: String? = null,
        removeExistingImage: Boolean = false
    ) {
        scope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.updateJournal(updatedEntry, newImageBytes, newImageFileName, newImageMimeType, removeExistingImage)

            result.onSuccess { savedEntry ->
                ActivityNotificationManager.addNotification(
                    title = "Jurnal Diubah",
                    message = "Mengubah jurnal '${savedEntry.title}'",
                    category = NotificationCategory.JOURNAL,
                    actionType = ActionType.EDIT
                )
                val updatedList = _uiState.value.entries.map {
                    if (it.id == savedEntry.id) savedEntry else it
                }
                val updatedWeekly = calculateWeeklySummary(updatedList)

                _uiState.update { state ->
                    state.copy(
                        entries = updatedList,
                        weeklySummary = updatedWeekly,
                        isLoading = false,
                        errorMessage = null,
                        selectedGraphDay = state.selectedGraphDay?.let { selected ->
                            updatedWeekly.find {
                                it.day == selected.day && it.month == selected.month && it.year == selected.year
                            }
                        }
                    )
                }
                _uiEvent.send(JournalUiEvent.UpdateSuccess(savedEntry.id))
            }.onFailure { error ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal memperbarui jurnal."
                    )
                }
            }
        }
    }

    fun deleteJournal(id: String) {
        scope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.deleteJournal(id)

            result.onSuccess {
                ActivityNotificationManager.addNotification(
                    title = "Jurnal Dihapus",
                    message = "Menghapus entri jurnal",
                    category = NotificationCategory.JOURNAL,
                    actionType = ActionType.DELETE
                )
                val updatedList = _uiState.value.entries.filterNot { it.id == id }
                val updatedWeekly = calculateWeeklySummary(updatedList)

                _uiState.update { state ->
                    state.copy(
                        entries = updatedList,
                        weeklySummary = updatedWeekly,
                        isLoading = false,
                        errorMessage = null,
                        selectedGraphDay = state.selectedGraphDay?.let { selected ->
                            updatedWeekly.find {
                                it.day == selected.day && it.month == selected.month && it.year == selected.year
                            }
                        }
                    )
                }
                _uiEvent.send(JournalUiEvent.DeleteSuccess)
            }.onFailure { error ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal menghapus jurnal."
                    )
                }
            }
        }
    }

    fun clearData() {
        fetchJob?.cancel()
        currentLoadedUserId = null
        hasLoadedSuccessfullyForUser = null
        _uiState.value = JournalUiState(
            weeklySummary = calculateWeeklySummary(emptyList())
        )
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun getJournalById(id: String): JournalEntry? {
        return _uiState.value.entries.find { it.id == id }
    }

    // ------------------- FILTER MOOD -------------------

    fun selectMoodFilter(mood: MoodType?) {
        _uiState.update { it.copy(selectedMoodFilter = mood) }
    }

    // ------------------- GRAPH SELECTION -------------------

    fun selectGraphDay(daySummary: DailyMoodSummary?) {
        _uiState.update { it.copy(selectedGraphDay = daySummary) }
    }

    fun clearSelectedGraphDay() {
        _uiState.update { it.copy(selectedGraphDay = null) }
    }

    // ------------------- WEEKLY CHART CALCULATION -------------------

    fun calculateWeeklySummary(
        entries: List<JournalEntry>,
        referenceCalendar: Calendar = Calendar.getInstance()
    ): List<DailyMoodSummary> {
        val cal = (referenceCalendar.clone() as Calendar).apply {
            firstDayOfWeek = Calendar.MONDAY
        }

        val currentDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val daysFromMonday = if (currentDayOfWeek == Calendar.SUNDAY) {
            6
        } else {
            currentDayOfWeek - Calendar.MONDAY
        }
        cal.add(Calendar.DAY_OF_MONTH, -daysFromMonday)

        val labels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
        val daysInfo = mutableListOf<Triple<Int, Int, Int>>() // day, month (1-12), year

        for (i in 0 until 7) {
            val d = cal.get(Calendar.DAY_OF_MONTH)
            val m = cal.get(Calendar.MONTH) + 1
            val y = cal.get(Calendar.YEAR)
            daysInfo.add(Triple(d, m, y))
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        val dailyMatches = daysInfo.map { (d, m, y) ->
            val dayEntries = entries.filter { it.day == d && it.month == m && it.year == y }
            val count = dayEntries.size
            val latest = dayEntries.maxByOrNull { it.createdAt }?.mood
            Triple(count, latest, Triple(d, m, y))
        }

        val maxCount = dailyMatches.maxOfOrNull { it.first } ?: 0

        return dailyMatches.mapIndexed { index, (count, latestMood, date) ->
            val (d, m, y) = date
            val fraction = if (maxCount > 0 && count > 0) {
                count.toFloat() / maxCount.toFloat()
            } else {
                0f
            }

            DailyMoodSummary(
                day = d,
                month = m,
                year = y,
                dayLabel = labels[index],
                journalCount = count,
                latestMood = latestMood,
                barFraction = fraction
            )
        }
    }
}
