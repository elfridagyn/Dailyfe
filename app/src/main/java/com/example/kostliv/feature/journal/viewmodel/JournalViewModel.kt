package com.example.kostliv.feature.journal.viewmodel

import androidx.lifecycle.ViewModel
import com.example.kostliv.feature.journal.model.JournalEntry
import com.example.kostliv.feature.journal.model.MoodType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar
import java.util.UUID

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
    val selectedGraphDay: DailyMoodSummary? = null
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

class JournalViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(JournalUiState())
    val uiState: StateFlow<JournalUiState> = _uiState.asStateFlow()

    init {
        val initialEntries = loadInitialDummyData()
        val initialWeeklySummary = calculateWeeklySummary(initialEntries)
        _uiState.value = JournalUiState(
            entries = initialEntries,
            weeklySummary = initialWeeklySummary
        )
    }

    // ------------------- CRUD OPERATIONS -------------------

    fun addJournal(entry: JournalEntry) {
        val uniqueEntry = if (_uiState.value.entries.any { it.id == entry.id }) {
            entry.copy(id = UUID.randomUUID().toString())
        } else {
            entry
        }

        val updatedList = listOf(uniqueEntry) + _uiState.value.entries
        val updatedWeekly = calculateWeeklySummary(updatedList)

        _uiState.update { state ->
            state.copy(
                entries = updatedList,
                selectedMoodFilter = null, // Reset filter mood setelah penambahan jurnal berhasil
                weeklySummary = updatedWeekly,
                selectedGraphDay = state.selectedGraphDay?.let { selected ->
                    updatedWeekly.find {
                        it.day == selected.day && it.month == selected.month && it.year == selected.year
                    }
                }
            )
        }
    }

    fun updateJournal(updatedEntry: JournalEntry) {
        val currentEntries = _uiState.value.entries
        val existing = currentEntries.find { it.id == updatedEntry.id } ?: return

        // createdAt jurnal lama harus dipertahankan ketika diedit
        val entryToSave = updatedEntry.copy(createdAt = existing.createdAt)

        val updatedList = currentEntries.map { entry ->
            if (entry.id == updatedEntry.id) entryToSave else entry
        }
        val updatedWeekly = calculateWeeklySummary(updatedList)

        _uiState.update { state ->
            state.copy(
                entries = updatedList,
                weeklySummary = updatedWeekly,
                selectedGraphDay = state.selectedGraphDay?.let { selected ->
                    updatedWeekly.find {
                        it.day == selected.day && it.month == selected.month && it.year == selected.year
                    }
                }
            )
        }
    }

    fun deleteJournal(id: String) {
        val updatedList = _uiState.value.entries.filterNot { it.id == id }
        val updatedWeekly = calculateWeeklySummary(updatedList)

        _uiState.update { state ->
            state.copy(
                entries = updatedList,
                weeklySummary = updatedWeekly,
                selectedGraphDay = state.selectedGraphDay?.let { selected ->
                    updatedWeekly.find {
                        it.day == selected.day && it.month == selected.month && it.year == selected.year
                    }
                }
            )
        }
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

        // Hitung selisih hari menuju hari Senin pada minggu berjalan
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

        // Kelompokkan jurnal berdasarkan tanggal (day, month, year)
        val dailyMatches = daysInfo.map { (d, m, y) ->
            val dayEntries = entries.filter { it.day == d && it.month == m && it.year == y }
            val count = dayEntries.size
            // Mood terakhir ditentukan dari jurnal dengan createdAt terbesar pada hari tersebut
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

    // ------------------- DUMMY DATA -------------------

    private fun loadInitialDummyData(): List<JournalEntry> {
        val now = Calendar.getInstance()
        val cal = (now.clone() as Calendar).apply {
            firstDayOfWeek = Calendar.MONDAY
        }
        val currentDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val daysFromMonday = if (currentDayOfWeek == Calendar.SUNDAY) {
            6
        } else {
            currentDayOfWeek - Calendar.MONDAY
        }

        fun makeEntryTime(dayOffset: Int, hour: Int, minute: Int): Pair<Triple<Int, Int, Int>, Long> {
            val c = (cal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, -daysFromMonday + dayOffset)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val dateTriple = Triple(
                c.get(Calendar.DAY_OF_MONTH),
                c.get(Calendar.MONTH) + 1,
                c.get(Calendar.YEAR)
            )
            return Pair(dateTriple, c.timeInMillis)
        }

        val todayOffset = daysFromMonday

        return when {
            // Jika hari ini Kamis atau setelahnya (Kamis, Jumat, Sabtu, Minggu)
            todayOffset >= 3 -> {
                val (monDate, monTime) = makeEntryTime(0, 21, 15)
                val (tueDate1, tueTime1) = makeEntryTime(1, 9, 30)
                val (tueDate2, tueTime2) = makeEntryTime(1, 20, 0)
                val (wedDate, wedTime) = makeEntryTime(2, 16, 45)
                val (thuDate, thuTime) = makeEntryTime(3, 11, 20)

                listOf(
                    JournalEntry(
                        id = "dummy_1",
                        title = "Mulai Kuliah Minggu Ini",
                        content = "Hari pertama minggu ini cukup padat. Ada tiga mata kuliah berturut-turut dari pagi sampai sore. Badan rasanya lelah banget, butuh istirahat lebih awal malam ini.",
                        mood = MoodType.TIRED,
                        day = monDate.first,
                        month = monDate.second,
                        year = monDate.third,
                        createdAt = monTime
                    ),
                    JournalEntry(
                        id = "dummy_2",
                        title = "Pagi yang Tenang",
                        content = "Suasana kosan pagi ini adem banget. Sarapan bubur ayam di depan gang sambil mengulang materi kuliah yang kemarin.",
                        mood = MoodType.NORMAL,
                        day = tueDate1.first,
                        month = tueDate1.second,
                        year = tueDate1.third,
                        createdAt = tueTime1
                    ),
                    JournalEntry(
                        id = "dummy_3",
                        title = "Makan Malam Bareng Teman Kos",
                        content = "Malam ini diajak makan bareng sama anak-anak kos di warung pecel lele langganan. Seru banget bisa ngobrol santai dan ketawa lepas setelah seharian pusing praktikum.",
                        mood = MoodType.HAPPY,
                        day = tueDate2.first,
                        month = tueDate2.second,
                        year = tueDate2.third,
                        createdAt = tueTime2
                    ),
                    JournalEntry(
                        id = "dummy_4",
                        title = "Tugas Praktikum Menumpuk",
                        content = "Banyak deadline laporan praktikum yang numpuk barengan di minggu depan. Sempat overthinking dan bingung mau mulai cicil dari yang mana dulu.",
                        mood = MoodType.STRESSED,
                        day = wedDate.first,
                        month = wedDate.second,
                        year = wedDate.third,
                        createdAt = wedTime
                    ),
                    JournalEntry(
                        id = "dummy_5",
                        title = "Belajar di Perpustakaan",
                        content = "Hari ini ke perpus kampus ngerjain tugas mandiri. Suasananya tenang dan progres tugas lumayan jalan lancar.",
                        mood = MoodType.NORMAL,
                        day = thuDate.first,
                        month = thuDate.second,
                        year = thuDate.third,
                        createdAt = thuTime
                    )
                )
            }

            // Jika hari ini Rabu
            todayOffset == 2 -> {
                val (monDate, monTime) = makeEntryTime(0, 21, 15)
                val (tueDate1, tueTime1) = makeEntryTime(1, 9, 30)
                val (tueDate2, tueTime2) = makeEntryTime(1, 20, 0)
                val (wedDate, wedTime) = makeEntryTime(2, 11, 20)

                listOf(
                    JournalEntry(
                        id = "dummy_1",
                        title = "Mulai Kuliah Minggu Ini",
                        content = "Hari pertama minggu ini cukup padat. Ada tiga mata kuliah berturut-turut dari pagi sampai sore. Badan rasanya lelah banget, butuh istirahat lebih awal malam ini.",
                        mood = MoodType.TIRED,
                        day = monDate.first,
                        month = monDate.second,
                        year = monDate.third,
                        createdAt = monTime
                    ),
                    JournalEntry(
                        id = "dummy_2",
                        title = "Pagi yang Tenang",
                        content = "Suasana kosan pagi ini adem banget. Sarapan bubur ayam di depan gang sambil mengulang materi kuliah yang kemarin.",
                        mood = MoodType.NORMAL,
                        day = tueDate1.first,
                        month = tueDate1.second,
                        year = tueDate1.third,
                        createdAt = tueTime1
                    ),
                    JournalEntry(
                        id = "dummy_3",
                        title = "Makan Malam Bareng Teman Kos",
                        content = "Malam ini diajak makan bareng sama anak-anak kos di warung pecel lele langganan. Seru banget bisa ngobrol santai dan ketawa lepas setelah seharian pusing praktikum.",
                        mood = MoodType.HAPPY,
                        day = tueDate2.first,
                        month = tueDate2.second,
                        year = tueDate2.third,
                        createdAt = tueTime2
                    ),
                    JournalEntry(
                        id = "dummy_4",
                        title = "Tugas Praktikum Menumpuk",
                        content = "Banyak deadline laporan praktikum yang numpuk barengan di minggu depan. Sempat overthinking dan bingung mau mulai cicil dari yang mana dulu.",
                        mood = MoodType.STRESSED,
                        day = wedDate.first,
                        month = wedDate.second,
                        year = wedDate.third,
                        createdAt = wedTime
                    )
                )
            }

            // Jika hari ini Selasa
            todayOffset == 1 -> {
                val (monDate, monTime) = makeEntryTime(0, 21, 15)
                val (tueDate1, tueTime1) = makeEntryTime(1, 8, 30)
                val (tueDate2, tueTime2) = makeEntryTime(1, 10, 45)
                val (tueDate3, tueTime3) = makeEntryTime(1, 12, 15)

                listOf(
                    JournalEntry(
                        id = "dummy_1",
                        title = "Mulai Kuliah Minggu Ini",
                        content = "Hari pertama minggu ini cukup padat. Ada tiga mata kuliah berturut-turut dari pagi sampai sore. Badan rasanya lelah banget.",
                        mood = MoodType.TIRED,
                        day = monDate.first,
                        month = monDate.second,
                        year = monDate.third,
                        createdAt = monTime
                    ),
                    JournalEntry(
                        id = "dummy_2",
                        title = "Pagi yang Tenang",
                        content = "Suasana kosan pagi ini adem banget. Sarapan bubur ayam di depan gang sambil mengulang materi kuliah yang kemarin.",
                        mood = MoodType.NORMAL,
                        day = tueDate1.first,
                        month = tueDate1.second,
                        year = tueDate1.third,
                        createdAt = tueTime1
                    ),
                    JournalEntry(
                        id = "dummy_3",
                        title = "Tugas Praktikum Mendadak",
                        content = "Dosen mengumumkan tugas praktikum tambahan sebelum tengah hari. Sempat pusing dan kewalahan mengatur waktu.",
                        mood = MoodType.STRESSED,
                        day = tueDate2.first,
                        month = tueDate2.second,
                        year = tueDate2.third,
                        createdAt = tueTime2
                    ),
                    JournalEntry(
                        id = "dummy_4",
                        title = "Makan Siang Bareng Teman",
                        content = "Makan siang bareng teman sekelas setelah kuliah. Obrolan santai bikin mood membaik lagi.",
                        mood = MoodType.HAPPY,
                        day = tueDate3.first,
                        month = tueDate3.second,
                        year = tueDate3.third,
                        createdAt = tueTime3
                    )
                )
            }

            // Jika hari ini Senin
            else -> {
                val (monDate1, monTime1) = makeEntryTime(0, 8, 0)
                val (monDate2, monTime2) = makeEntryTime(0, 9, 30)
                val (monDate3, monTime3) = makeEntryTime(0, 11, 0)
                val (monDate4, monTime4) = makeEntryTime(0, 12, 30)

                listOf(
                    JournalEntry(
                        id = "dummy_1",
                        title = "Bangun Pagi di Hari Senin",
                        content = "Bangun pagi rasanya masih mengantuk dan lelah setelah aktivitas akhir pekan.",
                        mood = MoodType.TIRED,
                        day = monDate1.first,
                        month = monDate1.second,
                        year = monDate1.third,
                        createdAt = monTime1
                    ),
                    JournalEntry(
                        id = "dummy_2",
                        title = "Kuliah Teori Pagi",
                        content = "Mengikuti materi kuliah pertama di minggu ini dengan fokus.",
                        mood = MoodType.NORMAL,
                        day = monDate2.first,
                        month = monDate2.second,
                        year = monDate2.third,
                        createdAt = monTime2
                    ),
                    JournalEntry(
                        id = "dummy_3",
                        title = "Kuis Mendadak",
                        content = "Ada kuis dadakan di akhir sesi kuliah. Lumayan bikin panik dan tegang.",
                        mood = MoodType.STRESSED,
                        day = monDate3.first,
                        month = monDate3.second,
                        year = monDate3.third,
                        createdAt = monTime3
                    ),
                    JournalEntry(
                        id = "dummy_4",
                        title = "Makan Siang Enak",
                        content = "Makan siang favorit setelah kuis. Rasa leganya bikin suasana hati jadi senang.",
                        mood = MoodType.HAPPY,
                        day = monDate4.first,
                        month = monDate4.second,
                        year = monDate4.third,
                        createdAt = monTime4
                    )
                )
            }
        }
    }
}
