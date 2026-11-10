package com.example.kostliv.feature.dompetku.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.feature.dompetku.components.DompetKuHeaderContainer
import com.example.kostliv.feature.dompetku.components.DompetKuTopNavRow
import com.example.kostliv.feature.dompetku.components.ReceiptPreviewBox
import com.example.kostliv.feature.dompetku.model.Transaction
import com.example.kostliv.feature.dompetku.model.TransactionType
import com.example.kostliv.feature.dompetku.theme.DompetKuColors
import com.example.kostliv.feature.dompetku.theme.formatRupiah

@Composable
fun TransactionDetailScreen(
    transaction: Transaction?,
    onBackClick: () -> Unit,
    onEditClick: (String) -> Unit,
    onDeleteConfirm: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (transaction == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(DompetKuColors.BackgroundWarm),
            contentAlignment = Alignment.Center
        ) {
            Text("Transaksi tidak ditemukan", color = DompetKuColors.TextSecondary)
        }
        return
    }

    val isExpense = transaction.type == TransactionType.EXPENSE

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Hapus Transaksi?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DompetKuColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "Apakah kamu yakin ingin menghapus transaksi \"${transaction.title}\" sebesar ${formatRupiah(transaction.amount)}? Saldo dan ringkasan akan diperbarui.",
                    fontSize = 14.sp,
                    color = DompetKuColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirm(transaction.id)
                    }
                ) {
                    Text(
                        text = "Hapus",
                        color = DompetKuColors.ExpenseHighlightRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(
                        text = "Batal",
                        color = DompetKuColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DompetKuColors.BackgroundWarm)
    ) {
        // Scrollable Content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // HEADER GRADIENT (Screenshot 2)
            DompetKuHeaderContainer(bottomCornerRadius = 32.dp) {
                DompetKuTopNavRow(
                    title = "Detail Transaksi",
                    onBackClick = onBackClick,
                    useSolidCircleBack = true
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "${transaction.type.label} · ${transaction.category.shortName}",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = formatRupiah(
                        amount = transaction.amount,
                        withSign = true,
                        isExpense = isExpense
                    ),
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(18.dp))

            // INFO CARD (Kategori, Tanggal, Catatan)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    DetailInfoRow(
                        label = "Kategori",
                        value = transaction.category.displayName
                    )
                    HorizontalDivider(color = DompetKuColors.DividerColor, thickness = 1.dp)
                    DetailInfoRow(
                        label = "Tanggal",
                        value = transaction.fullDateFormatted
                    )
                    HorizontalDivider(color = DompetKuColors.DividerColor, thickness = 1.dp)
                    DetailInfoRow(
                        label = "Catatan",
                        value = transaction.displayNotes
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // FOTO STRUK SECTION
            Text(
                text = "Foto struk",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = DompetKuColors.TextPrimary,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            ReceiptPreviewBox(
                transaction = transaction,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        // BOTTOM ACTION BUTTONS (Edit & Hapus)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Edit Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .shadow(3.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(DompetKuColors.PrimaryButtonGradient)
                    .clickable { onEditClick(transaction.id) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Edit",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Hapus Button
            Surface(
                onClick = { showDeleteDialog = true },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                color = DompetKuColors.DeleteButtonBg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Hapus",
                        color = DompetKuColors.DeleteButtonText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = DompetKuColors.TextSecondary,
            modifier = Modifier.weight(0.38f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = DompetKuColors.TextPrimary,
            textAlign = TextAlign.Start,
            modifier = Modifier.weight(0.62f)
        )
    }
}
