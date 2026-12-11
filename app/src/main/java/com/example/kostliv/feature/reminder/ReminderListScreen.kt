package com.example.kostliv.feature.reminder

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.ui.platform.LocalContext

object ReminderColors {
    val RosePink = Color(0xFFE98FA8)
    val DeepRose = Color(0xFFCB6A8B)
    val Peach = Color(0xFFF4A58A)
    val SoftPink = Color(0xFFF5B6C5)
    val LightPeach = Color(0xFFFCE0D5)
    val Background = Color(0xFFFFF7F5)
    val DarkPlum = Color(0xFF493B45)
    val MutedPink = Color(0xFFB99DA5)
}

private fun formatRupiah(amount: Long): String =
    "Rp" + NumberFormat.getInstance(Locale("id", "ID")).format(amount)

@Composable
fun ReminderListScreen(
    onAddClick: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    viewModel: ReminderViewModel = viewModel()
) {
    val context = LocalContext.current

    val reminders by viewModel.filteredReminders.collectAsState()
    val allReminders by viewModel.reminders.collectAsState()
    val filter by viewModel.filter.collectAsState()
    val activeCount = allReminders.count { it.isActive }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReminderColors.Background)
    ) {
        ReminderHeader(activeCount = activeCount, onBackClick = onBackClick)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterTab("Semua", filter == null, Modifier.weight(1f)) { viewModel.setFilter(null) }
            FilterTab("Kegiatan", filter == ReminderType.KEGIATAN, Modifier.weight(1f)) {
                viewModel.setFilter(ReminderType.KEGIATAN)
            }
            FilterTab("Tagihan", filter == ReminderType.TAGIHAN, Modifier.weight(1f)) {
                viewModel.setFilter(ReminderType.TAGIHAN)
            }
        }



        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(reminders, key = { it.id }) { reminder ->
                ReminderCard(
                    reminder = reminder,
                    onClick = { onItemClick(reminder.id) },
                    onToggle = {
                        viewModel.toggleActive(reminder.id, context)
                    }
                )
            }
        }
    }
}

@Composable
private fun ReminderHeader(activeCount: Int, onBackClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(ReminderColors.RosePink, ReminderColors.Peach)),
                RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)
            )
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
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
                    .clickable(role = Role.Button, onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Kembali",
                    tint = ReminderColors.RosePink,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text("Pengingat", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text("$activeCount pengingat aktif minggu ini", color = Color.White, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun FilterTab(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(44.dp)
            .background(
                if (selected) ReminderColors.DeepRose else Color.White,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) Color.White else ReminderColors.MutedPink,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun ReminderCard(reminder: Reminder, onClick: () -> Unit, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(24.dp), clip = false)
            .background(Color.White, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(reminder.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ReminderColors.DarkPlum)
            Spacer(Modifier.height(4.dp))
            Text("${reminder.schedule} • ${reminder.time}", fontSize = 13.sp, color = ReminderColors.MutedPink)
            reminder.amount?.let {
                Spacer(Modifier.height(4.dp))
                Text(formatRupiah(it), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ReminderColors.DarkPlum)
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            val badgeText = when {
                !reminder.isActive -> "Dijeda"
                reminder.type == ReminderType.TAGIHAN -> "Tagihan"
                else -> "Kegiatan"
            }
            Text(
                badgeText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = ReminderColors.DeepRose,
                modifier = Modifier
                    .background(ReminderColors.LightPeach, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
            Spacer(Modifier.height(8.dp))
            Switch(
                checked = reminder.isActive,
                onCheckedChange = { onToggle() },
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
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun ReminderListScreenPreview() {
    ReminderListScreen()
}
