package com.example.kostliv.feature.dompetku.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout. offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.feature.dompetku.components.CategoryPastelIconBadge
import com.example.kostliv.feature.dompetku.components.DompetKuHeaderContainer
import com.example.kostliv.feature.dompetku.components.DompetKuOutlineCardButton
import com.example.kostliv.feature.dompetku.components.DompetKuPrimaryButton
import com.example.kostliv.feature.dompetku.components.DompetKuProgressBar
import com.example.kostliv.feature.dompetku.components.DompetKuTopNavRow
import com.example.kostliv.feature.dompetku.components.MonthYearSelectorDialog
import com.example.kostliv.feature.dompetku.model.CategoryBudgetProgress
import com.example.kostliv.feature.dompetku.model.TransactionCategory
import com.example.kostliv.feature.dompetku.theme.DompetKuColors
import com.example.kostliv.feature.dompetku.theme.formatRupiah
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuUiState

@Composable
fun MonthlyBudgetScreen(
    uiState: DompetKuUiState,
    onBackClick: () -> Unit,
    onSelectMonthYear: (Int, Int) -> Unit,
    onOpenCategoryBudget: (TransactionCategory) -> Unit,
    onSaveBudgetConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMonthDialog by remember { mutableStateOf(false) }

    if (showMonthDialog) {
        MonthYearSelectorDialog(
            selectedMonth = uiState.selectedMonth,
            selectedYear = uiState.selectedYear,
            onDismiss = { showMonthDialog = false },
            onSelect = onSelectMonthYear
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DompetKuColors.BackgroundWarm)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // HEADER + OVERLAPPING MONTH PILL (Screenshot 5)
            Box(modifier = Modifier.fillMaxWidth()) {
                DompetKuHeaderContainer(bottomCornerRadius = 28.dp) {
                    DompetKuTopNavRow(
                        title = "Anggaran bulanan",
                        onBackClick = onBackClick,
                        useSolidCircleBack = false
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                }

                // Month Pill ("November 2026")
                Surface(
                    onClick = { showMonthDialog = true },
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 20.dp)
                        .offset(y = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.activeMonthYearLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DompetKuColors.DeleteButtonText
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Pilih bulan",
                            tint = DompetKuColors.DeleteButtonText,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // TOTAL ANGGARAN SUMMARY CARD (Soft Pink)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = DompetKuColors.SoftPinkCard),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Text(
                        text = "Total anggaran",
                        fontSize = 12.sp,
                        color = DompetKuColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = formatRupiah(uiState.totalBudgetLimit),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DompetKuColors.TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (uiState.totalBudgetLimit > 0L) {
                            "Sisa ${formatRupiah(uiState.totalBudgetRemaining)} · Terpakai ${uiState.budgetUsedPercent}%"
                        } else {
                            "Anggaran belum diatur · Sisa saldo ${formatRupiah(uiState.totalBudgetRemaining)}"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DompetKuColors.TextRoseAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!uiState.errorMessage.isNullOrBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = DompetKuColors.DeleteButtonBg)
                ) {
                    Text(
                        text = uiState.errorMessage,
                        fontSize = 12.sp,
                        color = DompetKuColors.DeleteButtonText,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            // CATEGORY BUDGET CARDS LIST
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.categoryBudgetProgressList.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Belum ada anggaran kategori",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DompetKuColors.TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tekan 'Tambah / edit anggaran' di bawah untuk mengatur batas anggaranmu.",
                                fontSize = 12.sp,
                                color = DompetKuColors.TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    uiState.categoryBudgetProgressList.forEach { item ->
                        CategoryBudgetItemCard(
                            item = item,
                            onClick = { onOpenCategoryBudget(item.budget.category) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // BOTTOM BUTTONS ("Tambah / edit anggaran" & "Simpan anggaran")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DompetKuOutlineCardButton(
                text = "Tambah / edit anggaran",
                onClick = { onOpenCategoryBudget(TransactionCategory.MAKANAN) }
            )

            DompetKuPrimaryButton(
                text = "Simpan anggaran",
                onClick = onSaveBudgetConfirm
            )
        }
    }
}

@Composable
private fun CategoryBudgetItemCard(
    item: CategoryBudgetProgress,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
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
            CategoryPastelIconBadge(category = item.budget.category)

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.budget.budgetTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DompetKuColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "${formatRupiah(item.usedAmount)} / ${formatRupiah(item.budget.limit)}",
                    fontSize = 11.sp,
                    color = DompetKuColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                DompetKuProgressBar(
                    progress = item.progressFraction,
                    height = 6.dp
                )
            }
        }
    }
}
