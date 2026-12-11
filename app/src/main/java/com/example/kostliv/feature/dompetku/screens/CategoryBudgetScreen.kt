package com.example.kostliv.feature.dompetku.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.feature.dompetku.components.CategoryPastelIconBadge
import com.example.kostliv.feature.dompetku.components.DompetKuHeaderContainer
import com.example.kostliv.feature.dompetku.components.DompetKuPrimaryButton
import com.example.kostliv.feature.dompetku.components.DompetKuTopNavRow
import com.example.kostliv.feature.dompetku.model.TransactionCategory
import com.example.kostliv.feature.dompetku.theme.DompetKuColors
import com.example.kostliv.feature.dompetku.theme.ThousandSeparatorTransformation
import com.example.kostliv.feature.dompetku.theme.formatRupiah

@Composable
fun CategoryBudgetScreen(
    initialCategory: TransactionCategory,
    getCategoryLimit: (TransactionCategory) -> Long,
    getCategoryUsed: (TransactionCategory) -> Long,
    onBackClick: () -> Unit,
    onSaveBudget: (TransactionCategory, Long) -> Unit,
    onDeleteBudget: ((TransactionCategory) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember(initialCategory) {
        mutableStateOf(initialCategory)
    }

    val existingLimitForSelected = getCategoryLimit(selectedCategory)

    var rawLimitText by remember(selectedCategory, existingLimitForSelected) {
        mutableStateOf(if (existingLimitForSelected > 0L) existingLimitForSelected.toString() else "")
    }

    var showCategoryDropdown by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val thousandTransformation = remember { ThousandSeparatorTransformation() }
    val usedAmount = getCategoryUsed(selectedCategory)
    val parsedLimit = rawLimitText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val budgetableCategories = remember { TransactionCategory.budgetableCategories() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DompetKuColors.BackgroundWarm)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // HEADER (Screenshot 6)
            DompetKuHeaderContainer(bottomCornerRadius = 28.dp) {
                DompetKuTopNavRow(
                    title = "Anggaran kategori",
                    onBackClick = onBackClick,
                    useSolidCircleBack = false
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // MAIN WHITE CARD (Screenshot 6)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(480.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 22.dp)
                ) {
                    // 1. KATEGORI DROPDOWN
                    Text(
                        text = "Kategori",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = DompetKuColors.TextSecondary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, DompetKuColors.FieldBorder, RoundedCornerShape(14.dp))
                                .clickable { showCategoryDropdown = true }
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedCategory.displayName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DompetKuColors.TextPrimary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = "Pilih kategori",
                                tint = DompetKuColors.TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showCategoryDropdown,
                            onDismissRequest = { showCategoryDropdown = false },
                            modifier = Modifier
                                .background(Color.White)
                                .width(260.dp)
                        ) {
                            budgetableCategories.forEach { category ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CategoryPastelIconBadge(
                                                category = category,
                                                modifier = Modifier.size(32.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = category.displayName,
                                                fontSize = 13.sp,
                                                fontWeight = if (category == selectedCategory) FontWeight.Bold else FontWeight.Normal,
                                                color = DompetKuColors.TextPrimary
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedCategory = category
                                        val existingLim = getCategoryLimit(category)
                                        rawLimitText = if (existingLim > 0L) existingLim.toString() else ""
                                        errorMessage = null
                                        showCategoryDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 2. BATAS ANGGARAN INPUT (Single text layer with ThousandSeparatorTransformation)
                    Text(
                        text = "Batas anggaran",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = DompetKuColors.TextSecondary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, DompetKuColors.FieldBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        BasicTextField(
                            value = rawLimitText,
                            onValueChange = { input ->
                                val digits = input.filter { it.isDigit() }.trimStart('0').take(11)
                                rawLimitText = digits
                                errorMessage = null
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            visualTransformation = thousandTransformation,
                            singleLine = true,
                            cursorBrush = SolidColor(DompetKuColors.ActiveChipPink),
                            textStyle = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DompetKuColors.TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { innerTextField ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Rp",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DompetKuColors.TextPrimary
                                    )
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (rawLimitText.isEmpty()) {
                                            Text(
                                                text = "0",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DompetKuColors.TextMuted
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 3. USAGE STATUS INFO BOX (Screenshot 6: "✓ Sudah terpakai Rp120.000 bulan ini")
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DompetKuColors.SoftPinkCard,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = DompetKuColors.DeleteButtonText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Sudah terpakai ${formatRupiah(usedAmount)} bulan ini",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DompetKuColors.DeleteButtonText
                            )
                        }
                    }

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = errorMessage!!,
                            color = DompetKuColors.ExpenseHighlightRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // BOTTOM SUBMIT BUTTONS ("Hapus anggaran" bila sudah ada & "Simpan anggaran")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (existingLimitForSelected > 0L && onDeleteBudget != null) {
                Surface(
                    onClick = { onDeleteBudget(selectedCategory) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = DompetKuColors.DeleteButtonBg
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Hapus anggaran kategori",
                            color = DompetKuColors.DeleteButtonText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            DompetKuPrimaryButton(
                text = "Simpan anggaran",
                onClick = {
                    if (parsedLimit <= 0L) {
                        errorMessage = "Batas anggaran harus lebih dari Rp0."
                        return@DompetKuPrimaryButton
                    }
                    onSaveBudget(selectedCategory, parsedLimit)
                }
            )
        }
    }
}
