package com.example.kostliv.feature.habit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ------------------- COLOR PALETTE & CONSTANTS -------------------

val RosePink = Color(0xFFE98FA8)
val Peach = Color(0xFFF4A58A)
val LightPeach = Color(0xFFFCE0D5)
val BackgroundColor = Color(0xFFFFF7F5)
val DarkPlum = Color(0xFF493B45)
val MutedPink = Color(0xFFB99DA5)

private val VerticalHeaderBrush = Brush.verticalGradient(colors = listOf(RosePink, Peach))
private val HorizontalButtonBrush = Brush.horizontalGradient(colors = listOf(RosePink, Peach))

private val HabitColorOptions = listOf(
    Color(0xFFE98FA8),
    Color(0xFFF4A58A),
    Color(0xFF81C784),
    Color(0xFF64B5F6),
    Color(0xFFBA68C8)
)

private val DayChipOptions = listOf(
    DayOfWeek.MONDAY to "Sen",
    DayOfWeek.TUESDAY to "Sel",
    DayOfWeek.WEDNESDAY to "Rab",
    DayOfWeek.THURSDAY to "Kam",
    DayOfWeek.FRIDAY to "Jum",
    DayOfWeek.SATURDAY to "Sab",
    DayOfWeek.SUNDAY to "Min"
)

private const val ContentTypeDay = "day"
private const val ContentTypeHabit = "habit"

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
            .background(brush = VerticalHeaderBrush)
    )
}

// ------------------- MAIN SCREEN -------------------

@Composable
fun HabitOverviewScreen(
    viewModel: HabitViewModel = viewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (uiState.currentScreen) {
        HabitScreenType.OVERVIEW ->
            HabitOverviewContent(
                uiState = uiState,
                onSelectDate = viewModel::selectDate,
                onPreviousWeek = viewModel::previousWeek,
                onNextWeek = viewModel::nextWeek,
                onSelectHabit = viewModel::selectHabitForDetail,
                onToggleCheck = { habitId ->
                    viewModel.toggleCheckHabit(habitId, uiState.selectedDate)
                },
                onRetry = viewModel::loadHabits,
                onBackClick = onBackClick
            )

        HabitScreenType.DETAIL ->
            HabitDetailContent(
                uiState = uiState,
                onBackClick = viewModel::navigateBackToOverview,
                onEditClick = viewModel::openEditForm,
                onDeleteClick = viewModel::deleteHabit,
                onToggleDate = { habitId, date ->
                    viewModel.toggleCheckHabit(habitId, date)
                }
            )

        HabitScreenType.FORM_ADD,
        HabitScreenType.FORM_EDIT ->
            HabitFormContent(
                uiState = uiState,
                onBackClick = viewModel::navigateBackToOverview,
                onSaveClick = viewModel::saveHabit
            )
    }
}

// ------------------- 1. OVERVIEW SCREEN -------------------

@Composable
private fun HabitOverviewContent(
    uiState: HabitUiState,
    onSelectDate: (LocalDate) -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onSelectHabit: (HabitItem) -> Unit,
    onToggleCheck: (String) -> Unit,
    onRetry: () -> Unit,
    onBackClick: () -> Unit
) {
    val progressPercentage = remember(uiState.completedCount, uiState.totalCount) {
        if (uiState.totalCount > 0) {
            (uiState.completedCount.toFloat() / uiState.totalCount.toFloat() * 100).toInt()
        } else {
            0
        }
    }

    val progress = remember(uiState.completedCount, uiState.totalCount) {
        if (uiState.totalCount > 0) {
            uiState.completedCount.toFloat() / uiState.totalCount.toFloat()
        } else {
            0f
        }
    }

    val selectedDateFormatted = remember(uiState.selectedDate) {
        val formatter = DateTimeFormatter.ofPattern("EEEE, d MMM", Locale.forLanguageTag("id-ID"))
        uiState.selectedDate.format(formatter)
    }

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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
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
                                tint = RosePink,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Habit Tracker",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 14.sp
                            )

                            Text(
                                text = if (uiState.selectedDate == LocalDate.now()) "Target Hari Ini" else "Target Harian",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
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

            // NAVIGASI MINGGUAN
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = uiState.weekRangeLabel,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlum
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(role = Role.Button, onClick = onPreviousWeek),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Minggu Sebelumnya",
                            tint = RosePink,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(role = Role.Button, onClick = onNextWeek),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Minggu Berikutnya",
                            tint = RosePink,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = uiState.weekDays,
                    key = { it.date.toString() },
                    contentType = { ContentTypeDay }
                ) { day ->
                    DaySelectorCard(
                        day = day,
                        isSelected = uiState.selectedDate == day.date,
                        isToday = day.date == LocalDate.now(),
                        onSelectDate = onSelectDate
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // DAFTAR KEBIASAAN SESUAI HARI YANG DIPILIH
            Text(
                text = "Kebiasaan ($selectedDateFormatted)",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPlum,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.errorMessage != null && uiState.visibleHabits.isNotEmpty()) {
                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    bottom = 120.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when {
                    uiState.isLoading && uiState.visibleHabits.isEmpty() -> {
                        item(key = "loading_habit") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = RosePink)
                            }
                        }
                    }

                    uiState.errorMessage != null && uiState.visibleHabits.isEmpty() -> {
                        item(key = "error_habit") {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = uiState.errorMessage,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.error,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    TextButton(onClick = onRetry) {
                                        Text(
                                            text = "Coba lagi",
                                            color = RosePink,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    uiState.visibleHabits.isEmpty() -> {
                        item(key = "empty_habit") {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Tidak ada jadwal kebiasaan di hari ini",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DarkPlum
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tekan tombol + di bawah untuk menambah kebiasaan baru.",
                                        fontSize = 12.sp,
                                        color = MutedPink,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        items(
                            items = uiState.visibleHabits,
                            key = { it.id },
                            contentType = { ContentTypeHabit }
                        ) { habit ->
                            HabitItemCard(
                                habit = habit,
                                selectedDate = uiState.selectedDate,
                                onSelectHabit = onSelectHabit,
                                onToggleCheck = onToggleCheck
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DaySelectorCard(
    day: DaySelector,
    isSelected: Boolean,
    isToday: Boolean,
    onSelectDate: (LocalDate) -> Unit
) {
    val bgColor = if (isSelected) DarkPlum else Color.White
    val textColor = if (isSelected) Color.White else DarkPlum
    val subTextColor = if (isSelected) LightPeach else MutedPink

    Card(
        onClick = { onSelectDate(day.date) },
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(16.dp),
        border = if (isToday && !isSelected) BorderStroke(1.5.dp, RosePink) else null,
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 4.dp else 1.dp
        ),
        modifier = Modifier
            .width(52.dp)
            .height(68.dp)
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

@Composable
private fun HabitItemCard(
    habit: HabitItem,
    selectedDate: LocalDate,
    onSelectHabit: (HabitItem) -> Unit,
    onToggleCheck: (String) -> Unit
) {
    val isCompleted = habit.isCompletedOn(selectedDate)
    val streakDays = remember(habit.completedDates) { habit.calculateCurrentStreak() }
    val itemColor = remember(habit.colorInt) { Color(habit.colorInt) }

    val checkBgColor by animateColorAsState(
        targetValue = if (isCompleted) {
            itemColor
        } else {
            itemColor.copy(alpha = 0.35f)
        },
        animationSpec = spring(),
        label = "checkColor"
    )

    Card(
        onClick = { onSelectHabit(habit) },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { onToggleCheck(habit.id) },
                shape = CircleShape,
                color = checkBgColor,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selesai",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.title,
                    fontWeight = FontWeight.Bold,
                    color = if (isCompleted) MutedPink else DarkPlum,
                    fontSize = 15.sp,
                    textDecoration = if (isCompleted) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    }
                )

                Text(
                    text = "${habit.frequencyText} • ${habit.targetText}",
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
                        text = "$streakDays hari",
                        color = DarkPlum,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ------------------- 2. DETAIL SCREEN (KALENDER RATA SENIN-MINGGU) -------------------

@Composable
private fun HabitDetailContent(
    uiState: HabitUiState,
    onBackClick: () -> Unit,
    onEditClick: (HabitItem) -> Unit,
    onDeleteClick: (String) -> Unit,
    onToggleDate: (String, LocalDate) -> Unit
) {
    val habit = uiState.selectedHabit ?: return
    val today = remember { LocalDate.now() }

    val currentStreak = remember(habit.completedDates) { habit.calculateCurrentStreak(today) }
    val longestStreak = remember(habit.completedDates) { habit.calculateLongestStreak() }

    val weeklyStats = remember(habit.completedDates, habit.selectedDays, uiState.currentWeekStart) {
        val weekDates = (0L..6L).map { uiState.currentWeekStart.plusDays(it) }
        val scheduledInWeek = weekDates.filter { habit.isScheduledFor(it) }
        val completedInWeek = scheduledInWeek.count { habit.isCompletedOn(it) }
        val targetWeek = scheduledInWeek.size.coerceAtLeast(1)
        "$completedInWeek/$targetWeek"
    }

    val monthlyPercentage = remember(habit.completedDates, habit.selectedDays, today) {
        val firstDayOfMonth = today.withDayOfMonth(1)
        var scheduledCount = 0
        var completedCount = 0
        var cursor = firstDayOfMonth
        while (!cursor.isAfter(today)) {
            if (habit.isScheduledFor(cursor)) {
                scheduledCount++
                if (habit.isCompletedOn(cursor)) completedCount++
            }
            cursor = cursor.plusDays(1)
        }
        if (scheduledCount > 0) (completedCount * 100) / scheduledCount else 0
    }

    // Grid 28 hari dimulai dari hari Senin 3 minggu lalu agar kolom 1-7 selalu sejajar Sen-Min
    val calendarGridDates = remember(today) {
        val startMonday = today.with(DayOfWeek.MONDAY).minusWeeks(3)
        (0L..27L).map { startMonday.plusDays(it) }
    }

    val habitColor = remember(habit.colorInt) { Color(habit.colorInt) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        HabitHeaderBackground(height = 240.dp)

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
                        bottom = 20.dp
                    )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                            tint = RosePink,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = habit.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${habit.frequencyText} • ${habit.targetText}",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Streak saat ini",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )

                Text(
                    text = "$currentStreak hari",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "Streak terpanjang: $longestStreak hari",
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
                Spacer(modifier = Modifier.height(16.dp))

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = weeklyStats,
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
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$monthlyPercentage%",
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

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Riwayat 4 Minggu",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    )
                    Text(
                        text = "Ketuk kotak untuk ubah status",
                        fontSize = 11.sp,
                        color = MutedPink
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Header Hari (Sen - Min)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DayChipOptions.forEach { (_, shortLabel) ->
                        Text(
                            text = shortLabel,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MutedPink
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    calendarGridDates.chunked(7).forEach { weekDates ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            weekDates.forEach { date ->
                                val isFuture = date.isAfter(today)
                                val isFilled = !isFuture && habit.isCompletedOn(date)
                                val isTodayCell = date == today

                                Surface(
                                    onClick = { onToggleDate(habit.id, date) },
                                    enabled = !isFuture,
                                    shape = RoundedCornerShape(8.dp),
                                    color = when {
                                        isFuture -> LightPeach.copy(alpha = 0.35f)
                                        isFilled -> habitColor
                                        else -> LightPeach
                                    },
                                    border = if (isTodayCell) BorderStroke(1.5.dp, DarkPlum) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = date.dayOfMonth.toString(),
                                            fontSize = 10.sp,
                                            fontWeight = if (isTodayCell) FontWeight.Bold else FontWeight.Medium,
                                            color = when {
                                                isFuture -> MutedPink.copy(alpha = 0.6f)
                                                isFilled -> Color.White
                                                else -> DarkPlum.copy(alpha = 0.7f)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 90.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onEditClick(habit) },
                        enabled = !uiState.isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = RosePink),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "Edit",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { onDeleteClick(habit.id) },
                        enabled = !uiState.isLoading,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, RosePink)
                    ) {
                        Text(
                            text = if (uiState.isLoading) "Menghapus..." else "Hapus",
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
    uiState: HabitUiState,
    onBackClick: () -> Unit,
    onSaveClick: (title: String, target: String, selectedDays: Set<DayOfWeek>, colorInt: Int) -> Unit
) {
    val isEdit = uiState.currentScreen == HabitScreenType.FORM_EDIT
    val habit = uiState.selectedHabit

    var title by remember(habit?.id) {
        mutableStateOf(habit?.title ?: "")
    }

    var target by remember(habit?.id) {
        mutableStateOf(habit?.targetText ?: "")
    }

    var isEveryDay by remember(habit?.id) {
        mutableStateOf(habit == null || habit.selectedDays.size == 7)
    }

    var selectedDays by remember(habit?.id) {
        mutableStateOf(
            if (habit != null && habit.selectedDays.size < 7) {
                habit.selectedDays
            } else {
                setOf(uiState.selectedDate.dayOfWeek)
            }
        )
    }

    var selectedColorIndex by remember(habit?.id) {
        val initialIdx = habit?.let { h ->
            HabitColorOptions.indexOfFirst { it.toArgb() == h.colorInt }.takeIf { it >= 0 }
        } ?: 0
        mutableIntStateOf(initialIdx)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        HabitHeaderBackground(height = 150.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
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
                        bottom = 16.dp
                    ),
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
                        tint = RosePink,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = if (isEdit) "Edit kebiasaan" else "Kebiasaan baru",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // FORM CARD (BISA DI-SCROLL SAAT KEYBOARD MUNCUL)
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
                        .verticalScroll(rememberScrollState())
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
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            unfocusedBorderColor = LightPeach,
                            focusedBorderColor = RosePink
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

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
                                text = "Contoh: 8 gelas per hari",
                                color = MutedPink.copy(alpha = 0.6f)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            unfocusedBorderColor = LightPeach,
                            focusedBorderColor = RosePink
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Jadwal Hari",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { isEveryDay = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isEveryDay) RosePink else LightPeach.copy(alpha = 0.4f)
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Text(
                                text = "Setiap hari",
                                color = if (isEveryDay) Color.White else DarkPlum,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = { isEveryDay = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isEveryDay) RosePink else LightPeach.copy(alpha = 0.4f)
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Text(
                                text = "Hari tertentu",
                                color = if (!isEveryDay) Color.White else DarkPlum,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (!isEveryDay) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DayChipOptions.forEach { (dayOfWeek, shortLabel) ->
                                val active = dayOfWeek in selectedDays
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(if (active) DarkPlum else LightPeach.copy(alpha = 0.5f))
                                        .clickable {
                                            selectedDays = if (active && selectedDays.size > 1) {
                                                selectedDays - dayOfWeek
                                            } else {
                                                selectedDays + dayOfWeek
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = shortLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else DarkPlum
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Warna kebiasaan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        HabitColorOptions.forEachIndexed { index, color ->
                            val isSelected = selectedColorIndex == index

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { selectedColorIndex = index }
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(2.5.dp, DarkPlum, CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // PESAN ERROR JIKA GAGAL SIMPAN
            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            // SAVE BUTTON
            Button(
                onClick = {
                    if (title.isNotBlank() && !uiState.isLoading) {
                        val finalDays = if (isEveryDay) DayOfWeek.entries.toSet() else selectedDays
                        onSaveClick(
                            title,
                            target.ifBlank { "1 kali" },
                            finalDays,
                            HabitColorOptions[selectedColorIndex].toArgb()
                        )
                    }
                },
                enabled = title.isNotBlank() && !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 100.dp)
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(HorizontalButtonBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (uiState.isLoading) "Menyimpan..." else "Simpan kebiasaan",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}