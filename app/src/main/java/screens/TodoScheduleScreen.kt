
package screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kostliv.feature.todo.viewmodel.ScheduleItem
import com.example.kostliv.feature.todo.viewmodel.TaskItem
import com.example.kostliv.feature.todo.viewmodel.TodoViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BackgroundColor = Color(0xFFFFF7F5)
private val DarkPlum = Color(0xFF493B45)
private val MutedPink = Color(0xFFB99DA5)
private val RosePink = Color(0xFFE98FA8)
private val Peach = Color(0xFFF4A58A)

@Composable
fun TodoScheduleScreen(
    viewModel: TodoViewModel = viewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    var showAddTaskScreen by remember { mutableStateOf(false) }
    var selectedTaskId by remember { mutableStateOf<Int?>(null) }

    var taskToEdit by remember { mutableStateOf<TaskItem?>(null) }
    var taskToDelete by remember { mutableStateOf<TaskItem?>(null) }

    var showAddSchedule by remember { mutableStateOf(false) }
    var scheduleToEdit by remember { mutableStateOf<ScheduleItem?>(null) }
    var scheduleToDelete by remember { mutableStateOf<ScheduleItem?>(null) }

    val currentDate = remember {
        SimpleDateFormat(
            "EEEE, dd MMMM yyyy",
            Locale("id", "ID")
        ).format(Date())
    }

    // HALAMAN TAMBAH TUGAS

    if (showAddTaskScreen) {
        AddTaskScreen(
            onBack = {
                showAddTaskScreen = false
            },
            onSave = { title, deadline, priority ->
                viewModel.addTask(title, deadline, priority)
                selectedTab = 1
                showAddTaskScreen = false
            }
        )
        return
    }

    // HALAMAN DETAIL TUGAS

    val selectedTask = viewModel.tasks.firstOrNull {
        it.id == selectedTaskId
    }

    if (selectedTask != null) {
        DetailTaskScreen(
            task = selectedTask,
            onBack = {
                selectedTaskId = null
            },
            onToggleComplete = {
                viewModel.toggleTaskCompletion(selectedTask.id)
            },
            onEdit = {
                taskToEdit = selectedTask
                selectedTaskId = null
            },
            onDelete = {
                taskToDelete = selectedTask
                selectedTaskId = null
            }
        )
        return
    }

    Scaffold(
        containerColor = BackgroundColor,
        bottomBar = {
            BottomNavigationBar(
                onAddClick = {
                    if (selectedTab == 2) {
                        showAddSchedule = true
                    } else {
                        showAddTaskScreen = true
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundColor)
                .padding(padding)
        ) {

            // HEADER

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(RosePink, Peach)
                        )
                    )
                    .padding(
                        horizontal = 24.dp,
                        vertical = 28.dp
                    )
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .background(Color.White, CircleShape)
                        )

                        Spacer(modifier = Modifier.width(18.dp))

                        Text(
                            text = "Aktivitas",
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = currentDate,
                        fontSize = 17.sp,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Atur tugas dan jadwal kuliahmu!",
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }

            // TAB

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Hari Ini", "Tugas", "Jadwal Kuliah")
                    .forEachIndexed { index, title ->

                        val selected = selectedTab == index

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (selected) RosePink else Color.White,
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable {
                                    selectedTab = index
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (selected) Color.White else DarkPlum,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
            }

            // KONTEN

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {

                // TAB HARI INI

                if (selectedTab == 0) {

                    item {
                        Text(
                            text = "Kuliah hari ini",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlum,
                            modifier = Modifier.padding(top = 14.dp)
                        )
                    }

                    if (viewModel.schedules.isEmpty()) {
                        item {
                            EmptyMessage("Tidak ada jadwal kuliah hari ini.")
                        }
                    } else {
                        items(
                            items = viewModel.schedules,
                            key = { "home_schedule_${it.id}" }
                        ) { schedule ->
                            HomeScheduleCard(schedule)
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Tugas hari ini",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlum
                        )
                    }

                    if (viewModel.tasks.isEmpty()) {
                        item {
                            EmptyMessage("Belum ada tugas hari ini.")
                        }
                    } else {
                        items(
                            items = viewModel.tasks,
                            key = { "home_task_${it.id}" }
                        ) { task ->
                            TaskCard(
                                task = task,
                                onClick = {
                                    selectedTaskId = task.id
                                },
                                onCheckedChange = {
                                    viewModel.toggleTaskCompletion(task.id)
                                },
                                onEdit = {
                                    taskToEdit = task
                                },
                                onDelete = {
                                    taskToDelete = task
                                },
                                showMenu = false
                            )
                        }
                    }
                }

                // TAB TUGAS

                if (selectedTab == 1) {

                    item {
                        Text(
                            text = "Daftar Tugas",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlum,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    if (viewModel.tasks.isEmpty()) {
                        item {
                            EmptyMessage("Belum ada tugas.")
                        }
                    } else {
                        items(
                            items = viewModel.tasks,
                            key = { "task_${it.id}" }
                        ) { task ->
                            TaskCard(
                                task = task,
                                onClick = {
                                    selectedTaskId = task.id
                                },
                                onCheckedChange = {
                                    viewModel.toggleTaskCompletion(task.id)
                                },
                                onEdit = {
                                    taskToEdit = task
                                },
                                onDelete = {
                                    taskToDelete = task
                                }
                            )
                        }
                    }
                }

                // TAB JADWAL KULIAH

                if (selectedTab == 2) {

                    item {
                        Text(
                            text = "Jadwal Kuliah",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlum,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    if (viewModel.schedules.isEmpty()) {
                        item {
                            EmptyMessage("Belum ada jadwal kuliah.")
                        }
                    } else {
                        items(
                            items = viewModel.schedules,
                            key = { "schedule_${it.id}" }
                        ) { schedule ->
                            ScheduleCard(
                                schedule = schedule,
                                onEdit = {
                                    scheduleToEdit = schedule
                                },
                                onDelete = {
                                    scheduleToDelete = schedule
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // EDIT TUGAS

    taskToEdit?.let { task ->
        TaskDialog(
            title = "Edit Tugas",
            initialTitle = task.title,
            initialDeadline = task.deadline,
            initialPriority = task.priority,
            onDismiss = {
                taskToEdit = null
            },
            onSave = { title, deadline, priority ->
                viewModel.updateTask(
                    task.id,
                    title,
                    deadline,
                    priority
                )
                taskToEdit = null
            }
        )
    }

    // HAPUS TUGAS

    taskToDelete?.let { task ->
        ConfirmDeleteDialog(
            message = "Hapus tugas '${task.title}'?",
            onDismiss = {
                taskToDelete = null
            },
            onConfirm = {
                viewModel.deleteTask(task.id)
                taskToDelete = null
            }
        )
    }

    // TAMBAH JADWAL

    if (showAddSchedule) {
        ScheduleDialog(
            title = "Tambah Jadwal Kuliah",
            onDismiss = {
                showAddSchedule = false
            },
            onSave = { name, day, start, end, room ->
                viewModel.addSchedule(
                    name,
                    day,
                    start,
                    end,
                    room
                )
                showAddSchedule = false
            }
        )
    }

    // EDIT JADWAL

    scheduleToEdit?.let { schedule ->
        ScheduleDialog(
            title = "Edit Jadwal Kuliah",
            initialName = schedule.courseName,
            initialDay = schedule.day,
            initialStart = schedule.startTime,
            initialEnd = schedule.endTime,
            initialRoom = schedule.room,
            onDismiss = {
                scheduleToEdit = null
            },
            onSave = { name, day, start, end, room ->
                viewModel.updateSchedule(
                    schedule.id,
                    name,
                    day,
                    start,
                    end,
                    room
                )
                scheduleToEdit = null
            }
        )
    }

    // HAPUS JADWAL

    scheduleToDelete?.let { schedule ->
        ConfirmDeleteDialog(
            message = "Hapus jadwal '${schedule.courseName}'?",
            onDismiss = {
                scheduleToDelete = null
            },
            onConfirm = {
                viewModel.deleteSchedule(schedule.id)
                scheduleToDelete = null
            }
        )
    }
}

// NAVBAR

@Composable
private fun BottomNavigationBar(
    onAddClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(BackgroundColor)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp)
                .background(Color.White, RoundedCornerShape(40.dp))
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomNavItem("⌂", "Beranda", false)
            BottomNavItem("✓", "Aktivitas", true)

            Spacer(modifier = Modifier.weight(1f))

            BottomNavItem("▣", "DompetKu", false)
            BottomNavItem("♙", "Profil", false)
        }

        Box(
            modifier = Modifier
                .size(68.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(RosePink, Peach)
                    ),
                    CircleShape
                )
                .clickable {
                    onAddClick()
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+",
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.Light
            )
        }
    }
}

// ITEM NAVBAR

@Composable
private fun RowScope.BottomNavItem(
    symbol: String,
    label: String,
    selected: Boolean
) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = symbol,
            fontSize = 29.sp,
            color = if (selected) RosePink else MutedPink
        )

        Text(
            text = label,
            fontSize = 12.sp,
            color = if (selected) RosePink else MutedPink,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}

// KARTU KULIAH HARI INI

@Composable
private fun HomeScheduleCard(
    schedule: ScheduleItem
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(65.dp)
                    .background(
                        RosePink,
                        RoundedCornerShape(10.dp)
                    )
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = schedule.courseName,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlum,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${schedule.startTime}–${schedule.endTime} • ${schedule.room}",
                    color = MutedPink,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// KARTU JADWAL

@Composable
private fun ScheduleCard(
    schedule: ScheduleItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(65.dp)
                    .background(
                        RosePink,
                        RoundedCornerShape(5.dp)
                    )
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = schedule.courseName,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlum,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "${schedule.day} • ${schedule.startTime} - ${schedule.endTime}",
                    color = MutedPink,
                    fontSize = 12.sp
                )

                Text(
                    text = schedule.room,
                    color = DarkPlum,
                    fontSize = 12.sp
                )
            }

            Box {
                Text(
                    text = "⋮",
                    modifier = Modifier
                        .clickable {
                            menuExpanded = true
                        }
                        .padding(8.dp),
                    color = MutedPink,
                    fontSize = 24.sp
                )

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = {
                        menuExpanded = false
                    }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text("Edit")
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text("Hapus")
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

// KARTU TUGAS

@Composable
private fun TaskCard(
    task: TaskItem,
    onClick: () -> Unit,
    onCheckedChange: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    showMenu: Boolean = true
) {
    var menuExpanded by remember {
        mutableStateOf(false)
    }

    val priorityColor = when (task.priority) {
        "Tinggi" -> Color(0xFFFBE3EB)
        "Sedang" -> Color(0xFFFFF1CC)
        "Rendah" -> Color(0xFFE5F3EE)
        "Selesai" -> Color(0xFFE0F2ED)
        else -> Color(0xFFFBE3EB)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = {
                    onCheckedChange()
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = RosePink,
                    uncheckedColor = MutedPink
                )
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            ) {
                Text(
                    text = task.title,
                    color = DarkPlum,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = if (task.isCompleted) {
                        "Selesai"
                    } else {
                        task.deadline
                    },
                    color = MutedPink,
                    fontSize = 12.sp
                )
            }

            Box(
                modifier = Modifier
                    .background(
                        if (task.isCompleted) {
                            Color(0xFFE0F2ED)
                        } else {
                            priorityColor
                        },
                        RoundedCornerShape(30.dp)
                    )
                    .padding(
                        horizontal = 15.dp,
                        vertical = 9.dp
                    )
            ) {
                Text(
                    text = if (task.isCompleted) {
                        "Selesai"
                    } else {
                        task.priority
                    },
                    color = Color(0xFFAA456D),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (showMenu) {
                Box {
                    Text(
                        text = "⋮",
                        modifier = Modifier
                            .clickable {
                                menuExpanded = true
                            }
                            .padding(8.dp),
                        color = MutedPink,
                        fontSize = 24.sp
                    )

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = {
                            menuExpanded = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text("Edit")
                            },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text("Hapus")
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}

// FORM EDIT TUGAS

@Composable
private fun TaskDialog(
    title: String,
    initialTitle: String = "",
    initialDeadline: String = "",
    initialPriority: String = "Sedang",
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var taskTitle by remember(title, initialTitle) {
        mutableStateOf(initialTitle)
    }

    var deadline by remember(title, initialDeadline) {
        mutableStateOf(initialDeadline)
    }

    var priority by remember(title, initialPriority) {
        mutableStateOf(initialPriority)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(title)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = {
                        taskTitle = it
                    },
                    label = {
                        Text("Nama tugas")
                    },
                    singleLine = true
                )

                OutlinedTextField(
                    value = deadline,
                    onValueChange = {
                        deadline = it
                    },
                    label = {
                        Text("Tenggat tugas")
                    },
                    placeholder = {
                        Text("Contoh: Tenggat 23.59")
                    },
                    singleLine = true
                )

                SimpleDropdown(
                    label = "Prioritas",
                    selected = priority,
                    options = listOf(
                        "Rendah",
                        "Sedang",
                        "Tinggi"
                    ),
                    onSelected = {
                        priority = it
                    }
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = taskTitle.isNotBlank(),
                onClick = {
                    onSave(
                        taskTitle.trim(),
                        deadline.trim(),
                        priority
                    )
                }
            ) {
                Text(
                    "Simpan",
                    color = RosePink
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Batal")
            }
        }
    )
}

// FORM JADWAL

@Composable
private fun ScheduleDialog(
    title: String,
    initialName: String = "",
    initialDay: String = "Senin",
    initialStart: String = "",
    initialEnd: String = "",
    initialRoom: String = "",
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var courseName by remember(title, initialName) {
        mutableStateOf(initialName)
    }

    var day by remember(title, initialDay) {
        mutableStateOf(initialDay)
    }

    var startTime by remember(title, initialStart) {
        mutableStateOf(initialStart)
    }

    var endTime by remember(title, initialEnd) {
        mutableStateOf(initialEnd)
    }

    var room by remember(title, initialRoom) {
        mutableStateOf(initialRoom)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(title)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = courseName,
                    onValueChange = {
                        courseName = it
                    },
                    label = {
                        Text("Nama mata kuliah")
                    },
                    singleLine = true
                )

                SimpleDropdown(
                    label = "Hari",
                    selected = day,
                    options = listOf(
                        "Senin",
                        "Selasa",
                        "Rabu",
                        "Kamis",
                        "Jumat",
                        "Sabtu",
                        "Minggu"
                    ),
                    onSelected = {
                        day = it
                    }
                )

                OutlinedTextField(
                    value = startTime,
                    onValueChange = {
                        startTime = it
                    },
                    label = {
                        Text("Jam mulai")
                    },
                    placeholder = {
                        Text("08.00")
                    },
                    singleLine = true
                )

                OutlinedTextField(
                    value = endTime,
                    onValueChange = {
                        endTime = it
                    },
                    label = {
                        Text("Jam selesai")
                    },
                    placeholder = {
                        Text("10.30")
                    },
                    singleLine = true
                )

                OutlinedTextField(
                    value = room,
                    onValueChange = {
                        room = it
                    },
                    label = {
                        Text("Ruangan")
                    },
                    placeholder = {
                        Text("Contoh: Lab Komputer 2")
                    },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = courseName.isNotBlank(),
                onClick = {
                    onSave(
                        courseName.trim(),
                        day,
                        startTime.trim(),
                        endTime.trim(),
                        room.trim()
                    )
                }
            ) {
                Text(
                    "Simpan",
                    color = RosePink
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Batal")
            }
        }
    )
}

// DROPDOWN

@Composable
private fun SimpleDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    Box {
        OutlinedButton(
            onClick = {
                expanded = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "$label: $selected",
                color = DarkPlum
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option)
                    },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

// DIALOG HAPUS

@Composable
private fun ConfirmDeleteDialog(
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Konfirmasi Hapus")
        },
        text = {
            Text(message)
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text(
                    "Hapus",
                    color = Color(0xFFE56B6F)
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Batal")
            }
        }
    )
}

// PESAN KOSONG

@Composable
private fun EmptyMessage(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(18.dp),
            color = MutedPink,
            fontSize = 13.sp
        )
    }
}
