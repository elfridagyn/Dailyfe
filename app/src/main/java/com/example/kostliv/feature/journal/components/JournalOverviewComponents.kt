package com.example.kostliv.feature.journal.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kostliv.feature.journal.model.JournalEntry
import com.example.kostliv.feature.journal.model.MoodType
import com.example.kostliv.feature.journal.model.monthNameShortIndo
import com.example.kostliv.feature.journal.theme.JournalColors
import com.example.kostliv.feature.journal.viewmodel.DailyMoodSummary

/**
 * Header gradasi Rose Pink–Peach untuk halaman Journal Overview.
 * Menampilkan avatar dengan ikon buku, judul "Jurnal", dan menyematkan WeeklyMoodChart.
 */
@Composable
fun JournalOverviewHeader(
    weeklySummary: List<DailyMoodSummary>,
    selectedDay: DailyMoodSummary?,
    onDayClick: (DailyMoodSummary) -> Unit,
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    bottomStart = 32.dp,
                    bottomEnd = 32.dp
                )
            )
            .background(JournalColors.HeaderGradient)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        // Baris Avatar dengan Ikon dan Judul
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(role = Role.Button, onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Kembali",
                    tint = JournalColors.RosePink,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = "Jurnal",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Grafik Mood Mingguan Asli
        WeeklyMoodChart(
            weeklySummary = weeklySummary,
            selectedDay = selectedDay,
            onDayClick = onDayClick
        )
    }
}

/**
 * Baris chip filter mood pada Journal Overview.
 * Menampilkan chip "Semua" dan chip per mood (Senang, Biasa, Lelah, Stres).
 * Didesain proporsional agar 5 chip tampil utuh pada layar 390dp.
 */
@Composable
fun JournalFilterChipsRow(
    selectedMoodFilter: MoodType?,
    onMoodFilterSelected: (MoodType?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
    ) {
        // Chip "Semua" (aktif jika selectedMoodFilter == null)
        item {
            val isSelected = selectedMoodFilter == null
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = if (isSelected) JournalColors.RosePink else Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.clickable {
                    onMoodFilterSelected(null)
                }
            ) {
                Text(
                    text = "Semua",
                    color = if (isSelected) Color.White else JournalColors.TextMuted,
                    fontSize = 12.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                )
            }
        }

        // Chip Mood Kategori (Senang, Biasa, Lelah, Stres)
        items(MoodType.entries.toTypedArray()) { mood ->
            val isSelected = selectedMoodFilter == mood
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = if (isSelected) mood.accentColor else Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.clickable {
                    onMoodFilterSelected(mood)
                }
            ) {
                Text(
                    text = mood.label,
                    color = if (isSelected) Color.White else JournalColors.TextMuted,
                    fontSize = 12.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                )
            }
        }
    }
}

/**
 * Kartu entri jurnal untuk kisi 2 kolom pada Journal Overview.
 * Shadow dilembutkan (elevation = 1.5.dp).
 */
@Composable
fun JournalGridCard(
    entry: JournalEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Tampilkan foto hanya jika photoUri tersedia, tidak kosong, dan bukan "null"
            if (!entry.photoUri.isNullOrBlank() && entry.photoUri != "null") {
                AsyncImage(
                    model = entry.photoUri,
                    contentDescription = entry.displayTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(105.dp)
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                )
            }

            // Konten teks kartu
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // Badge Mood
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = entry.mood.pastelBgColor
                ) {
                    Text(
                        text = entry.mood.label,
                        color = entry.mood.accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Tanggal Ringkas
                Text(
                    text = "${entry.day} ${monthNameShortIndo(entry.month)}",
                    fontSize = 11.sp,
                    color = JournalColors.TextMuted
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Teks Cerita
                Text(
                    text = entry.content,
                    fontSize = 13.sp,
                    color = JournalColors.DarkPlum,
                    fontWeight = FontWeight.Normal,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
