package com.example.kostliv.feature.journal.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.feature.journal.components.JournalFilterChipsRow
import com.example.kostliv.feature.journal.components.JournalGridCard
import com.example.kostliv.feature.journal.components.JournalOverviewHeader
import com.example.kostliv.feature.journal.model.JournalEntry
import com.example.kostliv.feature.journal.model.MoodType
import com.example.kostliv.feature.journal.theme.JournalColors
import com.example.kostliv.feature.journal.viewmodel.DailyMoodSummary
import com.example.kostliv.feature.journal.viewmodel.JournalUiState
import com.example.kostliv.navigation.BottomAction
import com.example.kostliv.navigation.DynamicBottomBar

/**
 * Layar utama Journal Overview.
 * Menampilkan header gradasi dengan grafik mood mingguan, baris filter chip,
 * dan kisi 2 kolom kartu jurnal.
 *
 * Catatan Arsitektur: DynamicBottomBar tidak disematkan di dalam Composable produksi ini
 * agar tidak duplikat dengan navbar AppNavigation.
 */
@Composable
fun JournalScreen(
    uiState: JournalUiState,
    onCardClick: (String) -> Unit,
    onMoodFilterSelected: (MoodType?) -> Unit,
    onDayChartClick: (DailyMoodSummary) -> Unit,
    onAddNewJournal: () -> Unit,
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val displayEntries = uiState.filteredEntries

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(JournalColors.OverviewBackground)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                bottom = 96.dp // Ruang ekstra agar kartu terbawah tidak tertutup DynamicBottomBar
            )
        ) {
            // Header Gradasi & Grafik Mingguan (Rentang Penuh Layar - Menggunakan Seluruh Data Jurnal)
            item {
                JournalOverviewHeader(
                    weeklySummary = uiState.weeklySummary,
                    selectedDay = uiState.selectedGraphDay,
                    onDayClick = onDayChartClick,
                    onBackClick = onBackClick
                )
            }

            // Baris Filter Chip In-Place (Dengan Spacing Atas dan Bawah yang Bersih)
            item {
                Spacer(modifier = Modifier.height(16.dp))
                JournalFilterChipsRow(
                    selectedMoodFilter = uiState.selectedMoodFilter,
                    onMoodFilterSelected = onMoodFilterSelected
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Penanganan State Kosong: Belum Ada Jurnal vs Hasil Filter Kosong
            if (uiState.entries.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada catatan jurnal.\nTekan tombol + untuk mulai bercerita.",
                            color = JournalColors.TextMuted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp,
                            modifier = Modifier.clickable(onClick = onAddNewJournal)
                        )
                    }
                }
            } else if (displayEntries.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tidak ada catatan jurnal dengan mood ${uiState.selectedMoodFilter?.label ?: ""}.",
                            color = JournalColors.TextMuted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            } else {
                // Daftar Kartu Jurnal 2 Kolom (Menggunakan filteredEntries)
                items(
                    items = displayEntries.chunked(2),
                    key = { row -> row.first().id }
                ) { rowEntries ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowEntries.forEach { entry ->
                            JournalGridCard(
                                entry = entry,
                                onClick = { onCardClick(entry.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowEntries.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun JournalScreenPreview() {
    val sampleSummary = listOf(
        DailyMoodSummary(2, 11, 2026, "Sen", 1, MoodType.TIRED, 0.5f),
        DailyMoodSummary(3, 11, 2026, "Sel", 2, MoodType.HAPPY, 1.0f),
        DailyMoodSummary(4, 11, 2026, "Rab", 1, MoodType.STRESSED, 0.5f),
        DailyMoodSummary(5, 11, 2026, "Kam", 1, MoodType.NORMAL, 0.5f),
        DailyMoodSummary(6, 11, 2026, "Jum", 0, null, 0.0f),
        DailyMoodSummary(7, 11, 2026, "Sab", 0, null, 0.0f),
        DailyMoodSummary(8, 11, 2026, "Min", 0, null, 0.0f)
    )

    val sampleEntries = listOf(
        JournalEntry(
            id = "s1",
            title = "Masak sendiri",
            content = "Masak sendiri, akhirnya hemat.",
            mood = MoodType.HAPPY,
            day = 1,
            month = 11,
            year = 2026,
            photoUri = null
        ),
        JournalEntry(
            id = "s2",
            title = "Laporan praktikum",
            content = "Begadang ngerjain laporan, badan capek.",
            mood = MoodType.TIRED,
            day = 31,
            month = 10,
            year = 2026,
            photoUri = null
        ),
        JournalEntry(
            id = "s3",
            title = "Deadline",
            content = "Deadline numpuk, kangen rumah.",
            mood = MoodType.STRESSED,
            day = 30,
            month = 10,
            year = 2026,
            photoUri = null
        ),
        JournalEntry(
            id = "s4",
            title = "Kuliah pagi",
            content = "Kuliah pagi, lanjut kerja kelompok.",
            mood = MoodType.NORMAL,
            day = 29,
            month = 10,
            year = 2026,
            photoUri = null
        )
    )

    val dummyState = JournalUiState(
        entries = sampleEntries,
        weeklySummary = sampleSummary,
        selectedGraphDay = sampleSummary[1]
    )

    Box(modifier = Modifier.fillMaxSize()) {
        JournalScreen(
            uiState = dummyState,
            onCardClick = {},
            onMoodFilterSelected = {},
            onDayChartClick = {},
            onAddNewJournal = {}
        )

        // Verifikasi visual dengan DynamicBottomBar asli di bagian bawah
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            DynamicBottomBar(
                currentTab = "activity",
                centerAction = BottomAction(
                    icon = Icons.Outlined.Add,
                    label = "Tulis"
                ),
                onTabSelected = {},
                onCenterAction = {}
            )
        }
    }
}
