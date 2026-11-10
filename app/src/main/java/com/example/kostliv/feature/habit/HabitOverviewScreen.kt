
package com.example.kostliv.feature.habit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ------------------- COLOR PALETTE -------------------

val RosePink = Color(0xFFE98FA8)
val Peach = Color(0xFFF4A58A)
val LightPeach = Color(0xFFFCE0D5)
val BackgroundColor = Color(0xFFFFF7F5)
val DarkPlum = Color(0xFF493B45)
val MutedPink = Color(0xFFB99DA5)

// ------------------- HEADER BACKGROUND -------------------

@Composable
private fun HabitHeaderBackground(height: Dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(
                RoundedCornerShape(
                    bottomStart = 32.dp,
                    bottomEnd = 32.dp
                )
            )
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(RosePink, Peach)
                )
            )
    )
}

// ------------------- MAIN SCREEN -------------------

@Composable
fun HabitOverviewScreen(
    viewModel: HabitViewModel = remember { HabitViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    when (uiState.currentScreen) {
        HabitScreenType.OVERVIEW ->
            HabitOverviewContent(viewModel, uiState)

        HabitScreenType.DETAIL ->
            HabitDetailContent(viewModel, uiState)

        HabitScreenType.FORM_ADD,
        HabitScreenType.FORM_EDIT ->
            HabitFormContent(viewModel, uiState)
    }
}

// ------------------- 1. OVERVIEW SCREEN -------------------

@Composable
private fun HabitOverviewContent(
    viewModel: HabitViewModel,
    uiState: HabitUiState
) {
    val progressPercentage = if (uiState.totalCount > 0) {
        (
                uiState.completedCount.toFloat() /
                        uiState.totalCount.toFloat() * 100
                ).toInt()
    } else {
        0
    }

    val progress = if (uiState.totalCount > 0) {
        uiState.completedCount.toFloat() / uiState.totalCount.toFloat()
    } else {
        0f
    }

    val days = listOf(
        DaySelector("Sen", "2"),
        DaySelector("Sel", "3"),
        DaySelector("Rab", "4"),
        DaySelector("Kam", "5"),
        DaySelector("Jum", "6"),
        DaySelector("Sab", "7"),
        DaySelector("Min", "8")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        HabitHeaderBackground(height = 280.dp)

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
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Habit Tracker",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 14.sp
                        )

                        Text(
                            text = "Target Hari Ini",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "$progressPercentage%",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.35f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${uiState.completedCount} dari ${uiState.totalCount} kebiasaan selesai",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // MINGGU INI
            Text(
                text = "Minggu Ini",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPlum,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(days) { day ->
                    val isSelected =
                        uiState.selectedDateNumber == day.dateNumber

                    val bgColor =
                        if (isSelected) DarkPlum else Color.White

                    val textColor =
                        if (isSelected) Color.White else DarkPlum

                    val subTextColor =
                        if (isSelected) LightPeach else MutedPink

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = bgColor
                        ),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = if (isSelected) 4.dp else 1.dp
                        ),
                        modifier = Modifier
                            .width(52.dp)
                            .height(68.dp)
                            .clickable {
                                viewModel.selectDay(day.dateNumber)
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = day.dayName,
                                fontSize = 11.sp,
                                color = subTextColor,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = day.dateNumber,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // DAFTAR KEBIASAAN (TANPA TOMBOL TAMBAH)
            Text(
                text = "Daftar Kebiasaan (Tanggal ${uiState.selectedDateNumber})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPlum,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    bottom = 100.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.habits) { habit ->
                    val itemColor = Color(habit.colorInt)

                    val checkBgColor by animateColorAsState(
                        targetValue = if (habit.isCompletedToday) {
                            itemColor
                        } else {
                            itemColor.copy(alpha = 0.35f)
                        },
                        animationSpec = spring(),
                        label = "checkColor"
                    )

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.selectHabitForDetail(habit)
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(checkBgColor)
                                    .clickable {
                                        viewModel.toggleCheckHabit(habit.id)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (habit.isCompletedToday) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = habit.title,
                                    fontWeight = FontWeight.Bold,
                                    color = if (habit.isCompletedToday) {
                                        MutedPink
                                    } else {
                                        DarkPlum
                                    },
                                    fontSize = 15.sp,
                                    textDecoration = if (habit.isCompletedToday) {
                                        TextDecoration.LineThrough
                                    } else {
                                        TextDecoration.None
                                    }
                                )

                                Text(
                                    text = habit.frequencyText,
                                    color = MutedPink,
                                    fontSize = 12.sp
                                )
                            }

                            Surface(
                                color = LightPeach.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 6.dp
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = Peach,
                                        modifier = Modifier.size(14.dp)
                                    )

                                    Spacer(modifier = Modifier.width(4.dp))

                                    Text(
                                        text = "${habit.streakDays} hari",
                                        color = DarkPlum,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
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
private fun HabitDetailContent(
    viewModel: HabitViewModel,
    uiState: HabitUiState
) {
    val habit = uiState.selectedHabit ?: return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        HabitHeaderBackground(height = 250.dp)

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // HEADER
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 12.dp,
                        bottom = 24.dp
                    )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            viewModel.navigateBackToOverview()
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Text(
                        text = habit.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Streak saat ini",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${habit.streakDays} hari",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Streak terpanjang: 12 hari",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            // DETAIL CONTENT
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "6/7",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlum
                            )

                            Text(
                                text = "Minggu ini",
                                fontSize = 12.sp,
                                color = MutedPink
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "86%",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlum
                            )

                            Text(
                                text = "Bulan ini",
                                fontSize = 12.sp,
                                color = MutedPink
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Riwayat 4 Minggu",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlum
                )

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
                                .background(
                                    if (isFilled) RosePink else LightPeach
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.openEditForm(habit)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RosePink
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "Edit",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.deleteHabit(habit.id)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, RosePink)
                    ) {
                        Text(
                            text = "Hapus",
                            color = RosePink,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ------------------- 3. FORM SCREEN -------------------

@Composable
private fun HabitFormContent(
    viewModel: HabitViewModel,
    uiState: HabitUiState
) {
    val isEdit = uiState.currentScreen == HabitScreenType.FORM_EDIT
    val habit = uiState.selectedHabit

    var title by remember(habit?.id) {
        mutableStateOf(habit?.title ?: "")
    }

    var target by remember(habit?.id) {
        mutableStateOf(habit?.targetText ?: "")
    }

    var frequency by remember(habit?.id) {
        mutableStateOf(habit?.frequencyText ?: "Setiap hari")
    }

    var selectedColorIndex by remember(habit?.id) {
        mutableIntStateOf(0)
    }

    val colorsList = listOf(
        Color(0xFFE1F5FE),
        Color(0xFFFCE4EC),
        Color(0xFFFFE0B2),
        Color(0xFFEDE7F6),
        Color(0xFFFFF9C4)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        HabitHeaderBackground(height = 150.dp)

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        start = 16.dp,
                        end = 20.dp,
                        top = 12.dp,
                        bottom = 20.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        viewModel.navigateBackToOverview()
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.3f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = if (isEdit) {
                        "Edit kebiasaan"
                    } else {
                        "Kebiasaan baru"
                    },
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // FORM CARD
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 0.dp
                ),
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Nama kebiasaan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = {
                            Text(
                                text = "Kebiasaan baik apa hari ini?",
                                color = MutedPink.copy(alpha = 0.6f)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = LightPeach,
                            focusedBorderColor = RosePink
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Target",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it },
                        placeholder = {
                            Text(
                                text = "8 gelas per hari",
                                color = MutedPink.copy(alpha = 0.6f)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = LightPeach,
                            focusedBorderColor = RosePink
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Frekuensi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = {
                                frequency = "Setiap hari"
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (frequency == "Setiap hari") {
                                    RosePink
                                } else {
                                    Color.Transparent
                                }
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Text(
                                text = "Setiap hari",
                                color = if (frequency == "Setiap hari") {
                                    Color.White
                                } else {
                                    MutedPink
                                },
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = {
                                frequency = "Hari tertentu"
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (frequency == "Hari tertentu") {
                                    RosePink
                                } else {
                                    Color.Transparent
                                }
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Text(
                                text = "Hari tertentu",
                                color = if (frequency == "Hari tertentu") {
                                    Color.White
                                } else {
                                    MutedPink
                                },
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Warna kebiasaan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        colorsList.forEachIndexed { index, color ->
                            val isSelected = selectedColorIndex == index

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable {
                                        selectedColorIndex = index
                                    }
                                    .then(
                                        if (isSelected) {
                                            Modifier.background(
                                                DarkPlum.copy(alpha = 0.2f),
                                                CircleShape
                                            )
                                        } else {
                                            Modifier
                                        }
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

            // SAVE BUTTON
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 10.dp
                    )
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(RosePink, Peach)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Simpan kebiasaan",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
