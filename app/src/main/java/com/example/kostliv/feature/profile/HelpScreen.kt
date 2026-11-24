package com.example.kostliv.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RosePink = Color(0xFFE98FA8)
private val Peach = Color(0xFFF4A58A)
private val DarkPlum = Color(0xFF493B45)
private val BackgroundPink = Color(0xFFFFF7F5)
private val MutedPink = Color(0xFFB99DA5)

@Composable
fun HelpScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedFaq by remember { mutableStateOf<Int?>(null) }

    val faqs = listOf(
        Pair(
            "1. Beranda (Home) & Navigasi",
            "Beranda menampilkan ringkasan aktivitas harian, status keuangan, uang tersisa, jatah harian (daily allowance), dan jalan pintas cepat ke berbagai fitur Dailyfe seperti DompetKu, Habit, Split Bill, dan Jurnal."
        ),
        Pair(
            "2. DompetKu (Keuangan)",
            "Tab DompetKu digunakan untuk mencatat pengeluaran dan pemasukan harian. Anda dapat mengatur anggaran bulanan, menetapkan batas anggaran per kategori, serta memantau sisa uang secara real-time."
        ),
        Pair(
            "3. Pelacak Kebiasaan (Habit Tracker)",
            "Menu Habit membantu Anda membangun konsistensi harian. Ketuk tanggal untuk menandai (checklist) kebiasaan yang sudah diselesaikan dan pantau persentase keberhasilan Anda."
        ),
        Pair(
            "4. Bagi Tagihan (Split Bill)",
            "Gunakan fitur Split Bill dengan memindai struk (Scan Receipt OCR) atau memasukkan nominal secara manual. Tetapkan peserta dan alokasikan item belanja untuk menghitung pembagian pembayaran secara adil."
        ),
        Pair(
            "5. Jurnal & Mood Harian",
            "Tuliskan catatan harian beserta suasana hati (mood) Anda. Jurnal menyediakan grafik suasana hati mingguan untuk membantu mengevaluasi kesejahteraan emosional Anda."
        ),
        Pair(
            "6. Jadwal & Todo (Aktivitas)",
            "Catat daftar tugas harian dan jadwal kegiatan Anda. Berikan tanda centang pada tugas yang telah diselesaikan untuk menjaga produktivitas tetap on-track."
        ),
        Pair(
            "7. Pengingat (Reminder)",
            "Fitur Pengingat memungkinkan Anda mengatur alarm dan notifikasi terjadwal untuk kegiatan penting maupun tenggat waktu tagihan agar tidak ada yang terlewat."
        ),
        Pair(
            "8. Profil & Pengaturan Keamanan",
            "Ubah informasi profil, atur kata sandi akun, aktifkan autentikasi biometrik (sidik jari), sembunyikan saldo dompet, serta sesuaikan tema, bahasa, dan mata uang aplikasi di menu Pengaturan."
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPink)
    ) {
        // Header Gradasi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(Brush.verticalGradient(listOf(RosePink, Peach)))
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(role = Role.Button, onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Kembali",
                        tint = RosePink,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = "Pusat Bantuan & Panduan Fitur",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Panduan & Cara Penggunaan Fitur",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    faqs.forEachIndexed { index, (question, answer) ->
                        val isExpanded = expandedFaq == index
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedFaq = if (isExpanded) null else index
                                }
                                .padding(vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = question,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkPlum,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Outlined.ChevronRight,
                                    contentDescription = null,
                                    tint = MutedPink,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (isExpanded) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = answer,
                                    fontSize = 12.sp,
                                    color = MutedPink
                                )
                            }
                        }
                        if (index < faqs.size - 1) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MutedPink.copy(alpha = 0.2f))
                        }
                    }
                }
            }
        }
    }
}
