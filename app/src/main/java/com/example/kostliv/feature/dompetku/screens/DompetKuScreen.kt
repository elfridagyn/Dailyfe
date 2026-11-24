package com.example.kostliv.feature.dompetku.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.feature.dompetku.components.CategoryPastelIconBadge
import com.example.kostliv.feature.dompetku.components.DompetKuFilterRow
import com.example.kostliv.feature.dompetku.components.DompetKuHeaderContainer
import com.example.kostliv.feature.dompetku.components.DompetKuProgressBar
import com.example.kostliv.feature.dompetku.components.MonthYearSelectorDialog
import com.example.kostliv.feature.dompetku.components.TransactionArrowIconBadge
import com.example.kostliv.feature.dompetku.model.Transaction
import com.example.kostliv.feature.dompetku.model.TransactionFilter
import com.example.kostliv.feature.dompetku.model.TransactionType
import com.example.kostliv.feature.dompetku.theme.DompetKuColors
import com.example.kostliv.feature.dompetku.theme.formatRupiah
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuUiState

@Composable
fun DompetKuScreen(
    uiState: DompetKuUiState,
    onSelectFilter: (TransactionFilter) -> Unit,
    onSelectMonthYear: (Int, Int) -> Unit,
    onTransactionClick: (String) -> Unit,
    onOpenMonthlyBudget: () -> Unit,
    onOpenAddExpense: () -> Unit,
    onOpenAddIncome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMonthDialog by remember { mutableStateOf(false) }
    val isCategoryFiltered = uiState.selectedFilter != TransactionFilter.ALL

    if (showMonthDialog) {
        MonthYearSelectorDialog(
            selectedMonth = uiState.selectedMonth,
            selectedYear = uiState.selectedYear,
            onDismiss = { showMonthDialog = false },
            onSelect = onSelectMonthYear
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DompetKuColors.BackgroundWarm),
        contentPadding = PaddingValues(bottom = 110.dp)
    ) {
        // 1. HEADER SECTION
        item {
            if (!isCategoryFiltered) {
                // Full Dashboard Header (Screenshot 1)
                DompetKuHeaderContainer(bottomCornerRadius = 32.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DompetKu",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            onClick = onOpenAddIncome,
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "+ Pemasukan",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Clickable Month Subtitle
                    Row(
                        modifier = Modifier.clickable { showMonthDialog = true },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Saldo ${uiState.activeMonthYearLabel}",
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Pilih bulan",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Main Balance
                    Text(
                        text = formatRupiah(uiState.balance, withSign = uiState.balance < 0, isExpense = uiState.balance < 0),
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Two White Summary Pills (Pemasukan & Pengeluaran)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onOpenAddIncome,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Pemasukan",
                                    fontSize = 10.sp,
                                    color = DompetKuColors.TextSecondary
                                )
                                Text(
                                    text = formatRupiah(uiState.totalIncome, withSign = true, isExpense = false),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DompetKuColors.IncomeGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenAddExpense,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Pengeluaran",
                                    fontSize = 10.sp,
                                    color = DompetKuColors.TextSecondary
                                )
                                Text(
                                    text = formatRupiah(uiState.totalExpense, withSign = true, isExpense = true),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DompetKuColors.ExpenseHighlightRed,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                }
            } else {
                // Compact Header for Category Filter View (Screenshot 7)
                DompetKuHeaderContainer(bottomCornerRadius = 28.dp) {
                    Text(
                        text = "DompetKu",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.clickable { showMonthDialog = true },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.activeMonthYearLabel,
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Pilih bulan",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }

        // 2. SUMMARY CARD (Budget Card in All mode OR Category Summary Card in Filtered mode)
        item {
            Spacer(modifier = Modifier.height(14.dp))
            if (!isCategoryFiltered) {
                // Card "Anggaran Bulan Ini" (Screenshot 1)
                Card(
                    onClick = onOpenMonthlyBudget,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Anggaran Bulan Ini",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DompetKuColors.TextPrimary
                            )
                            Text(
                                text = "${uiState.budgetUsedPercent}% terpakai",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = DompetKuColors.TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        DompetKuProgressBar(
                            progress = uiState.budgetProgressFraction,
                            height = 7.dp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = if (uiState.totalBudgetLimit > 0L) {
                                "Terpakai ${formatRupiah(uiState.totalBudgetUsed)} dari ${formatRupiah(uiState.totalBudgetLimit)} · Tersisa ${formatRupiah(uiState.totalBudgetRemaining)}"
                            } else {
                                "Anggaran belum diatur · Sisa saldo ${formatRupiah(uiState.totalBudgetRemaining)}"
                            },
                            fontSize = 12.sp,
                            color = DompetKuColors.TextSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            onClick = onOpenMonthlyBudget,
                            shape = RoundedCornerShape(12.dp),
                            color = DompetKuColors.SoftPinkCard,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (uiState.totalBudgetLimit > 0L) {
                                        "Atur anggaran"
                                    } else {
                                        "Atur anggaran sekarang"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DompetKuColors.ActiveChipPink
                                )
                                Text(
                                    text = ">",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DompetKuColors.ActiveChipPink
                                )
                            }
                        }
                    }
                }
            } else {
                // Filtered Category Summary Card (Screenshot 7: "Pengeluaran makanan Rp120.000")
                val categoryTitle = when (uiState.selectedFilter) {
                    TransactionFilter.FOOD -> "Pengeluaran makanan"
                    TransactionFilter.TRANSPORT -> "Pengeluaran transportasi"
                    TransactionFilter.OTHER -> "Pengeluaran lainnya"
                    TransactionFilter.ALL -> "Total pengeluaran"
                }
                Card(
                    onClick = onOpenMonthlyBudget,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = DompetKuColors.SoftPeachCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        Text(
                            text = categoryTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = DompetKuColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = formatRupiah(uiState.filteredCategoryExpenseTotal),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DompetKuColors.TextPrimary
                        )
                    }
                }
            }
        }

        // 3. FILTER CHIPS ROW
        item {
            Spacer(modifier = Modifier.height(14.dp))
            DompetKuFilterRow(
                filters = TransactionFilter.entries,
                selectedFilter = uiState.selectedFilter,
                onFilterSelected = onSelectFilter
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        // 4. TRANSACTION LIST
        if (uiState.filteredTransactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada transaksi pada filter ini.",
                            fontSize = 13.sp,
                            color = DompetKuColors.TextSecondary
                        )
                    }
                }
            }
        } else if (!isCategoryFiltered) {
            // Grouped White Card Container (Screenshot 1 style)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        uiState.filteredTransactions.forEachIndexed { index, tx ->
                            DashboardTransactionRow(
                                transaction = tx,
                                onClick = { onTransactionClick(tx.id) }
                            )
                            if (index < uiState.filteredTransactions.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                    color = DompetKuColors.DividerColor,
                                    thickness = 1.dp
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Separate Rounded Cards per Item (Screenshot 7 style)
            items(
                items = uiState.filteredTransactions,
                key = { it.id }
            ) { tx ->
                FilteredCategoryTransactionCard(
                    transaction = tx,
                    onClick = { onTransactionClick(tx.id) },
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun DashboardTransactionRow(
    transaction: Transaction,
    onClick: () -> Unit
) {
    val isExpense = transaction.type == TransactionType.EXPENSE
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TransactionArrowIconBadge(type = transaction.type)

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DompetKuColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${transaction.category.shortName} · ${transaction.shortDateFormatted}",
                fontSize = 11.sp,
                color = DompetKuColors.TextSecondary
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = formatRupiah(
                amount = transaction.amount,
                withSign = true,
                isExpense = isExpense
            ),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (isExpense) DompetKuColors.ExpenseAmountText else DompetKuColors.IncomeGreen
        )
    }
}

@Composable
private fun FilteredCategoryTransactionCard(
    transaction: Transaction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isExpense = transaction.type == TransactionType.EXPENSE
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryPastelIconBadge(
                category = transaction.category,
                titleHint = transaction.title
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DompetKuColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${transaction.shortDateFormatted} · ${transaction.category.shortName}",
                    fontSize = 11.sp,
                    color = DompetKuColors.TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = formatRupiah(
                    amount = transaction.amount,
                    withSign = true,
                    isExpense = isExpense
                ),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isExpense) DompetKuColors.ExpenseHighlightRed else DompetKuColors.IncomeGreen
            )
        }
    }
}
