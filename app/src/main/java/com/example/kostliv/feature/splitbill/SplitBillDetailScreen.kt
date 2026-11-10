package com.example.kostliv.feature.splitbill

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

private val DetailRose = Color(0xFFE08AA4)
private val DetailPeach = Color(0xFFF4A98A)
private val DetailBackground = Color(0xFFFFF7F5)
private val DetailText = Color(0xFF3F3340)
private val DetailMuted = Color(0xFF9B8992)
private val DetailSoftPink = Color(0xFFFBE3EA)
private val DetailMaroon = Color(0xFF9C3D63)
private val StatusPaid = Color(0xFF1E7B57)
private val StatusUnpaid = Color(0xFFC2456E)

private val detailAvatarColors = listOf(
    Color(0xFFFCE4EC), // pink
    Color(0xFFFFE4DA), // peach
    Color(0xFFFFF0C9), // kuning
    Color(0xFFE1EDF9), // biru
    Color(0xFFDDF0E5)  // hijau
)

@Composable
fun SplitBillDetailScreen(
    participants: List<String>,
    payer: String,
    memberTotals: Map<String, Long>,
    onBackClick: () -> Unit,
    title: String = "Makan Siang",
    date: String = "1 November 2026",
    currentUser: String = payer,
    paidMembers: Set<String> = setOf(payer),
    onShareClick: () -> Unit = {}, // Parameter baru untuk aksi tombol share
    onDeleteClick: () -> Unit = {},
    onSettlementClick: () -> Unit = {},
    onFinishClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val total = memberTotals.values.sum()
    val payerLabel = if (payer == currentUser) "$payer (kamu)" else payer
    val context = LocalContext.current
    val effectivePaidMembers = paidMembers + payer
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }
    val allPaid = participants.isNotEmpty() &&
            participants.all { it in effectivePaidMembers }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DetailBackground)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(DetailRose, DetailPeach)),
                    RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)
                )
                .padding(start = 16.dp, end = 20.dp, top = 42.dp, bottom = 60.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Bagian Kiri: Tombol Back & Judul Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onBackClick,
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("‹", fontSize = 30.sp, color = DetailMaroon)
                        }
                    }

                    Spacer(Modifier.width(14.dp))

                    Text(
                        "Rincian Split Bill",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Bagian Kanan: Tombol Share
                Surface(
                    onClick = {
                        shareSplitBill(
                            context = context,
                            title = title,
                            date = date,
                            payer = payer,
                            memberTotals = memberTotals
                        )
                    },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Bill",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .offset(y = (-28).dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Kartu total (menimpa header)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DetailText
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(date, fontSize = 11.sp, color = DetailMuted)

                        Spacer(Modifier.height(10.dp))

                        Text(
                            formatDetailRupiah(total),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = DetailText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Bayar ke
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DetailSoftPink)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.White, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Wallet,
                                contentDescription = "Wallet Icon",
                                tint = DetailMaroon,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(Modifier.weight(1f)) {
                            Text("Bayar ke", fontSize = 10.sp, color = DetailMuted)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                payerLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DetailText
                            )
                        }
                    }
                }
            }

            //yang sudah bayar
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (allPaid) {
                            Color(0xFFE1F3E9)
                        } else {
                            DetailSoftPink
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (allPaid) "✓" else "◷",
                            fontSize = 22.sp,
                            color = if (allPaid) StatusPaid else StatusUnpaid
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                if (allPaid) "Semua Tagihan Lunas" else "Pelunasan Berlangsung",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (allPaid) StatusPaid else StatusUnpaid
                            )

                            Text(
                                "${effectivePaidMembers.intersect(participants.toSet()).size} dari ${participants.size} anggota sudah membayar",
                                fontSize = 11.sp,
                                color = DetailMuted
                            )
                        }
                    }
                }
            }
            //rincian
            item {
                Text(
                    "Rincian Per Orang",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DetailText,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            itemsIndexed(participants) { index, member ->
                val amount = memberTotals[member] ?: 0L
                val isPaid = member in effectivePaidMembers

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    detailAvatarColors[index % detailAvatarColors.size],
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                member.firstOrNull()?.uppercase() ?: "?",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DetailMaroon
                            )
                        }

                        Spacer(Modifier.width(14.dp))

                        Text(
                            member,
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 2.dp),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DetailText
                        )

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                formatDetailRupiah(amount),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DetailText
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                if (isPaid) "LUNAS" else "BELUM BAYAR",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isPaid) StatusPaid else StatusUnpaid
                            )
                        }
                    }
                }
            }
        }

        // Tombol bawah
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Baris atas: Hapus + Atur Pelunasan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(DetailSoftPink)
                        .clickable {
                            showDeleteDialog = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Hapus Split Bill",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DetailMaroon
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFD87C9B))
                        .clickable { onSettlementClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Atur Pelunasan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Baris bawah: tombol utama gradasi
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(DetailRose, DetailPeach)))
                    .clickable { onFinishClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Selesai",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = {
                    showDeleteDialog = false
                },
                shape = RoundedCornerShape(28.dp),
                containerColor = Color(0xFFFFF7F5),
                tonalElevation = 4.dp,

                icon = {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFBE1E8)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = Color(0xFFB04A70),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                },

                title = {
                    Text(
                        text = "Hapus Split Bill?",
                        color = Color(0xFF493B45),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                },

                text = {
                    Text(
                        text = "Transaksi ini akan dihapus dari riwayat Split Bill. Kamu tidak bisa mengembalikannya lagi.",
                        color = Color(0xFF8E8289),
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                },

                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Batal di kiri
                        TextButton(
                            onClick = { showDeleteDialog = false },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Color(0xFFB04A70)
                            )
                        ) {
                            Text(
                                "Batal",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Hapus di kanan
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFFDC7A9C),
                                            Color(0xFFF0A88C)
                                        )
                                    )
                                )
                                .clickable {
                                    showDeleteDialog = false
                                    onDeleteClick()
                                }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Ya, Hapus",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },

                dismissButton = {}
            )
        }
    }
    }

private fun formatDetailRupiah(amount: Long): String {
    return NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        .format(amount)
        .replace(",00", "")
        .replace("Rp", "Rp")
        .replace("\u00A0", "")
}