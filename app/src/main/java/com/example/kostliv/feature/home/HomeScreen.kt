package com.example.kostliv.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.kostliv.data.ActivityNotificationManager
import com.example.kostliv.feature.todo.model.TodoItem
import com.example.kostliv.feature.todo.model.ScheduleItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val RosePink = Color(0xFFE98FA8)
private val Peach = Color(0xFFF4A58A)
private val Background = Color(0xFFFFF7F5)
private val DarkPlum = Color(0xFF493B45)
private val MutedText = Color(0xFF927F88)

private data class FeatureItem(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val screen: String
)

@Composable
fun HomeScreen(
    profileName: String,
    remainingMoney: Long,
    dailyAllowance: Long,
    todoItems: List<TodoItem>,
    scheduleItems: List<ScheduleItem>,
    onFeatureClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    hasBudget: Boolean = true,
    onNotificationClick: () -> Unit = {}
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        ActivityNotificationManager.init(context)
    }
    val hasUnread by ActivityNotificationManager.hasUnread.collectAsState()

    val locale = Locale("id", "ID")

    val todayDay = SimpleDateFormat(
        "EEEE",
        locale
    ).format(Date()).lowercase(locale)

    val todaySchedules = scheduleItems
        .filter {
            it.day.lowercase(locale) == todayDay
        }
        .sortedBy {
            it.time
        }

    val todayTasks = todoItems.sortedBy {
        it.time
    }

    val features = listOf(
        FeatureItem(
            "DompetKu",
            Icons.Outlined.AccountBalanceWallet,
            Color(0xFFFFE5E9),
            "dompetku"
        ),
        FeatureItem(
            "Aktivitas",
            Icons.Outlined.Checklist,
            Color(0xFFE1F5EF),
            "todo"
        ),
        FeatureItem(
            "Habit Tracker",
            Icons.Outlined.LocalFireDepartment,
            Color(0xFFFFEBDD),
            "habit"
        ),
        FeatureItem(
            "Reminder",
            Icons.Outlined.Notifications,
            Color(0xFFFFE3EA),
            "reminder"
        ),
        FeatureItem(
            "Journal",
            Icons.Outlined.MenuBook,
            Color(0xFFF0E5FF),
            "journal"
        ),
        FeatureItem(
            "Split Bill",
            Icons.Outlined.ReceiptLong,
            Color(0xFFFFF0D5),
            "splitbill"
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
    ) {

        // HEADER DAN FITUR
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // HEADER GRADASI
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(
                            RoundedCornerShape(
                                bottomStart = 36.dp,
                                bottomEnd = 36.dp
                            )
                        )
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    RosePink,
                                    Peach
                                )
                            )
                        )
                        .statusBarsPadding()
                        .padding(
                            start = 20.dp,
                            end = 20.dp,
                            top = 16.dp,
                            bottom = 44.dp
                        )
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    Color.White.copy(alpha = 0.25f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profileName
                                    .firstOrNull()
                                    ?.uppercase() ?: "S",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Halo, $profileName",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            Text(
                                text = SimpleDateFormat(
                                    "EEEE, dd MMMM yyyy",
                                    locale
                                ).format(Date()),
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = onNotificationClick),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.25f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifikasi Aktivitas",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )

                                if (hasUnread) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .align(Alignment.TopEnd)
                                            .padding(top = 4.dp, end = 4.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF2196F3))
                                            .border(2.dp, Color.White, CircleShape)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (hasBudget) "Sisa anggaran bulan ini" else "Sisa saldo bulan ini",
                        color = Color.White,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = formatRupiah(remainingMoney),
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (hasBudget) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "Jatah hari ini ${formatRupiah(dailyAllowance)}",
                                color = Color.White,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 5.dp
                                )
                            )
                        }
                    } else {
                        Surface(
                            onClick = { onFeatureClick("dompetku") },
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.26f)
                        ) {
                            Text(
                                text = "Atur anggaran >",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 5.dp
                                )
                            )
                        }
                    }
                }

                // KARTU FITUR
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .offset(y = (-28).dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = 16.dp,
                            vertical = 18.dp
                        )
                    ) {
                        Text(
                            text = "Fitur Dailyfe",
                            color = DarkPlum,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        features.chunked(3).forEachIndexed {
                                index,
                                rowFeatures ->

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                rowFeatures.forEach { feature ->
                                    FeatureMenuItem(
                                        feature = feature,
                                        onClick = {
                                            onFeatureClick(feature.screen)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            if (index == 0) {
                                Spacer(
                                    modifier = Modifier.height(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // ACTIVITY HARI INI
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(
                    top = 12.dp,
                    bottom = 24.dp
                )
        ) {
            Text(
                text = "Hari ini",
                color = DarkPlum,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {

                if (
                    todaySchedules.isEmpty() &&
                    todayTasks.isEmpty()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Checklist,
                            contentDescription = null,
                            tint = MutedText,
                            modifier = Modifier.size(36.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Tidak ada aktivitas hari ini",
                            color = DarkPlum,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )

                        Text(
                            text = "Jadwal dan tugasmu akan muncul di sini.",
                            color = MutedText,
                            fontSize = 11.sp
                        )
                    }
                } else {
                    Column {

                        todaySchedules.forEachIndexed {
                                index,
                                schedule ->

                            TodayRow(
                                title = schedule.courseName,
                                subtitle = "${schedule.time} · ${schedule.room}",
                                category = "Kuliah"
                            )

                            if (
                                index < todaySchedules.lastIndex ||
                                todayTasks.isNotEmpty()
                            ) {
                                ActivityDivider()
                            }
                        }

                        todayTasks.forEachIndexed {
                                index,
                                task ->

                            TodayRow(
                                title = task.title,
                                subtitle = task.time,
                                category = task.category
                            )

                            if (index < todayTasks.lastIndex) {
                                ActivityDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(
                MutedText.copy(alpha = 0.15f)
            )
    )
}

@Composable
private fun FeatureMenuItem(
    feature: FeatureItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(54.dp),
            shape = RoundedCornerShape(17.dp),
            color = feature.color
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = feature.icon,
                    contentDescription = feature.title,
                    tint = DarkPlum,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = feature.title,
            fontSize = 11.sp,
            color = DarkPlum,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun TodayRow(
    title: String,
    subtitle: String,
    category: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 14.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = DarkPlum,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = subtitle,
                color = MutedText,
                fontSize = 11.sp
            )
        }

        Text(
            text = category,
            color = MutedText,
            fontSize = 12.sp
        )
    }
}

private fun formatRupiah(amount: Long): String {
    val hide = com.example.kostliv.feature.profile.SettingsManager.isHideBalanceEnabled()
    val symbol = com.example.kostliv.feature.profile.SettingsManager.getCurrencySymbol()
    if (hide) {
        return "$symbol •••••••"
    }
    val formatted = String.format(
        Locale("id", "ID"),
        "%,d",
        amount
    ).replace(',', '.')
    return "$symbol$formatted"
}
