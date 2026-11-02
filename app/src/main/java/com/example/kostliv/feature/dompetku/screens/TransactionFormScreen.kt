package com.example.kostliv.feature.dompetku.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kostliv.feature.dompetku.components.CategoryPastelIconBadge
import com.example.kostliv.feature.dompetku.components.DompetKuHeaderContainer
import com.example.kostliv.feature.dompetku.components.DompetKuPrimaryButton
import com.example.kostliv.feature.dompetku.components.DompetKuTopNavRow
import com.example.kostliv.feature.dompetku.components.RealCalendarDatePickerDialog
import com.example.kostliv.feature.dompetku.model.Transaction
import com.example.kostliv.feature.dompetku.model.TransactionCategory
import com.example.kostliv.feature.dompetku.model.TransactionType
import com.example.kostliv.feature.dompetku.model.monthNameFull
import com.example.kostliv.feature.dompetku.theme.DompetKuColors
import com.example.kostliv.feature.dompetku.theme.ThousandSeparatorTransformation

@Composable
fun TransactionFormScreen(
    isEdit: Boolean,
    existingTransaction: Transaction?,
    initialType: TransactionType,
    defaultMonth: Int,
    defaultYear: Int,
    onBackClick: () -> Unit,
    onSaveNew: (
        type: TransactionType,
        title: String,
        amount: Long,
        category: TransactionCategory,
        day: Int,
        month: Int,
        year: Int,
        notes: String,
        receiptUri: Uri?,
        receiptFileName: String?
    ) -> Unit,
    onSaveEdit: (
        id: String,
        type: TransactionType,
        title: String,
        amount: Long,
        category: TransactionCategory,
        day: Int,
        month: Int,
        year: Int,
        notes: String,
        receiptUri: Uri?,
        receiptFileName: String?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedType by remember(existingTransaction, initialType) {
        mutableStateOf(existingTransaction?.type ?: initialType)
    }

    var rawAmountText by remember(existingTransaction) {
        mutableStateOf(
            if (existingTransaction != null && existingTransaction.amount > 0L) {
                existingTransaction.amount.toString()
            } else {
                ""
            }
        )
    }

    var selectedCategory by remember(existingTransaction, initialType) {
        mutableStateOf<TransactionCategory?>(
            when {
                existingTransaction != null -> existingTransaction.category
                initialType == TransactionType.INCOME -> TransactionCategory.UANG_BULANAN
                else -> null
            }
        )
    }

    var selectedDay by remember(existingTransaction) {
        mutableIntStateOf(existingTransaction?.day ?: 1)
    }
    var selectedMonth by remember(existingTransaction, defaultMonth) {
        mutableIntStateOf(existingTransaction?.month ?: defaultMonth)
    }
    var selectedYear by remember(existingTransaction, defaultYear) {
        mutableIntStateOf(existingTransaction?.year ?: defaultYear)
    }

    var notesText by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.notes ?: "")
    }

    var receiptUri by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.receiptUri)
    }
    var receiptFileName by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.receiptFileName)
    }

    var showCategoryDropdown by remember { mutableStateOf(false) }
    var showDateDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val thousandTransformation = remember { ThousandSeparatorTransformation() }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            receiptUri = uri
            val lastSeg = uri.lastPathSegment?.substringAfterLast('/') ?: "struk_baru.jpg"
            receiptFileName = if (lastSeg.endsWith(".jpg", true) || lastSeg.endsWith(".png", true)) {
                lastSeg
            } else {
                "struk_${selectedDay}nov.jpg"
            }
        }
    }

    val headerTitle = when {
        isEdit -> "Edit transaksi"
        selectedType == TransactionType.INCOME -> "Catat pemasukan"
        else -> "Catat transaksi"
    }

    val submitButtonText = when {
        isEdit -> "Simpan perubahan"
        selectedType == TransactionType.INCOME -> "Simpan pemasukan"
        else -> "Simpan transaksi"
    }

    val availableCategories = remember(selectedType) {
        if (selectedType == TransactionType.EXPENSE) {
            TransactionCategory.expenseCategories()
        } else {
            TransactionCategory.incomeCategories()
        }
    }

    val parsedAmount = rawAmountText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    if (showDateDialog) {
        RealCalendarDatePickerDialog(
            initialDay = selectedDay,
            initialMonth = selectedMonth,
            initialYear = selectedYear,
            onDismiss = { showDateDialog = false },
            onConfirm = { d, m, y ->
                selectedDay = d
                selectedMonth = m
                selectedYear = y
                showDateDialog = false
            }
        )
    }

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
            // HEADER GRADIENT
            DompetKuHeaderContainer(bottomCornerRadius = 28.dp) {
                DompetKuTopNavRow(
                    title = headerTitle,
                    onBackClick = onBackClick,
                    useSolidCircleBack = false
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            Spacer(modifier = Modifier.height(14.dp))

            // MAIN FORM CARD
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
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    // 1. SEGMENTED CONTROL (Pengeluaran / Pemasukan)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(DompetKuColors.BackgroundWarm)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TransactionType.entries.forEach { type ->
                            val isSelected = selectedType == type
                            Surface(
                                onClick = {
                                    if (selectedType != type) {
                                        selectedType = type
                                        validationError = null
                                        if (selectedCategory?.type != type) {
                                            selectedCategory = if (type == TransactionType.INCOME) {
                                                TransactionCategory.UANG_BULANAN
                                            } else {
                                                null
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) DompetKuColors.ActiveChipPink else Color.Transparent
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = type.label,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else DompetKuColors.TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 2. NOMINAL FIELD (Single text layer with ThousandSeparatorTransformation - NO overlapping!)
                    Text(
                        text = "Nominal",
                        fontSize = 12.sp,
                        color = DompetKuColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (selectedType == TransactionType.EXPENSE) {
                        // Large underline Nominal style (Screenshots 3 & 4)
                        BasicTextField(
                            value = rawAmountText,
                            onValueChange = { input ->
                                val digits = input.filter { it.isDigit() }.trimStart('0').take(11)
                                rawAmountText = digits
                                validationError = null
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            visualTransformation = thousandTransformation,
                            singleLine = true,
                            cursorBrush = SolidColor(DompetKuColors.ActiveChipPink),
                            textStyle = TextStyle(
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DompetKuColors.TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { innerTextField ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Rp",
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DompetKuColors.TextPrimary
                                        )
                                        Box(modifier = Modifier.weight(1f)) {
                                            if (rawAmountText.isEmpty()) {
                                                Text(
                                                    text = "0",
                                                    fontSize = 26.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = DompetKuColors.TextMuted
                                                )
                                            }
                                            innerTextField()
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    HorizontalDivider(color = DompetKuColors.DividerColor, thickness = 1.dp)
                                }
                            }
                        )
                    } else {
                        // Boxed Nominal style (Screenshot 8: Catat pemasukan)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, DompetKuColors.FieldBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BasicTextField(
                                value = rawAmountText,
                                onValueChange = { input ->
                                    val digits = input.filter { it.isDigit() }.trimStart('0').take(11)
                                    rawAmountText = digits
                                    validationError = null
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
                                            if (rawAmountText.isEmpty()) {
                                                Text(
                                                    text = "1.500.000",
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
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 3. KATEGORI SELECTOR
                    Text(
                        text = "Kategori",
                        fontSize = 12.sp,
                        color = DompetKuColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, DompetKuColors.FieldBorder, RoundedCornerShape(14.dp))
                                .clickable { showCategoryDropdown = true }
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedCategory?.displayName ?: "Pilih kategori",
                                fontSize = 13.sp,
                                fontWeight = if (selectedCategory != null) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedCategory != null) DompetKuColors.TextPrimary else DompetKuColors.TextSecondary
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
                            availableCategories.forEach { category ->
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
                                                fontWeight = if (selectedCategory == category) FontWeight.Bold else FontWeight.Normal,
                                                color = DompetKuColors.TextPrimary
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedCategory = category
                                        validationError = null
                                        showCategoryDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 4. TANGGAL SELECTOR (Opens Real Calendar Picker)
                    Text(
                        text = "Tanggal",
                        fontSize = 12.sp,
                        color = DompetKuColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, DompetKuColors.FieldBorder, RoundedCornerShape(14.dp))
                            .clickable { showDateDialog = true }
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$selectedDay ${monthNameFull(selectedMonth)} $selectedYear",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DompetKuColors.TextPrimary
                        )
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = "Pilih tanggal",
                            tint = DompetKuColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 5. CATATAN INPUT
                    Text(
                        text = "Catatan",
                        fontSize = 12.sp,
                        color = DompetKuColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val notePlaceholder = if (selectedType == TransactionType.EXPENSE) {
                        "Untuk apa pengeluaran ini?"
                    } else {
                        "Dari orang tua"
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (selectedType == TransactionType.EXPENSE) 72.dp else 54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, DompetKuColors.FieldBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.TopStart
                    ) {
                        BasicTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            textStyle = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = DompetKuColors.TextPrimary
                            ),
                            cursorBrush = SolidColor(DompetKuColors.ActiveChipPink),
                            modifier = Modifier.fillMaxSize(),
                            decorationBox = { innerTextField ->
                                if (notesText.isEmpty()) {
                                    Text(
                                        text = notePlaceholder,
                                        fontSize = 13.sp,
                                        color = DompetKuColors.TextMuted
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }

                    // 6. FOTO STRUK UPLOAD (Shown in Expense / Edit mode)
                    if (selectedType == TransactionType.EXPENSE || isEdit) {
                        Spacer(modifier = Modifier.height(18.dp))

                        Surface(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            shape = RoundedCornerShape(16.dp),
                            color = DompetKuColors.UploadBoxPink,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Image,
                                        contentDescription = "Foto struk",
                                        tint = DompetKuColors.ActiveChipPink,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = receiptFileName ?: "Tambahkan foto struk",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DompetKuColors.DeleteButtonText
                                        )
                                        Text(
                                            text = "Opsional · JPG atau PNG",
                                            fontSize = 11.sp,
                                            color = DompetKuColors.TextSecondary
                                        )
                                    }
                                }

                                if (receiptUri != null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    AsyncImage(
                                        model = receiptUri,
                                        contentDescription = "Preview struk",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(110.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }

                    // VALIDATION ERROR MESSAGE
                    if (validationError != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFFE5EC),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = validationError!!,
                                color = DompetKuColors.ExpenseHighlightRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // BOTTOM SUBMIT BUTTON
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            DompetKuPrimaryButton(
                text = submitButtonText,
                onClick = {
                    if (parsedAmount <= 0L) {
                        validationError = "Nominal wajib diisi dan harus lebih dari Rp0."
                        return@DompetKuPrimaryButton
                    }
                    val category = selectedCategory
                    if (category == null) {
                        validationError = "Silakan pilih kategori terlebih dahulu."
                        return@DompetKuPrimaryButton
                    }
                    if (selectedDay !in 1..31) {
                        validationError = "Tanggal tidak valid."
                        return@DompetKuPrimaryButton
                    }

                    val finalTitle = when {
                        isEdit && existingTransaction != null && notesText == existingTransaction.notes -> {
                            existingTransaction.title
                        }
                        notesText.isNotBlank() -> notesText
                        selectedType == TransactionType.INCOME && category == TransactionCategory.UANG_BULANAN -> "Kiriman orang tua"
                        else -> category.displayName
                    }

                    if (isEdit && existingTransaction != null) {
                        onSaveEdit(
                            existingTransaction.id,
                            selectedType,
                            finalTitle,
                            parsedAmount,
                            category,
                            selectedDay,
                            selectedMonth,
                            selectedYear,
                            notesText,
                            receiptUri,
                            receiptFileName
                        )
                    } else {
                        onSaveNew(
                            selectedType,
                            finalTitle,
                            parsedAmount,
                            category,
                            selectedDay,
                            selectedMonth,
                            selectedYear,
                            notesText,
                            receiptUri,
                            receiptFileName
                        )
                    }
                }
            )
        }
    }
}
