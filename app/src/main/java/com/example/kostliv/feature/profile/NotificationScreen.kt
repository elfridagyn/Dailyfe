package com.example.kostliv.feature.profile

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val RosePink = Color(0xFFE98FA8)
private val Peach = Color(0xFFF4A58A)
private val DarkPlum = Color(0xFF493B45)
private val BackgroundPink = Color(0xFFFFF7F5)
private val MutedPink = Color(0xFFB99DA5)

@Composable
fun NotificationScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("dailyfe_notifications", Context.MODE_PRIVATE) }

    var pushEnabled by remember { mutableStateOf(prefs.getBoolean("push_enabled", true)) }
    var habitReminder by remember { mutableStateOf(prefs.getBoolean("habit_reminder", true)) }
    var financeReminder by remember { mutableStateOf(prefs.getBoolean("finance_reminder", true)) }
    var taskReminder by remember { mutableStateOf(prefs.getBoolean("task_reminder", true)) }
    var soundEnabled by remember { mutableStateOf(prefs.getBoolean("sound_enabled", true)) }
    var showSnackbar by remember { mutableStateOf(false) }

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
                    text = "Pengaturan Notifikasi",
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
                        text = "Preferensi Pemberitahuan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    NotificationToggleItem(
                        title = "Notifikasi Push",
                        subtitle = "Terima pemberitahuan penting dari Dailyfe",
                        checked = pushEnabled,
                        onCheckedChange = {
                            pushEnabled = it
                            prefs.edit().putBoolean("push_enabled", it).apply()
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MutedPink.copy(alpha = 0.2f))

                    NotificationToggleItem(
                        title = "Pengingat Habit Harian",
                        subtitle = "Ingatkan untuk mencatat habit setiap jam 20.00",
                        checked = habitReminder,
                        onCheckedChange = {
                            habitReminder = it
                            prefs.edit().putBoolean("habit_reminder", it).apply()
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MutedPink.copy(alpha = 0.2f))

                    NotificationToggleItem(
                        title = "Pengingat Keuangan (DompetKu)",
                        subtitle = "Peringatan anggaran harian & pencatatan",
                        checked = financeReminder,
                        onCheckedChange = {
                            financeReminder = it
                            prefs.edit().putBoolean("finance_reminder", it).apply()
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MutedPink.copy(alpha = 0.2f))

                    NotificationToggleItem(
                        title = "Pengingat Tugas & Agenda",
                        subtitle = "Notifikasi tenggat waktu tugas & jadwal",
                        checked = taskReminder,
                        onCheckedChange = {
                            taskReminder = it
                            prefs.edit().putBoolean("task_reminder", it).apply()
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MutedPink.copy(alpha = 0.2f))

                    NotificationToggleItem(
                        title = "Suara & Getar",
                        subtitle = "Putar suara dan getar saat notifikasi masuk",
                        checked = soundEnabled,
                        onCheckedChange = {
                            soundEnabled = it
                            prefs.edit().putBoolean("sound_enabled", it).apply()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    showSnackbar = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RosePink)
            ) {
                Text(
                    text = "Simpan Pengaturan Notifikasi",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            if (showSnackbar) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F8F0)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pengaturan notifikasi berhasil disimpan & diterapkan!",
                            color = Color(0xFF2E7D32),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                LaunchedEffect(Unit) {
                    delay(2000)
                    showSnackbar = false
                }
            }
        }
    }
}

@Composable
private fun NotificationToggleItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPlum
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MutedPink
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = RosePink,
                uncheckedThumbColor = MutedPink,
                uncheckedTrackColor = Color(0xFFF0E4E7)
            )
        )
    }
}
