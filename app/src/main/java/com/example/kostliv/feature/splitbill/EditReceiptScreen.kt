package com.example.kostliv.feature.splitbill

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.filled.Remove
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign

private val EditBackground = Color(0xFFFFF3F0)
private val EditRose = Color(0xFFE48AA8)
private val EditPeach = Color(0xFFF4AA8A)
private val EditDark = Color(0xFF493B45)
private val EditMuted = Color(0xFF8E8289)
private val EditMagenta = Color(0xFF9B4B63)
private val EditDanger = Color(0xFFFF4D5E)

private val EditSummaryBg = Color(0xFFFBE1E8)
private val EditSummaryBlue = Color(0xFF2F5BEA)
private val EditFieldBorder = Color(0xFFF0DDE3)

private val EditSaveStart = Color(0xFFDC7A9C)
private val EditSaveEnd = Color(0xFFF0A88C)

@Composable
fun EditReceiptScreen(
    data: ReceiptReviewData,
    onDataChange: (ReceiptReviewData) -> Unit,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val items = data.items
    val subtotal = data.subtotal
    val tax = data.tax
    val total = data.total

    val canSave = items.isNotEmpty() &&
            items.all { it.name.isNotBlank() && it.price > 0L }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EditBackground)
            .imePadding()
    ) {
        EditHeader(onBackClick = onBackClick)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Tombol tambah item
            item {
                val shape = RoundedCornerShape(16.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(47.dp)
                        .clip(shape)
                        .background(Color.White)
                        .border(1.dp, Color(0xFFF6E3E9), shape)
                        .clickable {
                            val newItem = ReceiptReviewItem(
                                id = (items.maxOfOrNull { it.id } ?: 0) + 1,
                                name = "",
                                quantity = 1,
                                price = 0L
                            )

                            onDataChange(data.copy(items = items + newItem))
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = EditMagenta,
                        modifier = Modifier.size(18.dp)
                    )

                    Text(
                        text = "Tambah Item",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = EditMagenta,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            // Daftar item struk
            itemsIndexed(
                items = items,
                key = { _, item -> item.id }
            ) { index, item ->

                EditItemCard(
                    index = index,
                    item = item,
                    onItemChange = { updated ->
                        onDataChange(
                            data.copy(
                                items = items.map {
                                    if (it.id == item.id) updated else it
                                }
                            )
                        )
                    },
                    onDelete = {
                        onDataChange(
                            data.copy(
                                items = items.filterNot { it.id == item.id }
                            )
                        )
                    }
                )
            }

            // Rincian biaya
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Rincian Biaya",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = EditDark
                        )

                        ReceiptCostRow(
                            label = "Subtotal",
                            amount = subtotal,
                            editable = false
                        )

                        ReceiptCostRow(
                            label = "Pajak (${data.taxPercent}%)",
                            amount = tax,
                            editable = false
                        )

                        ReceiptCostRow(
                            label = "Servis",
                            amount = data.service,
                            editable = true,
                            onAmountChange = {
                                onDataChange(data.copy(service = it))
                            }
                        )

                        ReceiptCostRow(
                            label = "Diskon",
                            amount = data.discount,
                            editable = true,
                            onAmountChange = {
                                onDataChange(data.copy(discount = it))
                            }
                        )

                        ReceiptCostRow(
                            label = "Biaya Lainnya",
                            amount = data.other,
                            editable = true,
                            onAmountChange = {
                                onDataChange(data.copy(other = it))
                            }
                        )
                    }
                }
            }
        }

        // Ringkasan + tombol simpan (menempel di bawah)
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(EditSummaryBg)
                    .padding(horizontal = 21.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Subtotal",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = EditDark
                )
                Text(
                    text = formatReceiptRupiah(subtotal),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = EditSummaryBlue
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .alpha(if (canSave) 1f else 0.5f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(EditSaveStart, EditSaveEnd)))
                    .clickable(enabled = canSave, onClick = onSaveClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Simpan Perubahan",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun ReceiptCostRow(
    label: String,
    amount: Long,
    editable: Boolean,
    onAmountChange: (Long) -> Unit = {}
) {
    var text by remember {
        mutableStateOf(amount.toString())
    }

    var isFocused by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(amount) {
        if (!isFocused) {
            text = amount.toString()
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = EditDark
            )

            if (!editable) {
                Text(
                    text = "Dihitung otomatis",
                    fontSize = 10.sp,
                    color = EditMuted
                )
            }
        }

        if (editable) {
            Row(
                modifier = Modifier
                    .width(150.dp)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(EditBackground)
                    .border(
                        1.dp,
                        EditFieldBorder,
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rp",
                    fontSize = 12.sp,
                    color = EditMuted
                )

                Spacer(modifier = Modifier.width(6.dp))

                BasicTextField(
                    value = text,
                    onValueChange = { value ->
                        val digits = value.filter(Char::isDigit)
                        text = digits
                        onAmountChange(digits.toLongOrNull() ?: 0L)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    textStyle = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EditDark
                    ),
                    cursorBrush = SolidColor(EditRose),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged {
                            isFocused = it.isFocused

                            if (!it.isFocused) {
                                text = amount.toString()
                            }
                        }
                )
            }
        } else {
            Text(
                text = formatReceiptRupiah(amount),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = EditDark
            )
        }
    }
}

@Composable
private fun EditHeader(onBackClick: () -> Unit) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(statusTop + 106.dp)
                .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                .background(Brush.verticalGradient(listOf(EditRose, EditPeach)))
        )

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(statusTop + 7.dp))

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
                        tint = EditRose,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Text(
                    text = "Ubah Rincian Struk",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Sesuaikan item dan nominal tagihan",
                fontSize = 13.sp,
                color = Color.White
            )
        }
    }
}

@Composable
private fun EditItemCard(
    index: Int,
    item: ReceiptReviewItem,
    onItemChange: (ReceiptReviewItem) -> Unit,
    onDelete: () -> Unit
) {
    val pillShape = RoundedCornerShape(12.dp)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Baris atas: nama item, total item, tombol hapus
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = item.name,
                    onValueChange = { onItemChange(item.copy(name = it)) },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = EditDark
                    ),
                    cursorBrush = SolidColor(EditRose),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (item.name.isEmpty()) {
                                Text(
                                    text = "Nama item",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EditMuted.copy(alpha = 0.6f)
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                Text(
                    text = formatReceiptRupiah(item.price * item.quantity),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = EditDark,
                    modifier = Modifier.padding(start = 8.dp)
                )

                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus item ${index + 1}",
                        tint = EditDanger,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Baris bawah: harga satuan + stepper jumlah
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(pillShape)
                        .background(EditBackground)
                        .border(1.dp, EditFieldBorder, pillShape)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rp",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EditMuted
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    BasicTextField(
                        value = item.price.takeIf { it > 0L }?.toString() ?: "",
                        onValueChange = { value ->
                            onItemChange(
                                item.copy(price = value.filter(Char::isDigit).toLongOrNull() ?: 0L)
                            )
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EditDark
                        ),
                        cursorBrush = SolidColor(EditRose),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (item.price <= 0L) {
                                    Text(
                                        text = "Harga satuan",
                                        fontSize = 13.sp,
                                        color = EditMuted.copy(alpha = 0.6f)
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }

                QuantityStepper(
                    quantity = item.quantity,
                    onQuantityChange = { onItemChange(item.copy(quantity = it)) }
                )
            }
        }
    }
}

private const val MaxQuantity = 999

/**
 * Stepper jumlah item: tombol - dan + di sisi angka.
 * Angka di tengah juga bisa diketik langsung (maks 3 digit, minimal 1).
 */
@Composable
private fun QuantityStepper(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val boxShape = RoundedCornerShape(12.dp)

    // Teks lokal supaya field boleh kosong / "0" sementara saat mengetik
    var text by remember { mutableStateOf(quantity.toString()) }

    // Sinkronkan teks ketika jumlah berubah lewat tombol + / -
    LaunchedEffect(quantity) {
        if (text.toIntOrNull() != quantity) text = quantity.toString()
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        StepperButton(
            icon = Icons.Default.Remove,
            contentDescription = "Kurangi jumlah",
            filled = false,
            enabled = quantity > 1,
            onClick = {
                focusManager.clearFocus()
                onQuantityChange(quantity - 1)
            }
        )

        Box(
            modifier = Modifier
                .width(44.dp)
                .height(32.dp)
                .clip(boxShape)
                .background(Color.White)
                .border(1.dp, EditFieldBorder, boxShape),
            contentAlignment = Alignment.Center
        ) {
            BasicTextField(
                value = text,
                onValueChange = { input ->
                    val digits = input
                        .filter(Char::isDigit)
                        .take(3)
                        .let { if (it.length > 1) it.trimStart('0') else it }
                    text = digits
                    digits.toIntOrNull()
                        ?.takeIf { it >= 1 }
                        ?.let(onQuantityChange)
                },
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = EditDark,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(EditRose),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .onFocusChanged { state ->
                        // Saat keluar dari field, kembalikan teks ke jumlah yang valid
                        if (!state.isFocused) text = quantity.toString()
                    }
            )
        }

        StepperButton(
            icon = Icons.Default.Add,
            contentDescription = "Tambah jumlah",
            filled = true,
            enabled = quantity < MaxQuantity,
            onClick = {
                focusManager.clearFocus()
                onQuantityChange(quantity + 1)
            }
        )
    }
}

@Composable
private fun StepperButton(
    icon: ImageVector,
    contentDescription: String,
    filled: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(CircleShape)
            .background(if (filled) EditRose else EditSummaryBg)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (filled) Color.White else EditRose,
            modifier = Modifier.size(16.dp)
        )
    }
}