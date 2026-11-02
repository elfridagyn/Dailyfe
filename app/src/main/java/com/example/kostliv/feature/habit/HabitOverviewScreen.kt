package com.example.kostliv.feature.habit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Color Palette Dailyfe
val RosePink = Color(0xFFE98FA8)
val Peach = Color(0xFFF4A58A)
val LightPeach = Color(0xFFFCE0D5)
val BackgroundColor = Color(0xFFFFF7F5)
val DarkPlum = Color(0xFF493B45)
val MutedPink = Color(0xFFB99DA5)

@Composable
fun HabitOverviewScreen(
    viewModel: HabitViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    when (uiState.currentScreen) {
        HabitScreenType.OVERVIEW -> HabitOverviewContent(viewModel, uiState)
        HabitScreenType.DETAIL -> HabitDetailContent(viewModel, uiState)
        HabitScreenType.FORM_ADD, HabitScreenType.FORM_EDIT -> HabitFormContent(viewModel, uiState)
    }
}

// ------------------- 1. OVERVIEW SCREEN -------------------
@Composable
private fun HabitOverviewContent(viewModel: HabitViewModel, uiState: HabitUiState) {
    Scaffold(
        containerColor = BackgroundColor,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 8.dp, start = 16.dp, end = 16.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(32.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { }
                        ) {
                            Icon(Icons.Outlined.Home, contentDescription = "Beranda", tint = MutedPink, modifier = Modifier.size(22.dp))
                            Text("Beranda", fontSize = 10.sp, color = MutedPink)
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { }
                        ) {
                            Icon(Icons.Outlined.Check, contentDescription = "Aktivitas", tint = RosePink, modifier = Modifier.size(22.dp))
                            Text("Aktivitas", fontSize = 10.sp, color = RosePink, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.width(48.dp))

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { }
                        ) {
                            Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = "DompetKu", tint = MutedPink, modifier = Modifier.size(22.dp))
                            Text("DompetKu", fontSize = 10.sp, color = MutedPink)
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { }
                        ) {
                            Icon(Icons.Outlined.Person, contentDescription = "Profil", tint = MutedPink, modifier = Modifier.size(22.dp))
                            Text("Profil", fontSize = 10.sp, color = MutedPink)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .offset(y = (-16).dp)
                        .size(56.dp)
                        .shadow(8.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(RosePink, Peach)))
                        .clickable { viewModel.openAddForm() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Kebiasaan", tint = Color.White, modifier = Modifier.size(30.dp))
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(listOf(RosePink, Peach)),
                        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
                    .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 32.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "Kebiasaan",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Hari ini",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${uiState.completedCount} dari ${uiState.totalCount} selesai",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val days = listOf(
                DaySelector("Sen", "2"), DaySelector("Sel", "3"),
                DaySelector("Rab", "4"), DaySelector("Kam", "5"),
                DaySelector("Jum", "6"), DaySelector("Sab", "7"), DaySelector("Min", "8")
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(days) { day ->
                    val isSelected = uiState.selectedDateNumber == day.dateNumber
                    val bgColor = if (isSelected) DarkPlum else Color.White
                    val textColor = if (isSelected) Color.White else DarkPlum
                    val subTextColor = if (isSelected) LightPeach else MutedPink

                    Card(
                        colors = CardDefaults.cardColors(containerColor = bgColor),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
                        modifier = Modifier
                            .width(52.dp)
                            .height(68.dp)
                            .clickable { viewModel.selectDay(day.dateNumber) }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(day.dayName, fontSize = 11.sp, color = subTextColor, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(day.dateNumber, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text("Daftar Kebiasaan (Tgl ${uiState.selectedDateNumber})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkPlum)
            }
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.habits) { habit ->
                    val itemColor = Color(habit.colorInt)
                    val checkBgColor by animateColorAsState(
                        targetValue = if (habit.isCompletedToday) itemColor else itemColor.copy(alpha = 0.35f),
                        animationSpec = spring(),
                        label = "checkColor"
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectHabitForDetail(habit) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(checkBgColor)
                                    .clickable { viewModel.toggleCheckHabit(habit.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (habit.isCompletedToday) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    habit.title,
                                    fontWeight = FontWeight.Bold,
                                    color = if (habit.isCompletedToday) MutedPink else DarkPlum,
                                    fontSize = 15.sp,
                                    textDecoration = if (habit.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Text(habit.frequencyText, color = MutedPink, fontSize = 12.sp)
                            }

                            Surface(color = LightPeach.copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Peach, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${habit.streakDays} hari", color = DarkPlum, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ------------------- 2. DETAIL SCREEN -------------------
@Composable
private fun HabitDetailContent(viewModel: HabitViewModel, uiState: HabitUiState) {
    val habit = uiState.selectedHabit ?: return

    Scaffold(containerColor = BackgroundColor) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(listOf(RosePink, Peach)),
                        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 32.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = habit.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Streak saat ini", fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${habit.streakDays} hari", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Streak terpanjang: 12 hari", fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("6/7", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DarkPlum)
                            Text("Minggu ini", fontSize = 12.sp, color = MutedPink)
                        }
                    }
                    Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("86%", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DarkPlum)
                            Text("Bulan ini", fontSize = 12.sp, color = MutedPink)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("Riwayat 4 Minggu", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkPlum)
                Spacer(modifier = Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(200.dp)
                ) {
                    items(28) { index ->
                        val isFilled = index % 3 != 0
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isFilled) RosePink else LightPeach)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { viewModel.openEditForm(habit) },
                        colors = ButtonDefaults.buttonColors(containerColor = RosePink),
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Edit", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { viewModel.deleteHabit(habit.id) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, RosePink)
                    ) {
                        Text("Hapus", color = RosePink, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ------------------- 3. FORM SCREEN -------------------
@Composable
private fun HabitFormContent(viewModel: HabitViewModel, uiState: HabitUiState) {
    val isEdit = uiState.currentScreen == HabitScreenType.FORM_EDIT
    val habit = uiState.selectedHabit

    var title by remember { mutableStateOf(habit?.title ?: "") }
    var target by remember { mutableStateOf(habit?.targetText ?: "") }
    var frequency by remember { mutableStateOf(habit?.frequencyText ?: "Setiap hari") }
    var selectedColorIndex by remember { mutableIntStateOf(0) }

    val colorsList = listOf(
        Color(0xFFE1F5FE), Color(0xFFFCE4EC), Color(0xFFFFE0B2),
        Color(0xFFEDE7F6), Color(0xFFFFF9C4)
    )

    Scaffold(containerColor = BackgroundColor) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(listOf(RosePink, Peach)),
                        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
                    .padding(start = 16.dp, end = 20.dp, top = 16.dp, bottom = 28.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.navigateBackToOverview() },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = if (isEdit) "Edit kebiasaan" else "Kebiasaan baru",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Text("Nama kebiasaan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkPlum)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = { Text("Kebiasaan baik apa hari ini?", color = MutedPink.copy(alpha = 0.6f)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = LightPeach,
                            focusedBorderColor = RosePink
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("Target", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkPlum)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it },
                        placeholder = { Text("8 gelas per hari", color = MutedPink.copy(alpha = 0.6f)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = LightPeach,
                            focusedBorderColor = RosePink
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("Frekuensi", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkPlum)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = { frequency = "Setiap hari" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (frequency == "Setiap hari") RosePink else Color.Transparent
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Text("Setiap hari", color = if (frequency == "Setiap hari") Color.White else MutedPink, fontSize = 13.sp)
                        }

                        Button(
                            onClick = { frequency = "Hari tertentu" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (frequency == "Hari tertentu") RosePink else Color.Transparent
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Text("Hari tertentu", color = if (frequency == "Hari tertentu") Color.White else MutedPink, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("Warna kebiasaan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkPlum)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        colorsList.forEachIndexed { index, color ->
                            val isSelected = selectedColorIndex == index
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { selectedColorIndex = index }
                                    .then(
                                        if (isSelected) Modifier.background(DarkPlum.copy(alpha = 0.2f), CircleShape) else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(RosePink)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        viewModel.saveHabit(
                            title = title,
                            target = target,
                            frequency = frequency,
                            colorInt = colorsList[selectedColorIndex].toArgb()
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(RosePink, Peach))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Simpan kebiasaan", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}