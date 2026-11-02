package com.example.kostliv.feature.splitbill

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RosePink = Color(0xFFE08AA4)
private val Peach = Color(0xFFF4A98A)
private val Background = Color(0xFFFFF7F5)
private val DarkText = Color(0xFF3F3340)
private val MutedText = Color(0xFF9B8992)
private val SoftPink = Color(0xFFFBE3EA)
private val Maroon = Color(0xFF9C3D63)
private val LabelText = Color(0xFF6B6B8F)
private val ValueText = Color(0xFF1E1B4B)
private val RedText = Color(0xFFFF4D4D)
private val Blue = Color(0xFF2864E8)

private val memberColors = listOf(
    Color(0xFFFCE4EC), // pink
    Color(0xFFE1EDF9), // biru
    Color(0xFFFFE4DA), // peach
    Color(0xFFFFF0C9), // kuning
    Color(0xFFDDF0E5)  // hijau
)

@Composable
fun ItemAllocationScreen(
    items: List<ReceiptReviewItem>,
    participants: List<String>,
    taxPercent: Int = 10,
    service: Long = 0,
    discount: Long = 0,
    other: Long = 0,
    currentUser: String = participants.firstOrNull().orEmpty(),
    onBackClick: () -> Unit,
    onConfirmClick: (Map<String, Long>) -> Unit,
    modifier: Modifier = Modifier
) {
    // Anggota yang menanggung setiap item.
    val allocations = remember(items, participants) {
        mutableStateMapOf<Int, Set<String>>().apply {
            items.forEach { this[it.id] = emptySet() }
        }
    }

    // Anggota yang sedang dipilih (item yang diketuk akan ditambahkan / dilepas dari anggota ini).
    var selectedMember by remember(participants) {
        mutableStateOf(participants.firstOrNull().orEmpty())
    }

    val memberSubtotals = participants.associateWith { member ->
        items.sumOf { item ->
            val selected = allocations[item.id].orEmpty()
            if (member in selected && selected.isNotEmpty()) {
                (item.price * item.quantity) / selected.size
            } else 0L
        }
    }

    val totalSubtotal = memberSubtotals.values.sum()

    // Servis, diskon, dan lainnya dibagi sesuai proporsi subtotal.
    fun proportionalAmount(amount: Long, subtotal: Long): Long {
        if (totalSubtotal <= 0L) return 0L
        return amount * subtotal / totalSubtotal
    }

    val memberTotals = participants.associateWith { member ->
        val subtotal = memberSubtotals[member] ?: 0L
        val tax = subtotal * taxPercent / 100
        (subtotal + tax +
                proportionalAmount(service, subtotal) -
                proportionalAmount(discount, subtotal) +
                proportionalAmount(other, subtotal)).coerceAtLeast(0L)
    }

    // Rincian untuk anggota yang sedang dipilih.
    val mySubtotal = memberSubtotals[selectedMember] ?: 0L
    val myTax = mySubtotal * taxPercent / 100
    val myService = proportionalAmount(service, mySubtotal)
    val myDiscount = proportionalAmount(discount, mySubtotal)
    val myOther = proportionalAmount(other, mySubtotal)
    val myTotal = memberTotals[selectedMember] ?: 0L
    val ownerLabel = if (selectedMember == currentUser) "Saya" else selectedMember

    val hasUnassignedItem = items.any { allocations[it.id].isNullOrEmpty() }
    val canConfirm = !hasUnassignedItem && totalSubtotal > 0L

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(RosePink, Peach)),
                    RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)
                )
                .padding(start = 16.dp, end = 20.dp, top = 42.dp, bottom = 22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable { onBackClick() },
                    shape = CircleShape,
                    color = Color.White
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("‹", fontSize = 30.sp, color = Maroon)
                    }
                }

                Spacer(Modifier.width(14.dp))

                Text(
                    "Pembagian Split Bill",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(18.dp))

            Text(
                "Pilih item untuk setiap anggota.",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        // Daftar anggota (sedikit menimpa header)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-22).dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            participants.forEachIndexed { index, member ->
                val isActive = selectedMember == member

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { selectedMember = member }
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(memberColors[index % memberColors.size], CircleShape)
                            .then(
                                if (isActive) Modifier.border(3.dp, Maroon, CircleShape)
                                else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            member.firstOrNull()?.uppercase() ?: "?",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Maroon
                        )
                    }

                    Spacer(Modifier.height(5.dp))

                    Text(member, fontSize = 11.sp, color = MutedText)
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 0.dp,
                bottom = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    "Rincian split bill",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(items, key = { it.id }) { item ->
                val selected = allocations[item.id].orEmpty()

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            // Ketuk item untuk menambah / melepas anggota terpilih.
                            val updated = selected.toMutableSet()
                            if (selectedMember in updated) updated.remove(selectedMember)
                            else updated.add(selectedMember)
                            allocations[item.id] = updated
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                item.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                "${item.quantity}× ${formatReceiptRupiah(item.price)}",
                                fontSize = 11.sp,
                                color = MutedText
                            )

                            Spacer(Modifier.height(6.dp))

                            // Chip anggota yang menanggung item ini
                            if (selected.isEmpty()) {
                                Text(
                                    "Ketuk untuk memilih",
                                    fontSize = 10.sp,
                                    color = MutedText
                                )
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    participants.forEachIndexed { index, member ->
                                        if (member in selected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .background(
                                                        memberColors[index % memberColors.size],
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    member.firstOrNull()?.uppercase() ?: "?",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Maroon
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            formatReceiptRupiah(item.price * item.quantity),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                    }
                }
            }

            // Ringkasan biaya anggota terpilih
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftPink)
                ) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                        SummaryRow("Subtotal (Item $ownerLabel)", mySubtotal)
                        SummaryRow("Pajak ($taxPercent%)", myTax)
                        SummaryRow("Servis", myService, valueColor = RedText)
                        SummaryRow("Diskon", -myDiscount, valueColor = RedText)
                        SummaryRow("Lainnya", myOther, valueColor = RedText)

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Color.White.copy(alpha = 0.8f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Total Bayar $ownerLabel",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ValueText
                            )
                            Text(
                                formatReceiptRupiah(myTotal),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Blue
                            )
                        }
                    }
                }
            }
        }

        // Tombol konfirmasi (tetap di bawah)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp)
        ) {
            if (hasUnassignedItem) {
                Text(
                    "Pilih minimal satu anggota untuk setiap item.",
                    fontSize = 11.sp,
                    color = Color(0xFFD65B68),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .alpha(if (canConfirm) 1f else 0.5f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(RosePink, Peach)))
                    .clickable(enabled = canConfirm) { onConfirmClick(memberTotals) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Konfirmasi Split Bill",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    amount: Long,
    valueColor: Color = ValueText
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = LabelText)
        Text(
            formatReceiptRupiah(amount),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}