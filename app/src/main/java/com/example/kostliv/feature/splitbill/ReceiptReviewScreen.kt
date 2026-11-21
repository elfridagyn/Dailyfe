
package com.example.kostliv.feature.splitbill

import android.net.Uri
import kotlinx.serialization.Serializable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

private val ReviewBackground = Color(0xFFFFF3F0)
private val ReviewRose = Color(0xFFE48AA8)
private val ReviewPeach = Color(0xFFF4AA8A)
private val ReviewDark = Color(0xFF493B45)
private val ReviewMuted = Color(0xFF8E8289)
private val ReviewMagenta = Color(0xFF9B4B63)

private val SummaryBg = Color(0xFFFBE1E8)
private val SummaryLabel = Color(0xFF6B6178)
private val SummaryValue = Color(0xFF2B2438)
private val SummaryRed = Color(0xFFFF4D5E)
private val SummaryBlue = Color(0xFF2F5BEA)
private val SummaryDivider = Color(0xFFE9DDF3)

private val ConfirmStart = Color(0xFFDC7A9C)
private val ConfirmEnd = Color(0xFFF0A88C)

/**
 * price = harga satuan (per 1 item).
 * Total baris = price * quantity.
 */
@Serializable
data class ReceiptReviewItem(
    val id: Int,
    val name: String,
    val quantity: Int,
    val price: Long
)

data class ReceiptReviewData(
    val title: String,
    val date: String,
    val items: List<ReceiptReviewItem>,
    val taxPercent: Int = 0,          // sebelumnya 10
    val taxAmount: Long? = null,      // nominal pajak dari struk (opsional)
    val service: Long = 0,
    val discount: Long = 0,
    val other: Long = 0
) {
    val subtotal: Long get() = items.sumOf { it.price * it.quantity }
    val tax: Long get() = taxAmount ?: (subtotal * taxPercent / 100)
    val total: Long get() = subtotal + tax + service - discount + other
}

private val sampleReceiptReview = ReceiptReviewData(
    title = "Makan Malam Warung Bu Sri",
    date = "1 November 2026",
    items = listOf(
        ReceiptReviewItem(1, "Ayam Goreng Kalasan", 2, 40_000),
        ReceiptReviewItem(2, "Es Teh Manis", 3, 5_000),
        ReceiptReviewItem(3, "Nasi Putih", 3, 6_000)
    )
)

fun formatReceiptRupiah(amount: Long): String {
    val format = NumberFormat.getCurrencyInstance(
        Locale.forLanguageTag("id-ID")
    ).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 0
    }

    val text = format.format(abs(amount)).filterNot {
        it.isWhitespace()
    }

    return if (amount < 0) "-$text" else text
}

@Composable
fun ReceiptReviewScreen(
    receiptUri: Uri?,
    onBackClick: () -> Unit,
    onRescanClick: () -> Unit,
    onEditDetailsClick: () -> Unit,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier,
    data: ReceiptReviewData = sampleReceiptReview
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ReviewBackground)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            // Header dan ringkasan struk
            item {
                ReviewHeader(
                    data = data,
                    onBackClick = onBackClick
                )
            }

            // Tombol scan ulang
            item {
                ScanAgainButton(
                    onClick = onRescanClick,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(top = 13.dp)
                )
            }

            // Judul rincian
            item {
                Text(
                    text = "Rincian Struk",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReviewDark,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(top = 2.dp)
                )
            }

            // Daftar item
            itemsIndexed(
                items = data.items,
                key = { _, item -> item.id }
            ) { index, item ->
                ReceiptItemCard(
                    item = item,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(
                            top = if (index == 0) 16.dp else 14.dp
                        )
                )
            }

            // Ringkasan biaya
            item {
                SummaryCard(
                    data = data,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(top = 16.dp)
                )
            }

            // Tombol ubah rincian
            item {
                EditDetailsButton(
                    onClick = onEditDetailsClick,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(top = 14.dp, bottom = 16.dp)
                )
            }
        }

        // Tombol konfirmasi di bagian bawah
        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 8.dp,
                    bottom = 16.dp
                )
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(ConfirmStart, ConfirmEnd)
                    )
                )
                .clickable(onClick = onConfirmClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Konfirmasi",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun ReviewHeader(
    data: ReceiptReviewData,
    onBackClick: () -> Unit
) {
    val statusTop = WindowInsets.statusBars
        .asPaddingValues()
        .calculateTopPadding()

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Background gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(statusTop + 114.dp)
                .clip(
                    RoundedCornerShape(
                        bottomStart = 40.dp,
                        bottomEnd = 40.dp
                    )
                )
                .background(
                    Brush.verticalGradient(
                        listOf(ReviewRose, ReviewPeach)
                    )
                )
        )

        Column(
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            Spacer(
                modifier = Modifier.height(statusTop + 7.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(onClick = onBackClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Kembali",
                        tint = ReviewRose,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Text(
                    text = "Review Struk",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Cocokkan kembali dengan struk asli.",
                fontSize = 13.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Kartu ringkasan
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 17.dp,
                        bottom = 6.dp
                    )
                ) {
                    Text(
                        text = data.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReviewDark
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = data.date,
                        fontSize = 11.sp,
                        color = ReviewMuted
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = formatReceiptRupiah(data.total),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReviewDark
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanAgainButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(47.dp)
            .clip(shape)
            .background(Color.White)
            .border(
                1.dp,
                Color(0xFFF6E3E9),
                shape
            )
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Cameraswitch,
            contentDescription = null,
            tint = ReviewMagenta,
            modifier = Modifier.size(18.dp)
        )

        Text(
            text = "Scan Ulang",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = ReviewMagenta,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Composable
private fun ReceiptItemCard(
    item: ReceiptReviewItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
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
                .padding(
                    horizontal = 14.dp,
                    vertical = 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReviewDark
                )

                Text(
                    text = "${item.quantity}× ${
                        formatReceiptRupiah(item.price)
                    }",
                    fontSize = 11.sp,
                    color = ReviewMuted
                )
            }

            Text(
                text = formatReceiptRupiah(
                    item.price * item.quantity
                ),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = ReviewDark
            )
        }
    }
}

@Composable
private fun SummaryCard(
    data: ReceiptReviewData,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SummaryBg)
            .padding(
                horizontal = 21.dp,
                vertical = 22.dp
            ),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        SummaryRow(
            "Subtotal",
            formatReceiptRupiah(data.subtotal),
            SummaryValue
        )

        SummaryRow(
            if (data.taxPercent > 0) "Pajak (${data.taxPercent}%)" else "Pajak",
            formatReceiptRupiah(data.tax),
            SummaryValue
        )

        SummaryRow(
            "Servis",
            formatReceiptRupiah(data.service),
            SummaryRed
        )

        SummaryRow(
            "Diskon",
            formatReceiptRupiah(-data.discount),
            SummaryRed
        )

        SummaryRow(
            "Lainnya",
            formatReceiptRupiah(data.other),
            SummaryRed
        )

        Box(
            modifier = Modifier
                .padding(top = 10.dp, bottom = 7.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(SummaryDivider)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Total",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ReviewDark
            )

            Text(
                text = formatReceiptRupiah(data.total),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SummaryBlue
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = SummaryLabel
        )

        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun EditDetailsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(shape)
            .background(Color(0xFFFFF1F4))
            .border(
                1.5.dp,
                Color(0xFFF7D3DD),
                shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Ubah Rincian",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF0B3C5)
        )
    }
}
