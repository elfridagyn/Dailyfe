package com.example.kostliv.feature.splitbill

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kostliv.feature.splitbill.model.SplitBill
import com.example.kostliv.feature.splitbill.viewmodel.SplitBillViewModel
import java.text.NumberFormat
import java.util.Locale

// ---------- Warna ----------
private val RosePink = Color(0xFFE48AA8)
private val Peach = Color(0xFFF4AA8A)
private val BackgroundPink = Color(0xFFFFF3F0)
private val DarkPlum = Color(0xFF493B45)
private val MutedGray = Color(0xFF8E8289)

private val IconPinkBg = Color(0xFFFBE0E8)
private val IconYellowBg = Color(0xFFFFF0C8)
private val IconYellowTint = Color(0xFFE8A04C)

private val SettledBg = Color(0xFFD9F2E6)
private val SettledText = Color(0xFF2E8B6A)
private val PendingBg = Color(0xFFFFEFC2)
private val PendingText = Color(0xFF8A5A12)

// Brush dibuat sekali, tidak dialokasikan ulang di setiap recomposition
private val HeaderBrush = Brush.verticalGradient(listOf(RosePink, Peach))

// ---------- Ukuran / konstanta ----------
private val HeaderHeight = 215.dp
private val HeaderCorner = 40.dp
private val ListBottomPadding = 120.dp // ruang untuk bottom navigation
private const val MaxVisibleAvatars = 3

private const val ContentTypeEmpty = "empty"
private const val ContentTypeBill = "bill"

@Immutable
private data class AvatarStyle(val background: Color, val text: Color)

private val AvatarStyles = listOf(
    AvatarStyle(Color(0xFFFBE0E8), Color(0xFF9B4B63)),
    AvatarStyle(Color(0xFFFDDDD0), Color(0xFF9B5238)),
    AvatarStyle(Color(0xFFFFF0C8), Color(0xFF8A6A12))
)

@Composable
fun SplitBillOverviewScreen(
    viewModel: SplitBillViewModel,
    onBackClick: () -> Unit,
    onScanReceiptClick: () -> Unit,
    onManualClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    onBillClick: (SplitBill) -> Unit,
    modifier: Modifier = Modifier
) {
    // Lifecycle-aware: berhenti collect saat app di background
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPink)
    ) {
        // Header gradient dengan sudut bawah melengkung
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(HeaderHeight)
                .clip(RoundedCornerShape(bottomStart = HeaderCorner, bottomEnd = HeaderCorner))
                .background(HeaderBrush)
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Bagian tetap (tidak ikut scroll): header, kartu metode, dan judul riwayat
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                HeaderSection(
                    onBackClick = onBackClick,
                    onScanReceiptClick = onScanReceiptClick,
                    onManualClick = onManualClick
                )

                Spacer(modifier = Modifier.height(18.dp))

                HistoryTitleRow(onSeeAllClick = onSeeAllClick)
            }

            // Hanya daftar riwayat yang bisa di-scroll
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 16.dp,
                    bottom = ListBottomPadding
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.splitBills.isEmpty()) {
                    item(key = "empty", contentType = ContentTypeEmpty) {
                        EmptySplitBillHistory()
                    }
                } else {
                    items(
                        items = uiState.splitBills.take(3),
                        key = { it.id },
                        contentType = { ContentTypeBill }
                    ) { bill ->
                        SplitBillHistoryCard(
                            bill = bill,
                            onClick = onBillClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderSection(
    onBackClick: () -> Unit,
    onScanReceiptClick: () -> Unit,
    onManualClick: () -> Unit
) {
    Column(modifier = Modifier.statusBarsPadding()) {
        Spacer(modifier = Modifier.height(12.dp))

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

            Text(
                text = "Split Bill",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Mulai bagi tagihanmu dengan mudah",
            fontSize = 13.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(36.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SplitBillMethodCard(
                title = "Scan Struk",
                icon = Icons.Outlined.DocumentScanner,
                iconBackground = IconPinkBg,
                iconTint = RosePink,
                modifier = Modifier.weight(1f),
                onClick = onScanReceiptClick
            )

            SplitBillMethodCard(
                title = "Hitung Manual",
                icon = Icons.Outlined.GridView,
                iconBackground = IconYellowBg,
                iconTint = IconYellowTint,
                modifier = Modifier.weight(1f),
                onClick = onManualClick
            )
        }
    }
}

@Composable
private fun HistoryTitleRow(onSeeAllClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Riwayat Split Bill",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkPlum
        )

        Text(
            text = "Lihat Semua",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = RosePink,
            modifier = Modifier
                .clickable(role = Role.Button, onClick = onSeeAllClick)
                .padding(start = 8.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
        )
    }
}

@Composable
private fun SplitBillMethodCard(
    title: String,
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    // Card(onClick) -> ripple ikut terpotong sesuai shape & semantics tombol otomatis
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPlum,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
internal fun SplitBillHistoryCard(
    bill: SplitBill,
    onClick: (SplitBill) -> Unit // stabil: tidak perlu membuat lambda baru per item
) {
    // Hindari format ulang setiap recomposition
    val formattedTotal = remember(bill.totalAmount) { formatRupiah(bill.totalAmount) }
    val subtitle = remember(bill.date, bill.participants.size) {
        "${bill.date} • ${bill.participants.size} orang"
    }

    Card(
        onClick = { onClick(bill) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = bill.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = MutedGray
                    )
                }

                StatusChip(isSettled = bill.isSettled)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar saling menumpuk sedikit (overlap 4dp)
                Row(horizontalArrangement = Arrangement.spacedBy((-4).dp)) {
                    // Loop indeks: tanpa membuat list baru seperti take(3).forEachIndexed
                    val visibleCount = minOf(bill.participants.size, MaxVisibleAvatars)
                    for (index in 0 until visibleCount) {
                        // Jika participant berupa object, ganti menjadi participant.name
                        ParticipantAvatar(
                            name = bill.participants[index].name,
                            style = AvatarStyles[index % AvatarStyles.size]
                        )
                    }
                }

                Text(
                    text = formattedTotal,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlum
                )
            }
        }
    }
}

/** Chip berukuran tetap (88 x 28dp) supaya "SELESAI" dan "BELUM LUNAS" sama lebar seperti di desain. */
@Composable
private fun StatusChip(isSettled: Boolean) {
    Box(
        modifier = Modifier
            .width(88.dp)
            .height(28.dp)
            .clip(CircleShape)
            .background(if (isSettled) SettledBg else PendingBg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isSettled) "SELESAI" else "BELUM LUNAS",
            color = if (isSettled) SettledText else PendingText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ParticipantAvatar(
    name: String,
    style: AvatarStyle
) {
    val initial = remember(name) { name.firstOrNull()?.uppercase() ?: "?" }

    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(style.background)
            .border(BorderStroke(1.dp, Color.White), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = style.text
        )
    }
}

@Composable
internal fun EmptySplitBillHistory() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = MutedGray,
            modifier = Modifier.size(35.dp)
        )

        Text(
            text = "Belum ada riwayat Split Bill",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = DarkPlum
        )

        Text(
            text = "Transaksi yang kamu buat akan muncul di sini.",
            fontSize = 12.sp,
            color = MutedGray
        )
    }
}

// NumberFormat mahal dibuat -> cukup satu instance (lazy).
// NumberFormat tidak thread-safe, jadi akses disinkronkan.
private val RupiahFormatter: NumberFormat by lazy {
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 0
    }
}

private fun formatRupiah(amount: Double): String {
    val formatted = synchronized(RupiahFormatter) { RupiahFormatter.format(amount) }
    // Hasil: "Rp124.300" (tanpa spasi / non-breaking space)
    return formatted.filterNot { it.isWhitespace() }
}