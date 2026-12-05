package com.example.kostliv.feature.reminder

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.ui.platform.LocalContext
private fun formatRupiahDetail(amount: Long): String =
    "Rp" + NumberFormat.getInstance(Locale("id", "ID")).format(amount)

@Composable
fun ReminderDetailScreen(
    reminderId: String,
    onBack: () -> Unit = {},
    onEdit: (String) -> Unit = {},
    onDeleted: () -> Unit = {},
    viewModel: ReminderViewModel = viewModel()
) {
    val context = LocalContext.current
    val allReminders by viewModel.reminders.collectAsState()
    val reminder = allReminders.find { it.id == reminderId }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Data sudah dihapus / tidak ditemukan
    if (reminder == null) return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReminderColors.Background)
    ) {
        DetailHeader(reminder = reminder, onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            // Kartu informasi
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(28.dp), clip = false)
                    .background(Color.White, RoundedCornerShape(28.dp))
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                val rows = buildList {
                    if (reminder.type == ReminderType.TAGIHAN && reminder.amount != null) {
                        add("Nominal" to formatRupiahDetail(reminder.amount))
                    }
                    add("Jadwal" to scheduleText(reminder))
                    add("Pengulangan" to repeatText(reminder.repeat))
                    add("Berikutnya" to reminder.date)
                }
                rows.forEachIndexed { index, (label, value) ->
                    DetailRow(label, value)
                    if (index != rows.lastIndex) {
                        HorizontalDivider(color = Color(0xFFF0E4E8))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Kartu notifikasi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(24.dp), clip = false)
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Notifikasi",
                    modifier = Modifier.weight(1f),
                    fontSize = 16.sp,
                    color = ReminderColors.MutedPink
                )
                Switch(
                    checked = reminder.isActive,
                    onCheckedChange = {
                        viewModel.toggleActive(reminder.id, context)
                    },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = ReminderColors.DeepRose,
                        checkedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFEBDDE2),
                        uncheckedThumbColor = Color.White,
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        }

        // Tombol Edit & Hapus
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .background(
                        Brush.horizontalGradient(listOf(ReminderColors.RosePink, ReminderColors.Peach)),
                        RoundedCornerShape(28.dp)
                    )
                    .clickable { onEdit(reminder.id) },
                contentAlignment = Alignment.Center
            ) {
                Text("Edit", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .background(Color(0xFFF9E3EA), RoundedCornerShape(28.dp))
                    .clickable { showDeleteDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Text("Hapus", color = Color(0xFF9C3B5E), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus pengingat?") },
            text = { Text("\"${reminder.title}\" akan dihapus dan tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteReminder(reminder.id, context) {
                        onDeleted()
                    }
                }) { Text("Hapus", color = Color(0xFFD32F2F)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal", color = ReminderColors.DarkPlum)
                }
            }
        )
    }
}

private fun scheduleText(r: Reminder): String = when (r.repeat) {
    ReminderRepeat.BULANAN -> "Tanggal ${r.date.substringBefore(" ")} • ${r.time}"
    ReminderRepeat.MINGGUAN -> "Setiap minggu • ${r.time}"
    ReminderRepeat.SEKALI -> "${r.date} • ${r.time}"
}

private fun repeatText(repeat: ReminderRepeat): String = when (repeat) {
    ReminderRepeat.BULANAN -> "Setiap bulan"
    ReminderRepeat.MINGGUAN -> "Setiap minggu"
    ReminderRepeat.SEKALI -> "Sekali"
}

@Composable
private fun DetailHeader(reminder: Reminder, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(ReminderColors.RosePink, ReminderColors.Peach)),
                RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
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
                    tint = ReminderColors.RosePink,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Text("Detail Pengingat", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(24.dp))
        Text(reminder.title, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(16.dp))
        Text(
            if (reminder.type == ReminderType.TAGIHAN) "Tagihan" else "Kegiatan",
            color = ReminderColors.DeepRose,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier
                .background(Color.White, RoundedCornerShape(50))
                .padding(horizontal = 20.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(0.4f), fontSize = 15.sp, color = ReminderColors.MutedPink)
        Text(
            value,
            modifier = Modifier.weight(0.6f),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = ReminderColors.DarkPlum
        )
    }
}

@Preview(showBackground = true, name = "Detail tagihan")
@Composable
private fun ReminderDetailPreview() {
    ReminderDetailScreen(reminderId = "preview-1")
}

@Preview(showBackground = true, name = "Detail kegiatan")
@Composable
private fun ReminderDetailKegiatanPreview() {
    ReminderDetailScreen(reminderId = "preview-4")
}