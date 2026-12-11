
package com.example.kostliv.feature.todo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.feature.todo.model.TodoItem
import com.example.kostliv.feature.todo.model.ScheduleItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val BgColor = Color(0xFFFFF7F5)
private val DarkPlum = Color(0xFF493B45)
private val MutedPink = Color(0xFFB99DA5)
private val RosePink = Color(0xFFE98FA8)
private val PeachColor = Color(0xFFF4A58A)
private val LightPink = Color(0xFFFCE4EC)

private val HeaderBrush = Brush.verticalGradient(
    colors = listOf(RosePink, PeachColor)
)

private val IndonesianLocale = Locale("id", "ID")

private fun dayName(calendar: Calendar): String {
    return SimpleDateFormat("EEEE", IndonesianLocale)
        .format(calendar.time)
        .replaceFirstChar { it.uppercase(IndonesianLocale) }
}

private fun sameDayName(first: String, second: String): Boolean {
    return first.trim().equals(second.trim(), ignoreCase = true) ||
            (first.trim().equals("Jum'at", true) &&
                    second.trim().equals("Jumat", true)) ||
            (first.trim().equals("Jumat", true) &&
                    second.trim().equals("Jum'at", true))
}

private fun formatScheduleTime(schedule: ScheduleItem): String {
    val rawTime = schedule.time.ifBlank {
        "${schedule.startTime} - ${schedule.endTime}"
    }

    return rawTime
        .replace(":", ".")
        .replace("-", "–")
        .replace("  ", " ")
        .trim()
}

@Composable
fun TodoScheduleScreen(
    todoItems: List<TodoItem> = emptyList(),
    scheduleItems: List<ScheduleItem> = emptyList(),
    onTodoCheckedChange: (String, Boolean) -> Unit = { _, _ -> },
    onTodoClick: (String) -> Unit = {},
    onAddTaskClick: () -> Unit = {},
    onScheduleClick: (String) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    var selectedDate by remember {
        mutableStateOf(Calendar.getInstance())
    }

    val selectedDayName = dayName(selectedDate)

    val todaySchedules = scheduleItems
        .filter {
            sameDayName(it.day, dayName(Calendar.getInstance()))
        }
        .sortedBy {
            it.startTime.ifBlank { it.time }
        }

    val selectedDateSchedules = scheduleItems
        .filter {
            sameDayName(it.day, selectedDayName)
        }
        .sortedBy {
            it.startTime.ifBlank { it.time }
        }

    val displayedSchedules = if (selectedTab == 2) {
        selectedDateSchedules
    } else {
        todaySchedules
    }

    val sortedTasks = todoItems.sortedBy { it.time }

    val currentDateText = SimpleDateFormat(
        "EEEE, dd MMMM yyyy",
        IndonesianLocale
    ).format(Date()).replaceFirstChar {
        it.uppercase(IndonesianLocale)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {

        // LATAR HEADER GRADASI
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(
                    RoundedCornerShape(
                        bottomStart = 38.dp,
                        bottomEnd = 38.dp
                    )
                )
                .background(HeaderBrush)
        )

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // HEADER AKTIVITAS
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✦",
                                fontSize = 19.sp,
                                color = RosePink
                            )
                        }

                        Spacer(modifier = Modifier.width(15.dp))

                        Text(
                            text = "Aktivitas",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = currentDateText,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }

            // TAB MENU
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-18).dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color.White)
                    .padding(5.dp),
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

            // ISI HALAMAN
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(
                    top = if (selectedTab == 2) 12.dp else 4.dp,
                    bottom = 125.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                // TAB JADWAL KULIAH
                if (selectedTab == 2) {
                    item {
                        WeeklyCalendar(
                            selectedDate = selectedDate,
                            onDateSelected = { selectedDate = it }
                        )
                    }
                }

                // BAGIAN JADWAL
                if (selectedTab == 0 || selectedTab == 2) {
                    item {
                        Text(
                            text = if (selectedTab == 2) {
                                "$selectedDayName • ${displayedSchedules.size} kelas"
                            } else {
                                "Kuliah Hari Ini"
                            },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlum
                        )
                    }

                    if (displayedSchedules.isEmpty()) {
                        item {
                            EmptySchedule()
                        }
                    } else {
                        items(
                            count = displayedSchedules.size,
                            key = {
                                "schedule_${displayedSchedules[it].id}"
                            }
                        ) { index ->
                            val schedule = displayedSchedules[index]

                            ScheduleCard(
                                time = formatScheduleTime(schedule),
                                title = schedule.courseName,
                                lecturer = schedule.lecturer,
                                location = schedule.room,
                                onClick = {
                                    onScheduleClick(schedule.id)
                                }
                            )
                        }
                    }
                }

                // BAGIAN TUGAS
                if (selectedTab == 0 || selectedTab == 1) {
                    item {
                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = "Daftar Tugas",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlum
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = "Jangan lupa selesaikan tugasmu",
                            fontSize = 12.sp,
                            color = MutedPink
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
                                "task_${sortedTasks[it].id}"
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
                                    LightPink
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
                                },
                                onClick = {
                                    onTodoClick(task.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// KALENDER HORIZONTAL 7 HARI
@Composable
private fun WeeklyCalendar(
    selectedDate: Calendar,
    onDateSelected: (Calendar) -> Unit
) {
    val firstDayOfWeek = (selectedDate.clone() as Calendar).apply {
        val offset = (get(Calendar.DAY_OF_WEEK) + 5) % 7
        add(Calendar.DAY_OF_MONTH, -offset)
    }

    val dayLabels = listOf(
        "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(7) { index ->
            val date = firstDayOfWeek.clone() as Calendar
            date.add(Calendar.DAY_OF_MONTH, index)

            val selected =
                date.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR) &&
                        date.get(Calendar.MONTH) == selectedDate.get(Calendar.MONTH) &&
                        date.get(Calendar.DAY_OF_MONTH) == selectedDate.get(Calendar.DAY_OF_MONTH)

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(62.dp)
                    .clickable {
                        onDateSelected(date)
                    },
                shape = RoundedCornerShape(17.dp),
                color = if (selected) RosePink else Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = dayLabels[index],
                        fontSize = 10.sp,
                        color = if (selected) {
                            Color.White
                        } else {
                            MutedPink
                        }
                    )

                    Text(
                        text = date.get(Calendar.DAY_OF_MONTH).toString(),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) {
                            Color.White
                        } else {
                            DarkPlum
                        }
                    )
                }
            }
        }
    }
}

// KARTU JADWAL
@Composable
private fun ScheduleCard(
    time: String,
    title: String,
    lecturer: String,
    location: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPlum
            )

            if (lecturer.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = lecturer,
                    fontSize = 13.sp,
                    color = MutedPink
                )
            }

            Spacer(modifier = Modifier.height(13.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(LightPink)
                    .padding(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    )
            ) {
                Text(
                    text = "$time • $location",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFAD456F)
                )
            }
        }
    }
}

// TAMPILAN KETIKA BELUM ADA JADWAL
@Composable
private fun EmptySchedule() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Text(
            text = "Belum ada jadwal kuliah pada hari ini.",
            modifier = Modifier.padding(20.dp),
            color = MutedPink,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

// TAB MENU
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
            .height(42.dp),
        shape = RoundedCornerShape(17.dp),
        contentPadding = PaddingValues(horizontal = 3.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) {
                Color(0xFFC96791)
            } else {
                Color.Transparent
            },
            contentColor = if (isSelected) {
                Color.White
            } else {
                MutedPink
            }
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp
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

// KARTU TUGAS
@Composable
private fun TaskCard(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeBg: Color,
    badgeColor: Color,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit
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
                modifier = Modifier
                    .weight(1f)
                    .clickable { onClick() }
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

@Preview(showBackground = true)
@Composable
private fun TodoSchedulePreview() {
    MaterialTheme {
        TodoScheduleScreen(
            todoItems = listOf(
                TodoItem(
                    "1",
                    "Tugas Pemrograman Mobile",
                    "10:00",
                    "Tugas"
                ),
                TodoItem(
                    "2",
                    "Belajar Basdat",
                    "13:00",
                    "Belajar",
                    true
                )
            ),
            scheduleItems = listOf(
                ScheduleItem(
                    id = "1",
                    courseName = "Pemrograman Aplikasi Mobile",
                    day = "Senin",
                    time = "08:00 - 10:30",
                    room = "Lab Komputer 2",
                    lecturer = "M. Aminul Akbar, M.T."
                ),
                ScheduleItem(
                    id = "2",
                    courseName = "Basis Data",
                    day = "Senin",
                    time = "13:00 - 14:40",
                    room = "Ruang F2.3",
                    lecturer = "Dr. Rizky Pratama"
                )
            )
        )
    }
}
