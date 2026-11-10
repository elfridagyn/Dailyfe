
package com.example.kostliv.feature.todo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.kostliv.feature.todo.model.TodoItem
import com.example.kostliv.feature.todo.model.ScheduleItem

// ---------- Warna ----------
private val BgColor = Color(0xFFFFF7F5)
private val DarkPlum = Color(0xFF493B45)
private val MutedPink = Color(0xFFB99DA5)
private val RosePink = Color(0xFFE98FA8)
private val PeachColor = Color(0xFFF4A58A)

// ---------- Header ----------
private val HeaderBrush = Brush.verticalGradient(
    colors = listOf(RosePink, PeachColor)
)

private val HeaderHeight = 215.dp

@Composable
fun TodoScheduleScreen(
    todoItems: List<TodoItem> = emptyList(),
    scheduleItems: List<ScheduleItem> = emptyList(),
    onTodoCheckedChange: (String, Boolean) -> Unit = { _, _ -> }
) {
    var selectedTab by remember {
        mutableIntStateOf(0)
    }

    val locale = Locale("id", "ID")

    val today = remember {
        SimpleDateFormat(
            "EEEE",
            locale
        ).format(Date()).lowercase(locale)
    }

    val todaySchedules = scheduleItems
        .filter {
            it.day.trim().lowercase(locale) == today
        }
        .sortedBy {
            it.time
        }

    val sortedTasks = todoItems.sortedBy {
        it.time
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        // Background header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(HeaderHeight)
                .clip(
                    RoundedCornerShape(
                        bottomStart = 30.dp,
                        bottomEnd = 30.dp
                    )
                )
                .background(HeaderBrush)
        )

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // HEADER
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(
                                Color.White.copy(alpha = 0.22f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Aktivitas",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Text(
                            text = "Atur jadwal dan tugasmu hari ini",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )

                    Text(
                        text = SimpleDateFormat(
                            "EEEE, dd MMMM yyyy",
                            locale
                        ).format(Date()).replaceFirstChar {
                            it.uppercase()
                        },
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // TAB
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.95f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TabButton(
                        text = "Hari Ini",
                        isSelected = selectedTab == 0
                    ) {
                        selectedTab = 0
                    }

                    TabButton(
                        text = "Tugas",
                        isSelected = selectedTab == 1
                    ) {
                        selectedTab = 1
                    }

                    TabButton(
                        text = "Jadwal Kuliah",
                        isSelected = selectedTab == 2
                    ) {
                        selectedTab = 2
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // CONTENT
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(
                    top = 22.dp,
                    bottom = 120.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // JADWAL KULIAH
                if (selectedTab == 0 || selectedTab == 2) {

                    item {
                        SectionHeader(
                            title = "Jadwal Kuliah",
                            subtitle = "Agenda perkuliahanmu"
                        )
                    }

                    if (todaySchedules.isEmpty()) {
                        item {
                            Text(
                                text = "Tidak ada jadwal kuliah hari ini.",
                                color = MutedPink,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        items(
                            count = todaySchedules.size,
                            key = {
                                todaySchedules[it].id
                            }
                        ) { index ->

                            val schedule = todaySchedules[index]

                            ScheduleCard(
                                time = schedule.time,
                                title = schedule.courseName,
                                location = schedule.room,
                                accentColor = if (index % 2 == 0) {
                                    RosePink
                                } else {
                                    PeachColor
                                }
                            )
                        }
                    }
                }

                // DAFTAR TUGAS
                if (selectedTab == 0 || selectedTab == 1) {

                    item {
                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        SectionHeader(
                            title = "Daftar Tugas",
                            subtitle = "Jangan lupa selesaikan tugasmu"
                        )
                    }

                    if (sortedTasks.isEmpty()) {
                        item {
                            Text(
                                text = "Belum ada tugas.",
                                color = MutedPink,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        items(
                            count = sortedTasks.size,
                            key = {
                                sortedTasks[it].id
                            }
                        ) { index ->

                            val task = sortedTasks[index]

                            val completed = task.isCompleted

                            TaskCard(
                                title = task.title,
                                subtitle = "Pukul ${task.time}",
                                badgeText = if (completed) {
                                    "Selesai"
                                } else {
                                    task.category
                                },
                                badgeBg = if (completed) {
                                    Color(0xFFE8F5E9)
                                } else {
                                    Color(0xFFFCE4EC)
                                },
                                badgeColor = if (completed) {
                                    Color(0xFF388E3C)
                                } else {
                                    Color(0xFFC2185B)
                                },
                                isChecked = completed,
                                onCheckedChange = { checked ->
                                    onTodoCheckedChange(
                                        task.id,
                                        checked
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------- Section Header ----------
@Composable
private fun SectionHeader(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = DarkPlum
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = MutedPink
        )
    }
}

// ---------- Tab Button ----------
@Composable
private fun RowScope.TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .height(40.dp),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) RosePink else Color.Transparent,
            contentColor = if (isSelected) Color.White else DarkPlum
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (isSelected) 2.dp else 0.dp
        )
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = if (isSelected) {
                FontWeight.Bold
            } else {
                FontWeight.Medium
            }
        )
    }
}

// ---------- Schedule Card ----------
@Composable
private fun ScheduleCard(
    time: String,
    title: String,
    location: String,
    accentColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(65.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )

                    Spacer(modifier = Modifier.width(5.dp))

                    Text(
                        text = time,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor
                    )
                }

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlum
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = location,
                    fontSize = 12.sp,
                    color = MutedPink
                )
            }
        }
    }
}

// ---------- Task Card ----------
@Composable
private fun TaskCard(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeBg: Color,
    badgeColor: Color,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isChecked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = RosePink,
                    uncheckedColor = MutedPink
                )
            )

            Spacer(modifier = Modifier.width(6.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isChecked) {
                        MutedPink
                    } else {
                        DarkPlum
                    }
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MutedPink
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeBg)
                    .padding(
                        horizontal = 10.dp,
                        vertical = 6.dp
                    )
            ) {
                Text(
                    text = badgeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor
                )
            }
        }
    }
}

// ---------- Preview ----------
@Preview(showBackground = true)
@Composable
private fun TodoSchedulePreview() {
    MaterialTheme {
        TodoScheduleScreen(
            todoItems = listOf(
                TodoItem("1", "Tugas Pemrograman Mobile", "10:00", "Tugas", false),
                TodoItem("2", "Belajar Basdat", "13:00", "Belajar", true)
            ),
            scheduleItems = listOf(
                ScheduleItem(
                    "1",
                    "Pemrograman Mobile",
                    SimpleDateFormat("EEEE", Locale("id", "ID")).format(Date()),
                    "08:00 - 10:00",
                    "Lab 2"
                )
            ),
            onTodoCheckedChange = { _, _ -> }
        )
    }
}
