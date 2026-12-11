package com.example.kostliv.feature.profile

import android.content.Context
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.data.ActionType
import com.example.kostliv.data.ActivityNotification
import com.example.kostliv.data.ActivityNotificationManager
import com.example.kostliv.data.NotificationCategory
import kotlinx.coroutines.delay

private val RosePink = Color(0xFFE98FA8)
private val Peach = Color(0xFFF4A58A)
private val DarkPlum = Color(0xFF493B45)
private val BackgroundPink = Color(0xFFFFF7F5)
private val MutedPink = Color(0xFFB99DA5)

// ==========================================
// 1. HALAMAN PEMBERITAHUAN AKTIVITAS (FITUR)
// ==========================================
@Composable
fun ActivityNotificationScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        ActivityNotificationManager.init(context)
        ActivityNotificationManager.markAllAsRead()
    }

    val notifications by ActivityNotificationManager.notifications.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPink)
    ) {
        // Header Gradasi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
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

                Column {
                    Text(
                        text = "Pemberitahuan Aktivitas",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${notifications.size} pemberitahuan",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Riwayat Aktivitas Fitur",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlum
                )

                if (notifications.isNotEmpty()) {
                    TextButton(
                        onClick = { ActivityNotificationManager.clearAll() }
                    ) {
                        Text(
                            text = "Hapus Semua",
                            fontSize = 12.sp,
                            color = RosePink,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (notifications.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = MutedPink,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Belum Ada Pemberitahuan",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlum
                        )
                        Text(
                            text = "Setiap kali kamu menambah, mengedit, atau menghapus fitur/data, pemberitahuan akan muncul di sini.",
                            fontSize = 12.sp,
                            color = MutedPink,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = notifications,
                        key = { it.id }
                    ) { notif ->
                        ActivityNotificationCard(
                            notification = notif,
                            onDelete = { ActivityNotificationManager.deleteNotification(notif.id) }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. HALAMAN PENGATURAN NOTIFIKASI (TOGGLES)
// ==========================================
@Composable
fun NotificationSettingsScreen(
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
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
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

// Fallback composable
@Composable
fun NotificationScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    NotificationSettingsScreen(onBack = onBack, modifier = modifier)
}

@Composable
private fun ActivityNotificationCard(
    notification: ActivityNotification,
    onDelete: () -> Unit
) {
    val (actionBg, actionText, actionLabel) = when (notification.actionType) {
        ActionType.ADD -> Triple(Color(0xFFE8F8F0), Color(0xFF2E7D32), "TAMBAH")
        ActionType.EDIT -> Triple(Color(0xFFFFF8E1), Color(0xFFB78103), "EDIT")
        ActionType.DELETE -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "HAPUS")
        ActionType.UPDATE -> Triple(Color(0xFFE8EAF6), Color(0xFF283593), "UPDATE")
    }

    val icon: ImageVector = when (notification.category) {
        NotificationCategory.FINANCE -> Icons.Outlined.AccountBalanceWallet
        NotificationCategory.HABIT -> Icons.Outlined.LocalFireDepartment
        NotificationCategory.TODO -> Icons.Outlined.Checklist
        NotificationCategory.SPLITBILL -> Icons.Outlined.ReceiptLong
        NotificationCategory.JOURNAL -> Icons.Outlined.MenuBook
        NotificationCategory.PROFILE -> Icons.Outlined.Notifications
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(actionBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = actionText,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = actionBg
                    ) {
                        Text(
                            text = actionLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = actionText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = notification.formattedTime,
                        fontSize = 11.sp,
                        color = MutedPink
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = notification.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlum
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = notification.message,
                    fontSize = 12.sp,
                    color = DarkPlum.copy(alpha = 0.8f)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Hapus",
                    tint = MutedPink,
                    modifier = Modifier.size(16.dp)
                )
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
