package com.example.kostliv.feature.journal.screens

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kostliv.feature.journal.model.JournalEntry
import com.example.kostliv.feature.journal.model.MoodType
import com.example.kostliv.feature.journal.model.monthNameIndo
import com.example.kostliv.feature.journal.theme.JournalColors

/**
 * Layar Edit Jurnal ("Edit cerita").
 * Mengisi formulir dengan data entri jurnal lama dan memungkinkan perubahan
 * (tanggal, mood, judul, cerita, dan foto) sambil mempertahankan ID dan createdAt asli.
 */
@Composable
fun EditJournalScreen(
    entry: JournalEntry?,
    onBack: () -> Unit,
    onSave: (JournalEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(JournalColors.OverviewBackground)
    ) {
        if (entry == null) {
            // STATE: JURNAL TIDAK DITEMUKAN
            EditJournalNotFoundView(onBack = onBack)
        } else {
            // STATE: JURNAL NORMAL TERSEDIA
            EditJournalFormView(
                entry = entry,
                onBack = onBack,
                onSave = onSave
            )
        }
    }
}

@Composable
private fun EditJournalFormView(
    entry: JournalEntry,
    onBack: () -> Unit,
    onSave: (JournalEntry) -> Unit
) {
    val context = LocalContext.current

    // State Lokal Form Terikat pada entry.id agar tidak tercampur saat ID berubah
    var selectedYear by rememberSaveable(entry.id) { mutableIntStateOf(entry.year) }
    var selectedMonth by rememberSaveable(entry.id) { mutableIntStateOf(entry.month) } // 1..12
    var selectedDay by rememberSaveable(entry.id) { mutableIntStateOf(entry.day) }

    var selectedMood by rememberSaveable(entry.id) { mutableStateOf(entry.mood) }
    var titleText by rememberSaveable(entry.id) { mutableStateOf(entry.title) }
    var contentText by rememberSaveable(entry.id) { mutableStateOf(entry.content) }
    var selectedPhotoUri by rememberSaveable(entry.id) { mutableStateOf(entry.photoUri) }
    var showValidationError by rememberSaveable(entry.id) { mutableStateOf(false) }

    // Photo Picker Launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(it, flag)
            } catch (_: Exception) {
                // Abaikan jika URI tidak mendukung persistable permission
            }
            selectedPhotoUri = it.toString()
        }
    }

    // DatePicker Dialog
    val datePickerDialog = remember(context, selectedYear, selectedMonth, selectedDay) {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                selectedYear = year
                selectedMonth = month + 1 // 0-indexed ke 1-indexed (1..12)
                selectedDay = dayOfMonth
            },
            selectedYear,
            selectedMonth - 1,
            selectedDay
        ).apply {
            datePicker.maxDate = System.currentTimeMillis() // Tidak mengizinkan tanggal masa depan
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. HEADER GRADASI (Edit cerita)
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
                            contentDescription = "Batal",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "Edit Jurnal",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 2. KONTEN FORMULIR DENGAN SCROLL
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            // KARTU FORMULIR UTAMA
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 1. TANGGAL
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Tanggal",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = JournalColors.DarkPlum
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, JournalColors.BorderLight),
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { datePickerDialog.show() }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$selectedDay ${monthNameIndo(selectedMonth)} $selectedYear",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = JournalColors.DarkPlum
                                )
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = "Pilih Tanggal",
                                    tint = JournalColors.TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // 2. BAGAIAN PERASAANMU (MOOD SELECTOR)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Bagaimana perasaanmu?",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = JournalColors.DarkPlum
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MoodType.entries.forEach { mood ->
                                val isSelected = selectedMood == mood
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (isSelected) mood.pastelBgColor else Color.Transparent
                                        )
                                        .clickable { selectedMood = mood }
                                        .padding(vertical = 12.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = mood.emoji,
                                        fontSize = 28.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = mood.label,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) JournalColors.DarkPlum else JournalColors.TextMuted
                                    )
                                }
                            }
                        }
                    }

                    // 3. JUDUL (OPSIONAL)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Judul (opsional)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = JournalColors.DarkPlum
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = titleText,
                            onValueChange = { titleText = it },
                            placeholder = {
                                Text(
                                    text = "Beri judul ceritamu",
                                    color = JournalColors.TextMuted,
                                    fontSize = 14.sp
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = JournalColors.RosePink,
                                unfocusedBorderColor = JournalColors.BorderLight,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedTextColor = JournalColors.DarkPlum,
                                unfocusedTextColor = JournalColors.DarkPlum
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // 4. CERITAMU (WAJIB)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Ceritamu",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = JournalColors.DarkPlum
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = contentText,
                            onValueChange = {
                                contentText = it
                                if (it.isNotBlank()) showValidationError = false
                            },
                            placeholder = {
                                Text(
                                    text = "Tidak perlu sempurna. Tulis saja apa yang kamu rasakan hari ini...",
                                    color = JournalColors.TextMuted,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            },
                            minLines = 4,
                            maxLines = 8,
                            shape = RoundedCornerShape(14.dp),
                            isError = showValidationError,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = JournalColors.RosePink,
                                unfocusedBorderColor = JournalColors.BorderLight,
                                errorBorderColor = Color.Red,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedTextColor = JournalColors.DarkPlum,
                                unfocusedTextColor = JournalColors.DarkPlum
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        AnimatedVisibility(
                            visible = showValidationError,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Text(
                                text = "Isi cerita wajib diisi.",
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                            )
                        }
                    }

                    // 5. PENAMBAHAN / GANTI FOTO (OPSIONAL)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (selectedPhotoUri.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFF3EBF9), // Warna ungu muda pastel sesuai desain
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { photoPickerLauncher.launch("image/*") }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Image,
                                        contentDescription = "Tambah Foto",
                                        tint = JournalColors.RosePink,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Tambahkan foto (opsional)",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = JournalColors.DarkPlum
                                    )
                                }
                            }
                        } else {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFFF3EBF9),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { photoPickerLauncher.launch("image/*") }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Image,
                                                contentDescription = "Foto",
                                                tint = JournalColors.RosePink,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "Foto tersimpan • Ubah foto",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = JournalColors.RosePink
                                            )
                                        }

                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Hapus Foto",
                                            tint = JournalColors.DarkPlum,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clickable { selectedPhotoUri = null }
                                        )
                                    }
                                }

                                // Preview Foto Terpilih
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                ) {
                                    AsyncImage(
                                        model = selectedPhotoUri,
                                        contentDescription = "Foto Jurnal Terpilih",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // 3. TOMBOL SIMPAN JURNAL (FIXED DI BAGIAN BAWAH DENGAN IME & NAVIGATION BARS PADDING)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(JournalColors.OverviewBackground)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(JournalColors.ButtonGradient)
                    .clickable {
                        if (contentText.isBlank()) {
                            showValidationError = true
                        } else {
                            showValidationError = false

                            // Menggunakan copy() agar ID dan createdAt asli dipertahankan
                            val updatedEntry = entry.copy(
                                title = titleText.trim(),
                                content = contentText.trim(),
                                mood = selectedMood,
                                day = selectedDay,
                                month = selectedMonth,
                                year = selectedYear,
                                photoUri = selectedPhotoUri
                            )

                            onSave(updatedEntry)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Simpan Perubahan",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Tampilan fallback jika ID jurnal tidak ditemukan (entry == null).
 */
@Composable
private fun EditJournalNotFoundView(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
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
                    text = "Edit Jurnal",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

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

// ------------------- PREVIEWS -------------------

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun EditJournalScreenFullPreview() {
    val sampleEntry = JournalEntry(
        id = "sample_edit_1",
        title = "Hal kecil yang baik",
        content = "Hari ini presentasi kelompok berjalan lancar. Aku bersyukur sudah berani mencoba.",
        mood = MoodType.HAPPY,
        day = 1,
        month = 11,
        year = 2026,
        photoUri = "content://media/external/images/media/101"
    )

    EditJournalScreen(
        entry = sampleEntry,
        onBack = {},
        onSave = {}
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun EditJournalScreenSimplePreview() {
    val sampleEntry = JournalEntry(
        id = "sample_edit_2",
        title = "",
        content = "Begadang ngerjain laporan praktikum, badan berasa capek.",
        mood = MoodType.TIRED,
        day = 31,
        month = 10,
        year = 2026,
        photoUri = null
    )

    EditJournalScreen(
        entry = sampleEntry,
        onBack = {},
        onSave = {}
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun EditJournalScreenNotFoundPreview() {
    EditJournalScreen(
        entry = null,
        onBack = {},
        onSave = {}
    )
}
