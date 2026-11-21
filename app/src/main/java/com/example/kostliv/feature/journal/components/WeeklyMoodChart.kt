package com.example.kostliv.feature.journal.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.feature.journal.model.MoodType
import com.example.kostliv.feature.journal.theme.JournalColors
import com.example.kostliv.feature.journal.viewmodel.DailyMoodSummary

/**
 * Komponen grafik mood mingguan untuk header Journal Overview.
 * Menampilkan batang 7 hari (Senin–Minggu) dengan tinggi proporsional dan warna sesuai mood terakhir.
 */
@Composable
fun WeeklyMoodChart(
    weeklySummary: List<DailyMoodSummary>,
    selectedDay: DailyMoodSummary?,
    onDayClick: (DailyMoodSummary) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Baris Header: Judul dan Info Hari Terpilih
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mood minggu ini",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            AnimatedVisibility(
                visible = selectedDay != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                if (selectedDay != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.95f),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if ((selectedDay.journalCount > 0) && (selectedDay.latestMood != null)) {
                                Text(
                                    text = "${selectedDay.latestMood.emoji} ${selectedDay.dayLabel}: ${selectedDay.journalCount} jurnal (${selectedDay.latestMood.label})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = JournalColors.DarkPlum
                                )
                            } else {
                                Text(
                                    text = "${selectedDay.dayLabel}: Belum ada jurnal",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = JournalColors.TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grafik 7 Batang (Senin - Minggu)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            weeklySummary.forEach { daySummary ->
                val isSelected = selectedDay?.day == daySummary.day &&
                        selectedDay.month == daySummary.month &&
                        selectedDay.year == daySummary.year

                MoodBarColumn(
                    daySummary = daySummary,
                    isSelected = isSelected,
                    onClick = { onDayClick(daySummary) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MoodBarColumn(
    daySummary: DailyMoodSummary,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasJournals = (daySummary.journalCount > 0) && (daySummary.latestMood != null)
    val barColor = if (hasJournals && daySummary.latestMood != null) {
        daySummary.latestMood.accentColor
    } else {
        Color.White.copy(alpha = 0.35f)
    }

    val maxBarHeight = 100.dp
    val minBarHeight = 36.dp
    val emptyBarHeight = 12.dp

    val calculatedHeight = if (hasJournals) {
        minBarHeight + (maxBarHeight - minBarHeight) * daySummary.barFraction.coerceIn(0f, 1f)
    } else {
        emptyBarHeight
    }

    val description = if (hasJournals && daySummary.latestMood != null) {
        "${daySummary.dayLabel}, ${daySummary.journalCount} jurnal, mood terakhir ${daySummary.latestMood.label}"
    } else {
        "${daySummary.dayLabel}, belum ada jurnal"
    }

    Column(
        modifier = modifier
            .semantics { contentDescription = description }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        // Kontainer penahan tinggi agar seluruh batang rata di bagian bawah
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(maxBarHeight),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(calculatedHeight)
                    .shadow(
                        elevation = if (isSelected) 6.dp else if (hasJournals) 2.dp else 0.dp,
                        shape = RoundedCornerShape(percent = 50)
                    )
                    .background(
                        color = barColor,
                        shape = RoundedCornerShape(percent = 50)
                    )
                    .border(
                        width = if (isSelected) 2.5.dp else if (hasJournals) 1.5.dp else 1.dp,
                        color = if (isSelected) Color.White else if (hasJournals) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(percent = 50)
                    )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Label Nama Hari
        Text(
            text = daySummary.dayLabel,
            fontSize = 12.sp,
            color = Color.White,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun WeeklyMoodChartPreview() {
    val sampleSummary = listOf(
        DailyMoodSummary(2, 11, 2026, "Sen", 1, MoodType.TIRED, 0.5f),
        DailyMoodSummary(3, 11, 2026, "Sel", 2, MoodType.HAPPY, 1.0f),
        DailyMoodSummary(4, 11, 2026, "Rab", 1, MoodType.STRESSED, 0.5f),
        DailyMoodSummary(5, 11, 2026, "Kam", 1, MoodType.NORMAL, 0.5f),
        DailyMoodSummary(6, 11, 2026, "Jum", 0, null, 0.0f),
        DailyMoodSummary(7, 11, 2026, "Sab", 0, null, 0.0f),
        DailyMoodSummary(8, 11, 2026, "Min", 0, null, 0.0f)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(JournalColors.HeaderGradient)
            .padding(16.dp)
    ) {
        WeeklyMoodChart(
            weeklySummary = sampleSummary,
            selectedDay = sampleSummary[1], // Selasa terpilih
            onDayClick = {}
        )
    }
}
