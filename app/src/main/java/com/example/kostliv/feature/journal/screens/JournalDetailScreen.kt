package com.example.kostliv.feature.journal.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kostliv.feature.journal.model.JournalEntry
import com.example.kostliv.feature.journal.model.MoodType
import com.example.kostliv.feature.journal.theme.JournalColors
import java.util.Calendar

/**
 * Layar Detail Jurnal.
 * Menampilkan rincian entri jurnal (tanggal, mood, judul di kartu jika ada, isi cerita, dan foto jika ada),
 * serta menyediakan aksi Edit dan Hapus (dengan dialog konfirmasi).
 */
@Composable
fun JournalDetailScreen(
    entry: JournalEntry?,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(JournalColors.OverviewBackground)
    ) {
        if (entry == null) {
            // STATE: JURNAL TIDAK DITEMUKAN
            JournalNotFoundView(onBack = onBack)
        } else {
            // STATE: JURNAL NORMAL DITEMUKAN
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. HEADER GRADASI (Desain Konsisten, Judul Header "Detail Jurnal")
                JournalDetailHeader(
                    entry = entry,
                    onBack = onBack
                )

                // 2. KONTEN DETAIL JOURNAL (SCROLLABLE)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // TAMPILAN FOTO (HANYA JIKA photoUri ADA & TIDAK KOSONG)
                    if (!entry.photoUri.isNullOrBlank()) {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AsyncImage(
                                model = entry.photoUri,
                                contentDescription = entry.displayTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clip(RoundedCornerShape(24.dp))
                            )
                        }
                    }

                    // KARTU ISI CERITA (Menampilkan judul di dalam kartu jika ada, & Full Text cerita)
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            // Tampilkan Judul di dalam Kartu Konten (Jika judul tidak kosong)
                            if (entry.title.isNotBlank()) {
                                Text(
                                    text = entry.title,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = JournalColors.DarkPlum
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            // Teks Cerita Utama
                            Text(
                                text = entry.content,
                                fontSize = 15.sp,
                                color = JournalColors.DarkPlum,
                                fontWeight = FontWeight.Normal,
                                lineHeight = 22.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                // 3. BARIS TOMBOL AKSI (EDIT & HAPUS FIX DI BAGIAN BAWAH)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(JournalColors.OverviewBackground)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Tombol Edit
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(JournalColors.ButtonGradient)
                            .clickable { onEdit(entry.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Edit",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Tombol Hapus (Soft Pink Background)
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = Color(0xFFFDECEF),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clickable { showDeleteDialog = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Hapus",
                                tint = JournalColors.RosePink,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Hapus",
                                color = JournalColors.RosePink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // DIALOG KONFIRMASI HAPUS
        if (showDeleteDialog && entry != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = {
                    Text(
                        text = "Hapus Jurnal?",
                        fontWeight = FontWeight.Bold,
                        color = JournalColors.DarkPlum,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Text(
                        text = "Apakah kamu yakin ingin menghapus catatan jurnal ini? Tindakan ini tidak dapat dibatalkan.",
                        color = JournalColors.TextMuted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            onDelete(entry.id)
                        }
                    ) {
                        Text(
                            text = "Hapus",
                            color = Color.Red,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDeleteDialog = false }
                    ) {
                        Text(
                            text = "Batal",
                            color = JournalColors.DarkPlum,
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}

/**
 * Header gradasi khusus untuk Detail Journal.
 * Judul header diset konsisten "Detail Jurnal", menampilkan tombol kembali, badge mood, dan tanggal format lengkap.
 */
@Composable
private fun JournalDetailHeader(
    entry: JournalEntry,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    bottomStart = 32.dp,
                    bottomEnd = 32.dp
                )
            )
            .background(JournalColors.HeaderGradient)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tombol Kembali High-Contrast
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clickable(onClick = onBack),
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.35f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Judul Header Konsisten: "Detail Jurnal"
            Text(
                text = "Detail Jurnal",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Badge Mood (Pill)
        Surface(
            shape = RoundedCornerShape(percent = 50),
            color = Color.White,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${entry.mood.emoji}  ${entry.mood.label}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = entry.mood.accentColor
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tanggal Format Lengkap (misal: "Minggu, 1 November 2026")
        val dayName = getDayOfWeekIndo(entry.day, entry.month, entry.year)
        Text(
            text = "$dayName, ${entry.formattedDate}",
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Tampilan fallback jika ID jurnal tidak ditemukan (entry == null).
 */
@Composable
private fun JournalNotFoundView(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header Sederhana
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(JournalColors.HeaderGradient)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable(onClick = onBack),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.35f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Detail Jurnal",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Pesan Tidak Ditemukan
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Jurnal tidak ditemukan.",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = JournalColors.DarkPlum,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Catatan ini mungkin sudah dihapus atau tidak tersedia.",
                    fontSize = 13.sp,
                    color = JournalColors.TextMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = JournalColors.RosePink,
                    modifier = Modifier.clickable(onClick = onBack)
                ) {
                    Text(
                        text = "Kembali ke Jurnal",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

/**
 * Helper untuk mendapatkan nama hari dalam Bahasa Indonesia.
 */
private fun getDayOfWeekIndo(day: Int, month: Int, year: Int): String {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
        set(Calendar.DAY_OF_MONTH, day)
    }
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SUNDAY -> "Minggu"
        Calendar.MONDAY -> "Senin"
        Calendar.TUESDAY -> "Selasa"
        Calendar.WEDNESDAY -> "Rabu"
        Calendar.THURSDAY -> "Kamis"
        Calendar.FRIDAY -> "Jumat"
        Calendar.SATURDAY -> "Sabtu"
        else -> "Minggu"
    }
}

// ------------------- PREVIEWS -------------------

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun JournalDetailScreenNormalPreview() {
    val sampleEntry = JournalEntry(
        id = "sample_1",
        title = "Masak Sendiri",
        content = "Masak nasi goreng sendiri, akhirnya hemat.\nTernyata lebih enak dari warteg dan cuma habis Rp8.000 untuk dua porsi. Besok coba lagi dengan telur dadar.\n\nHal kecil yang bikin hari ini terasa hangat.",
        mood = MoodType.HAPPY,
        day = 1,
        month = 11,
        year = 2026,
        photoUri = null
    )

    JournalDetailScreen(
        entry = sampleEntry,
        onBack = {},
        onEdit = {},
        onDelete = {}
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun JournalDetailScreenNoTitlePreview() {
    val sampleEntry = JournalEntry(
        id = "sample_2",
        title = "",
        content = "Begadang ngerjain laporan praktikum, badan berasa capek banget tetapi akhirnya selesai juga sebelum deadline jam 12 malam.",
        mood = MoodType.TIRED,
        day = 31,
        month = 10,
        year = 2026,
        photoUri = null
    )

    JournalDetailScreen(
        entry = sampleEntry,
        onBack = {},
        onEdit = {},
        onDelete = {}
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun JournalDetailScreenWithPhotoPreview() {
    val sampleEntry = JournalEntry(
        id = "sample_3",
        title = "Foto Masakan Hari Ini",
        content = "Mencoba resep baru hari ini dan hasilnya lumayan memuaskan!",
        mood = MoodType.HAPPY,
        day = 2,
        month = 11,
        year = 2026,
        photoUri = "content://media/external/images/media/101"
    )

    JournalDetailScreen(
        entry = sampleEntry,
        onBack = {},
        onEdit = {},
        onDelete = {}
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun JournalDetailScreenNotFoundPreview() {
    JournalDetailScreen(
        entry = null,
        onBack = {},
        onEdit = {},
        onDelete = {}
    )
}
