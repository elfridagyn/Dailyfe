package com.example.kostliv.feature.dompetku.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.LocalLaundryService
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kostliv.feature.dompetku.model.Transaction
import com.example.kostliv.feature.dompetku.model.TransactionCategory
import com.example.kostliv.feature.dompetku.model.TransactionFilter
import com.example.kostliv.feature.dompetku.model.TransactionType
import com.example.kostliv.feature.dompetku.model.monthNameFull
import com.example.kostliv.feature.dompetku.model.monthNameShort
import com.example.kostliv.feature.dompetku.theme.DompetKuColors
import com.example.kostliv.feature.dompetku.theme.formatRupiah
import java.util.Calendar

@Composable
fun DompetKuHeaderContainer(
    modifier: Modifier = Modifier,
    bottomCornerRadius: Dp = 32.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    bottomStart = bottomCornerRadius,
                    bottomEnd = bottomCornerRadius
                )
            )
            .background(DompetKuColors.HeaderGradient)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        content = content
    )
}

@Composable
fun DompetKuTopNavRow(
    title: String,
    onBackClick: () -> Unit,
    useSolidCircleBack: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onBackClick,
            modifier = Modifier.size(38.dp),
            shape = if (useSolidCircleBack) CircleShape else RoundedCornerShape(12.dp),
            color = if (useSolidCircleBack) Color.White else Color.White.copy(alpha = 0.24f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                    contentDescription = "Kembali",
                    tint = if (useSolidCircleBack) DompetKuColors.HeaderPink else Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = title,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DompetKuProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 7.dp,
    fillColor: Color = DompetKuColors.ActiveChipPink,
    trackColor: Color = DompetKuColors.ProgressTrack
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped.coerceAtLeast(0.04f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(fillColor)
            )
        }
    }
}

@Composable
fun DompetKuFilterRow(
    filters: List<TransactionFilter>,
    selectedFilter: TransactionFilter,
    onFilterSelected: (TransactionFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        items(filters) { filter ->
            val isSelected = filter == selectedFilter
            Surface(
                onClick = { onFilterSelected(filter) },
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) DompetKuColors.ActiveChipPink else Color.White,
                shadowElevation = if (isSelected) 2.dp else 1.dp,
                modifier = Modifier.height(38.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = filter.label,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else DompetKuColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionArrowIconBadge(
    type: TransactionType,
    modifier: Modifier = Modifier
) {
    val isIncome = type == TransactionType.INCOME
    val bgColor = if (isIncome) DompetKuColors.IncomeIconBg else DompetKuColors.ExpenseIconBg
    val tintColor = if (isIncome) DompetKuColors.IncomeGreen else DompetKuColors.ActiveChipPink

    Box(
        modifier = modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.ArrowDownward,
            contentDescription = type.label,
            tint = tintColor,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun CategoryPastelIconBadge(
    category: TransactionCategory,
    titleHint: String = "",
    modifier: Modifier = Modifier
) {
    val (bgColor, tintColor, icon) = when {
        titleHint.contains("sayur", ignoreCase = true) -> Triple(
            DompetKuColors.CatLaundryBg,
            DompetKuColors.CatLaundryTint,
            Icons.Outlined.Eco
        )
        category == TransactionCategory.MAKANAN -> Triple(
            DompetKuColors.CatFoodBg,
            DompetKuColors.CatFoodTint,
            Icons.Outlined.LocalCafe
        )
        category == TransactionCategory.TRANSPORTASI -> Triple(
            DompetKuColors.CatTransportBg,
            DompetKuColors.CatTransportTint,
            Icons.Outlined.DirectionsBus
        )
        category == TransactionCategory.KEBUTUHAN_KOS -> Triple(
            DompetKuColors.CatKosBg,
            DompetKuColors.CatKosTint,
            Icons.Outlined.Home
        )
        category == TransactionCategory.HIBURAN -> Triple(
            DompetKuColors.CatHiburanBg,
            DompetKuColors.CatHiburanTint,
            Icons.Outlined.SentimentSatisfied
        )
        category == TransactionCategory.LAUNDRY -> Triple(
            DompetKuColors.CatLaundryBg,
            DompetKuColors.CatLaundryTint,
            Icons.Outlined.LocalLaundryService
        )
        category.type == TransactionType.INCOME -> Triple(
            DompetKuColors.IncomeIconBg,
            DompetKuColors.IncomeGreen,
            Icons.Outlined.Payments
        )
        else -> Triple(
            DompetKuColors.CatOtherBg,
            DompetKuColors.CatOtherTint,
            Icons.Outlined.MoreHoriz
        )
    }

    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = category.displayName,
            tint = tintColor,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
fun DompetKuPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(elevation = if (enabled) 4.dp else 0.dp, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = DompetKuColors.PrimaryButtonGradient,
                alpha = if (enabled) 1f else 0.5f
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DompetKuOutlineCardButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = DompetKuColors.ActiveChipPink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ReceiptPreviewBox(
    transaction: Transaction,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (transaction.receiptUri != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AsyncImage(
                        model = transaction.receiptUri,
                        contentDescription = "Foto struk transaksi",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop
                    )
                    if (!transaction.receiptFileName.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = transaction.receiptFileName,
                            fontSize = 12.sp,
                            color = DompetKuColors.TextSecondary
                        )
                    }
                }
            } else {
                // Styled receipt paper matching Screenshot 2
                Column(
                    modifier = Modifier
                        .width(190.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFAF3EE))
                        .border(1.dp, Color(0xFFF0E4DC), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    val storeTitle = when (transaction.category) {
                        TransactionCategory.MAKANAN -> "WARTEG SARI"
                        TransactionCategory.LAUNDRY -> "LAUNDRY BERSIH"
                        TransactionCategory.TRANSPORTASI -> "TRANSPOR KAMPUS"
                        TransactionCategory.KEBUTUHAN_KOS -> "MINIMARKET KOS"
                        else -> "STRUK TRANSAKSI"
                    }
                    Text(
                        text = storeTitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DompetKuColors.TextPrimary,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "%02d %s %d".format(
                            transaction.day,
                            transaction.shortDateFormatted.split(" ").last().uppercase(),
                            transaction.year
                        ),
                        fontSize = 10.sp,
                        color = DompetKuColors.TextSecondary,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = transaction.notes.ifBlank { transaction.title }.take(12),
                            fontSize = 10.sp,
                            color = DompetKuColors.TextSecondary,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatRupiah(transaction.amount).removePrefix("Rp"),
                            fontSize = 10.sp,
                            color = DompetKuColors.TextSecondary,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = Color(0xFFE2D4CA), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "TOTAL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DompetKuColors.TextPrimary,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = formatRupiah(transaction.amount).removePrefix("Rp"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DompetKuColors.TextPrimary,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthYearSelectorDialog(
    selectedMonth: Int,
    selectedYear: Int,
    onDismiss: () -> Unit,
    onSelect: (Int, Int) -> Unit
) {
    var currentYear by remember { mutableIntStateOf(selectedYear) }
    var currentMonth by remember { mutableIntStateOf(selectedMonth) }
    val monthRows = listOf(
        listOf(1, 2, 3),
        listOf(4, 5, 6),
        listOf(7, 8, 9),
        listOf(10, 11, 12)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = DompetKuColors.ActiveChipPink
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pilih Bulan",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = DompetKuColors.TextPrimary
                    )
                }

                // Year selector (< 2026 >)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { currentYear -= 1 },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                            contentDescription = "Tahun sebelumnya",
                            tint = DompetKuColors.TextPrimary
                        )
                    }
                    Text(
                        text = currentYear.toString(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DompetKuColors.ActiveChipPink,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    IconButton(
                        onClick = { currentYear += 1 },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Tahun berikutnya",
                            tint = DompetKuColors.TextPrimary
                        )
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                monthRows.forEach { rowMonths ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowMonths.forEach { m ->
                            val isSelected = m == currentMonth && currentYear == selectedYear
                            val isActiveChoice = m == currentMonth
                            Surface(
                                onClick = {
                                    currentMonth = m
                                    onSelect(m, currentYear)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isActiveChoice) DompetKuColors.ActiveChipPink else DompetKuColors.BackgroundWarm,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = monthNameShort(m),
                                        fontSize = 13.sp,
                                        fontWeight = if (isActiveChoice || isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isActiveChoice) Color.White else DompetKuColors.TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = DompetKuColors.ActiveChipPink, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun RealCalendarDatePickerDialog(
    initialDay: Int,
    initialMonth: Int,
    initialYear: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int, Int) -> Unit,
    titleText: String? = "Pilih Tanggal Transaksi"
) {
    var displayedMonth by remember { mutableIntStateOf(initialMonth.coerceIn(1, 12)) }
    var displayedYear by remember { mutableIntStateOf(initialYear) }
    var selectedDay by remember { mutableIntStateOf(initialDay.coerceAtLeast(1)) }

    // Calculate real calendar properties for displayedMonth & displayedYear using java.util.Calendar
    val (daysInMonth, firstDayWeekOffset) = remember(displayedMonth, displayedYear) {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, displayedYear)
        cal.set(Calendar.MONTH, displayedMonth - 1)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        // Calendar.SUNDAY = 1 .. Calendar.SATURDAY = 7 -> convert to 0..6 (Min..Sab)
        val offset = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
        Pair(maxDays, offset)
    }

    val clampedSelectedDay = selectedDay.coerceIn(1, daysInMonth)
    val dayNames = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (titleText != null) {
                    Text(
                        text = titleText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DompetKuColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
                // Month & Year Navigation Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DompetKuColors.BackgroundWarm)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (displayedMonth == 1) {
                                displayedMonth = 12
                                displayedYear -= 1
                            } else {
                                displayedMonth -= 1
                            }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                            contentDescription = "Bulan sebelumnya",
                            tint = DompetKuColors.TextPrimary
                        )
                    }

                    Text(
                        text = "${monthNameFull(displayedMonth)} $displayedYear",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DompetKuColors.ActiveChipPink
                    )

                    IconButton(
                        onClick = {
                            if (displayedMonth == 12) {
                                displayedMonth = 1
                                displayedYear += 1
                            } else {
                                displayedMonth += 1
                            }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Bulan berikutnya",
                            tint = DompetKuColors.TextPrimary
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Day of week header row (Min..Sab)
                Row(modifier = Modifier.fillMaxWidth()) {
                    dayNames.forEach { dayLabel ->
                        Text(
                            text = dayLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DompetKuColors.TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Real Calendar Grid
                val totalCells = firstDayWeekOffset + daysInMonth
                val rows = (totalCells + 6) / 7

                for (row in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNumber = cellIndex - firstDayWeekOffset + 1

                            if (dayNumber in 1..daysInMonth) {
                                val isSelected = dayNumber == clampedSelectedDay
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) DompetKuColors.ActiveChipPink else Color.Transparent
                                        )
                                        .clickable { selectedDay = dayNumber },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNumber.toString(),
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else DompetKuColors.TextPrimary
                                    )
                                }
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(clampedSelectedDay, displayedMonth, displayedYear)
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = DompetKuColors.ActiveChipPink,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Pilih",
                    color = DompetKuColors.ActiveChipPink,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = DompetKuColors.TextSecondary)
            }
        }
    )
}
