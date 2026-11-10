package com.example.kostliv.feature.splitbill

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PaymentRose = Color(0xFFE08AA4)
private val PaymentPeach = Color(0xFFF4A98A)
private val PaymentBackground = Color(0xFFFFF7F5)
private val PaymentText = Color(0xFF3F3340)
private val PaymentMuted = Color(0xFF8C7F88)
private val PaymentGreen = Color(0xFF1E7B57)
private val PaymentRed = Color(0xFFC2456E)
private val PaymentMaroon = Color(0xFF9C3D63)
private val PaymentAmount = Color(0xFFC85A82)
private val PaymentCheckOn = Color(0xFFC96B8E)
private val PaymentCheckOff = Color(0xFFEBDDE3)
private val PaymentSoftPink = Color(0xFFFBE3EA)

private val paymentAvatarColors = listOf(
    Color(0xFFFCE4EC),
    Color(0xFFE1EDF9),
    Color(0xFFFFE4DA),
    Color(0xFFFFF0C9),
    Color(0xFFDDF0E5)
)

@Composable
fun PaymentStatusScreen(
    participants: List<String>,
    memberTotals: Map<String, Long>,
    initialPaidMembers: Set<String> = emptySet(),
    payer: String? = null,
    onBackClick: () -> Unit,
    onDoneClick: (Set<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    var checkedMembers by remember(initialPaidMembers, payer) {
        mutableStateOf(initialPaidMembers + listOfNotNull(payer))
    }

    // Penanggung jawab pembayaran selalu dianggap lunas dan tidak bisa diubah.
    val paidMembers = if (payer != null) checkedMembers + payer else checkedMembers

    val total = participants.sumOf { memberTotals[it] ?: 0L }

    val paidTotal = participants
        .filter { it in paidMembers }
        .sumOf { memberTotals[it] ?: 0L }

    val unpaidTotal = (total - paidTotal).coerceAtLeast(0L)
    val progress = if (total > 0L) paidTotal.toFloat() / total.toFloat() else 0f

    val allPaid = participants.isNotEmpty() &&
            participants.all { it in paidMembers }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PaymentBackground)
    ) {
        // Header + progres pelunasan
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(PaymentRose, PaymentPeach)),
                    RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)
                )
                .padding(start = 16.dp, end = 20.dp, top = 42.dp, bottom = 44.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onBackClick,
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("‹", fontSize = 30.sp, color = PaymentMaroon)
                    }
                }

                Spacer(Modifier.width(14.dp))

                Text(
                    "Atur Pelunasan",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(18.dp))

            Column(Modifier.padding(start = 4.dp)) {
                Text(
                    "Progres Pelunasan",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    "${paidMembers.size} dari ${participants.size} anggota sudah membayar",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .offset(y = (-26).dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 4.dp,
                bottom = 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Kartu petunjuk (menimpa header)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Ganti dengan Icon check bila memakai material-icons
                        Text("✓", fontSize = 22.sp, color = PaymentCheckOn)

                        Spacer(Modifier.width(18.dp))

                        Text(
                            "Centang anggota yang sudah membayar.\n" +
                                    "Status tagihan akan diperbarui.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = PaymentMuted
                        )
                    }
                }
            }

            // Ringkasan sudah / belum dibayar (tetap dipertahankan)
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaymentSummaryCard(
                        title = "Sudah Dibayar",
                        amount = paidTotal,
                        color = PaymentGreen,
                        modifier = Modifier.weight(1f)
                    )

                    PaymentSummaryCard(
                        title = "Belum Dibayar",
                        amount = unpaidTotal,
                        color = PaymentRed,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    "Daftar Anggota",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PaymentText,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            itemsIndexed(participants) { index, member ->
                val isPaid = member in paidMembers
                val amount = memberTotals[member] ?: 0L

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = member != payer) {
                            checkedMembers = if (isPaid) checkedMembers - member
                            else checkedMembers + member
                        },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    paymentAvatarColors[index % paymentAvatarColors.size],
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                member.firstOrNull()?.uppercase() ?: "?",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PaymentMaroon
                            )
                        }

                        Spacer(Modifier.width(16.dp))

                        Column(Modifier.weight(1f)) {
                            Text(
                                member,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PaymentText
                            )

                            if (member == payer) {
                                Text(
                                    "Penanggung jawab pembayaran",
                                    fontSize = 9.sp,
                                    color = PaymentMuted
                                )
                            }

                            Spacer(Modifier.height(6.dp))

                            Text(
                                formatReceiptRupiah(amount),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PaymentAmount
                            )
                        }

                        // Penanda lunas berbentuk lingkaran
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .background(
                                    if (isPaid) PaymentCheckOn else PaymentCheckOff,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPaid) {
                                Text(
                                    "✓",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            if (allPaid) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE1F3E9)
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text(
                            "Semua anggota sudah melunasi tagihan! 🎉",
                            modifier = Modifier.padding(16.dp),
                            color = PaymentGreen,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Catatan + tombol (menempel di bawah)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp)
        ) {


            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(PaymentRose, PaymentPeach)))
                    .clickable { onDoneClick(paidMembers) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Simpan Perubahan",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun PaymentSummaryCard(
    title: String,
    amount: Long,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, fontSize = 11.sp, color = PaymentMuted)

            Spacer(Modifier.height(8.dp))

            Text(
                formatReceiptRupiah(amount),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}