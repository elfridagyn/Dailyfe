
package com.example.kostliv.feature.splitbill

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.focus.onFocusChanged
import kotlinx.coroutines.delay
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import kotlinx.coroutines.launch
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import com.example.kostliv.feature.dompetku.components.RealCalendarDatePickerDialog
import java.util.Calendar
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ==================== MODEL ====================

data class ManualSplitShare(
    val name: String,
    val amount: Long
)

data class ManualSplitResult(
    val title: String,
    val date: String,
    val totalAmount: Long,
    val shares: List<ManualSplitShare>,
    val isCustom: Boolean = false,
    val payer: String? = null
)

// ==================== COLORS ====================

private val RosePink = Color(0xFFE48AA8)
private val Peach = Color(0xFFF4AA8A)
private val BackgroundPink = Color(0xFFFFF7F5)
private val DarkPlum = Color(0xFF493B45)
private val MutedGray = Color(0xFF8E8289)
private val ActivePink = Color(0xFFCE6F8F)
private val AmountPink = Color(0xFFC9607F)
private val ErrorRed = Color(0xFFD64545)

private val HeaderBrush =
    Brush.verticalGradient(listOf(RosePink, Peach))

private val ConfirmBrush =
    Brush.horizontalGradient(
        listOf(Color(0xFFDC7A9C), Color(0xFFF0A88C))
    )

private data class ManualAvatarStyle(
    val background: Color,
    val text: Color
)

private val ManualAvatarStyles = listOf(
    ManualAvatarStyle(Color(0xFFFBE0E8), Color(0xFFA04768)),
    ManualAvatarStyle(Color(0xFFFFE5D9), Color(0xFFA04768)),
    ManualAvatarStyle(Color(0xFFFFF1CD), Color(0xFFA04768))
)

// ==================== STATE ====================

private enum class SplitMode(val label: String) {
    Equal("Bagi Rata"),
    Custom("Tentukan Nominal")
}

private data class Member(
    val id: Long,
    val name: String
)

private class ManualSplitState(
    initialMembers: List<String>,
    initialResult: ManualSplitResult? = null
) {
    private var nextId = 0L

    var title by mutableStateOf(
        initialResult?.title ?: ""
    )

    var totalDigits by mutableStateOf(
        initialResult?.totalAmount
            ?.takeIf { it > 0L }
            ?.toString()
            ?: ""
    )

    var mode by mutableStateOf(
        if (initialResult?.isCustom == true) {
            SplitMode.Custom
        } else {
            SplitMode.Equal
        }
    )

    val members = mutableStateListOf<Member>()
    val customDigits = mutableStateMapOf<Long, String>()

    var payer by mutableStateOf(
        initialResult?.payer
            ?: initialMembers.firstOrNull { it.isNotBlank() }
            ?: ""
    )

    init {
        val savedShares = initialResult?.shares

        if (!savedShares.isNullOrEmpty()) {
            savedShares.forEach { share ->
                val member = Member(nextId++, share.name)
                members.add(member)
                customDigits[member.id] = share.amount.toString()
            }
        } else {
            initialMembers
                .filter { it.isNotBlank() }
                .distinctBy { it.lowercase() }
                .forEach {
                    members.add(Member(nextId++, it))
                }
        }

        if (payer.isBlank() && members.isNotEmpty()) {
            payer = members.first().name
        }
    }

    val totalAmount: Long
        get() = totalDigits.toLongOrNull() ?: 0L

    val shares: List<Long>
        get() = when (mode) {
            SplitMode.Equal ->
                equalShares(totalAmount, members.size)

            SplitMode.Custom ->
                members.map {
                    customDigits[it.id]?.toLongOrNull() ?: 0L
                }
        }

    val distributed: Long
        get() = shares.sum()

    val remaining: Long
        get() = totalAmount - distributed

    val canConfirm: Boolean
        get() =
            title.isNotBlank() &&
                    totalAmount > 0L &&
                    members.isNotEmpty() &&
                    remaining == 0L &&
                    payer.isNotBlank()

    fun selectMode(newMode: SplitMode) {
        if (newMode == mode) return

        if (newMode == SplitMode.Custom) {
            val equal = equalShares(totalAmount, members.size)

            members.forEachIndexed { index, member ->
                customDigits[member.id] =
                    equal.getOrElse(index) { 0L }.toString()
            }
        }

        mode = newMode
    }

    fun addMember(name: String): Boolean {
        val clean = name.trim()

        if (clean.isBlank()) return false

        if (members.any {
                it.name.equals(clean, ignoreCase = true)
            }
        ) {
            return false
        }

        val newMember = Member(nextId++, clean)
        members.add(newMember)

        if (payer.isBlank()) {
            payer = clean
        }

        if (mode == SplitMode.Custom) {
            val equal = equalShares(totalAmount, members.size)

            members.forEachIndexed { index, member ->
                customDigits[member.id] =
                    equal.getOrElse(index) { 0L }.toString()
            }
        }

        return true
    }

    fun removeMember(id: Long) {
        val removedMember = members.find { it.id == id }
        members.removeAll { it.id == id }
        customDigits.remove(id)

        if (removedMember != null && removedMember.name.equals(payer, ignoreCase = true)) {
            payer = members.firstOrNull()?.name ?: ""
        }

        if (mode == SplitMode.Custom) {
            val equal = equalShares(totalAmount, members.size)

            members.forEachIndexed { index, member ->
                customDigits[member.id] =
                    equal.getOrElse(index) { 0L }.toString()
            }
        }
    }
}
private fun equalShares(
    total: Long,
    count: Int
): List<Long> {
    if (count <= 0) return emptyList()

    val base = total / count
    val remainder = (total % count).toInt()

    return List(count) { index ->
        base + if (index < remainder) 1 else 0
    }
}

// ==================== SCREEN ====================

@Composable
fun CalculateManualScreen(
    onBackClick: () -> Unit,
    onConfirm: (ManualSplitResult) -> Unit,
    modifier: Modifier = Modifier,
    initialMembers: List<String> = emptyList(),
    initialResult: ManualSplitResult? = null,
    date: String = remember { todayLabel() }
) {
    val context = LocalContext.current

    val state = remember(initialMembers, initialResult) {
        ManualSplitState(
            initialMembers = initialMembers,
            initialResult = initialResult
        )
    }

    var selectedDate by remember {
        mutableStateOf(initialResult?.date ?: date)
    }

    var showDatePickerDialog by remember { mutableStateOf(false) }

    if (showDatePickerDialog) {
        val cal = Calendar.getInstance().apply {
            try {
                val parsed = SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("id-ID")).parse(selectedDate)
                if (parsed != null) time = parsed
            } catch (_: Exception) {}
        }

        RealCalendarDatePickerDialog(
            initialDay = cal.get(Calendar.DAY_OF_MONTH),
            initialMonth = cal.get(Calendar.MONTH) + 1,
            initialYear = cal.get(Calendar.YEAR),
            titleText = null,
            onDismiss = { showDatePickerDialog = false },
            onConfirm = { day, month, year ->
                val newCal = Calendar.getInstance().apply {
                    set(year, month - 1, day)
                }
                selectedDate = SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("id-ID")).format(newCal.time)
                showDatePickerDialog = false
            }
        )
    }

    var showAddDialog by remember {
        mutableStateOf(false)
    }
    var duplicateNameError by remember {
        mutableStateOf(false)
    }

    val contactPickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickContact()
        ) { contactUri ->

            if (contactUri != null) {
                val contactName =
                    context.contentResolver.query(
                        contactUri,
                        arrayOf(
                            ContactsContract.Contacts.DISPLAY_NAME
                        ),
                        null,
                        null,
                        null
                    )?.use { cursor ->

                        if (cursor.moveToFirst()) {
                            val index = cursor.getColumnIndex(
                                ContactsContract.Contacts.DISPLAY_NAME
                            )

                            if (index >= 0) {
                                cursor.getString(index)
                            } else null
                        } else null
                    }

                if (!contactName.isNullOrBlank()) {
                    state.addMember(contactName)
                }
            }
        }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPink)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(
                    RoundedCornerShape(
                        bottomStart = 40.dp,
                        bottomEnd = 40.dp
                    )
                )
                .background(HeaderBrush)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            ManualHeader(
                onBackClick = onBackClick
            )

            // BAGIAN ATAS: TETAP
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BillFormCard(
                    title = state.title,
                    onTitleChange = {
                        state.title = it.take(40)
                    },
                    date = selectedDate,
                    onDateClick = { showDatePickerDialog = true },
                    amountDigits = state.totalDigits,
                    onAmountChange = {
                        state.totalDigits = it
                            .filter(Char::isDigit)
                            .take(12)
                            .trimStart('0')
                    }
                )
            }

            // BAGIAN MULAI DARI TAMBAH ANGGOTA: SCROLL
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 12.dp,
                    bottom = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    MembersSection(
                        members = state.members,
                        onAddClick = {
                            showAddDialog = true
                        },
                        onContactClick = {
                            contactPickerLauncher.launch(null)
                        },
                        onRemove = state::removeMember
                    )
                }

                item {
                    PayerSection(
                        payer = state.payer,
                        members = state.members,
                        onPayerChange = { newPayer ->
                            state.payer = newPayer
                        }
                    )
                }

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionTitle(
                            text = "Rincian Split Bill",
                            modifier = Modifier.padding(top = 12.dp)
                        )

                        SplitModeToggle(
                            selected = state.mode,
                            onSelect = state::selectMode
                        )
                    }
                }

                if (state.members.isEmpty()) {
                    item {
                        Text(
                            text = "Tambahkan anggota untuk mulai membagi tagihan.",
                            fontSize = 12.sp,
                            color = MutedGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        )
                    }
                } else {
                    itemsIndexed(
                        items = state.members,
                        key = { _, member -> member.id }
                    ) { index, member ->
                        MemberShareRow(
                            name = member.name,
                            mode = state.mode,
                            amount = state.shares.getOrElse(index) { 0L },
                            customDigits = state.customDigits[member.id].orEmpty(),
                            onCustomChange = { input ->
                                state.customDigits[member.id] =
                                    input.filter(Char::isDigit)
                                        .take(12)
                                        .trimStart('0')
                            }
                        )
                    }
                }
            }

            ConfirmBar(
                distributed = state.distributed,
                remaining = state.remaining,
                showMismatch =
                    state.totalAmount > 0 && state.members.isNotEmpty(),
                enabled = state.canConfirm,
                onConfirm = {
                    onConfirm(
                        ManualSplitResult(
                            title = state.title.trim(),
                            date = selectedDate,
                            totalAmount = state.totalAmount,
                            shares = state.members.mapIndexed { index, member ->
                                ManualSplitShare(
                                    name = member.name,
                                    amount = state.shares[index]
                                )
                            },
                            isCustom = state.mode == SplitMode.Custom,
                            payer = state.payer.ifBlank { state.members.firstOrNull()?.name }
                        )
                    )
                }
            )
        }
    }

    if (showAddDialog) {
        AddMemberDialog(
            duplicateNameError = duplicateNameError,
            onDismiss = {
                showAddDialog = false
                duplicateNameError = false
            },
            onAdd = { name ->
                val added = state.addMember(name)

                if (added) {
                    showAddDialog = false
                    duplicateNameError = false
                } else {
                    duplicateNameError = true
                }
            }
        )
    }
}

// ==================== HEADER ====================

@Composable
private fun ManualHeader(
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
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
                    .clickable(
                        role = Role.Button,
                        onClick = onBackClick
                    ),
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
                text = "Hitung Manual",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Sesuaikan cara pembagian tagihanmu",
            fontSize = 13.sp,
            color = Color.White
        )
    }
}

// ==================== FORM TAGIHAN ====================

@Composable
private fun BillFormCard(
    title: String,
    onTitleChange: (String) -> Unit,
    date: String,
    onDateClick: () -> Unit,
    amountDigits: String,
    onAmountChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 20.dp,
                vertical = 18.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            FormField(label = "Nama tagihan") {
                PlainTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    placeholder = "Nama Tagihan",
                    textStyle = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            FormField(label = "TANGGAL") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFF0F5))
                        .clickable(onClick = onDateClick)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = date,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    )
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Pilih Tanggal",
                        tint = RosePink,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            FormField(label = "Jumlah tagihan") {
                PlainTextField(
                    value = amountDigits,
                    onValueChange = onAmountChange,
                    placeholder = "Rp0",
                    textStyle = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    visualTransformation = RupiahVisualTransformation,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun FormField(
    label: String,
    content: @Composable () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MutedGray
        )

        content()
    }
}

// ==================== PENANGGUNG JAWAB BAYAR ====================

@Composable
private fun PayerSection(
    payer: String,
    members: List<Member>,
    onPayerChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SectionTitle(text = "Penanggung Jawab Bayar")

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = members.isNotEmpty()) {
                            expanded = true
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val selectedIndex = members.indexOfFirst { it.name.equals(payer, ignoreCase = true) }
                        val avatarStyle = if (selectedIndex >= 0) {
                            ManualAvatarStyles[selectedIndex % ManualAvatarStyles.size]
                        } else {
                            ManualAvatarStyle(Color(0xFFFBE0E8), Color(0xFFA04768))
                        }
                        val initial = payer.firstOrNull()?.uppercase() ?: "?"

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (payer.isNotBlank()) avatarStyle.background else Color(0xFFFFF0F5)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (payer.isNotBlank()) {
                                Text(
                                    text = initial,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = avatarStyle.text
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MutedGray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "Bayar ke siapa?",
                                fontSize = 11.sp,
                                color = MutedGray
                            )
                            Text(
                                text = if (payer.isNotBlank()) payer else "Pilih anggota",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlum
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF0F5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Pilih penanggung jawab",
                            tint = RosePink
                        )
                    }
                }

                DropdownMenu(
                    expanded = expanded && members.isNotEmpty(),
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    Text(
                        text = "Pilih penerima pembayaran",
                        fontSize = 11.sp,
                        color = MutedGray,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    members.forEachIndexed { index, member ->
                        val style = ManualAvatarStyles[index % ManualAvatarStyles.size]
                        val isSelected = member.name.equals(payer, ignoreCase = true)
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(style.background),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = member.name.firstOrNull()?.uppercase() ?: "?",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = style.text
                                        )
                                    }

                                    Text(
                                        text = member.name,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = DarkPlum
                                    )
                                }
                            },
                            trailingIcon = {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Dipilih",
                                        tint = ActivePink
                                    )
                                }
                            },
                            onClick = {
                                onPayerChange(member.name)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

// ==================== ANGGOTA ====================

@Composable
private fun MembersSection(
    members: SnapshotStateList<Member>,
    onAddClick: () -> Unit,
    onContactClick: () -> Unit,
    onRemove: (Long) -> Unit
) {
    Column(
        modifier = Modifier.padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle(text = "Tambah Anggota")

            Text(
                text = "Kontak",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = RosePink,
                modifier = Modifier
                    .clickable(
                        role = Role.Button,
                        onClick = onContactClick
                    )
                    .padding(
                        start = 8.dp,
                        end = 10.dp,
                        top = 4.dp,
                        bottom = 4.dp
                    )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            AddMemberButton(onClick = onAddClick)

            members.forEachIndexed { index, member ->
                MemberChip(
                    name = member.name,
                    style = ManualAvatarStyles[
                        index % ManualAvatarStyles.size
                    ],
                    onLongPress = {
                        onRemove(member.id)
                    }
                )
            }
        }

        if (members.isNotEmpty()) {
            Text(
                text = "Tekan lama avatar untuk menghapus anggota",
                fontSize = 11.sp,
                color = MutedGray
            )
        }
    }
}

@Composable
private fun AddMemberButton(
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .dashedCircleBorder(RosePink)
            .clickable(
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Tambah anggota",
            tint = RosePink,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun MemberChip(
    name: String,
    style: ManualAvatarStyle,
    onLongPress: () -> Unit
) {
    val initial = remember(name) {
        name.firstOrNull()?.uppercase() ?: "?"
    }

    Column(
        modifier = Modifier
            .width(56.dp)
            .pointerInput(name) {
                detectTapGestures(
                    onLongPress = {
                        onLongPress()
                    }
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(style.background),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = style.text
            )
        }

        Text(
            text = name,
            fontSize = 11.sp,
            color = MutedGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

// ==================== DIALOG TAMBAH ====================

@Composable
private fun AddMemberDialog(
    duplicateNameError: Boolean,
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var name by remember {
        mutableStateOf("")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Tambah Anggota",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPlum
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(20)
                    },
                    singleLine = true,
                    placeholder = {
                        Text("Nama anggota", color = MutedGray)
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RosePink,
                        unfocusedBorderColor = RosePink.copy(alpha = 0.5f),
                        cursorColor = RosePink,
                        focusedTextColor = DarkPlum,
                        unfocusedTextColor = DarkPlum
                    )
                )

                if (duplicateNameError) {
                    Text(
                        text = "Nama anggota sudah ditambahkan!",
                        fontSize = 12.sp,
                        color = ErrorRed,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(name)
                },
                enabled = name.isNotBlank()
            ) {
                Text(
                    text = "Tambah",
                    color = if (name.isNotBlank()) RosePink else MutedGray
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Batal",
                    color = MutedGray
                )
            }
        }
    )
}

// ==================== MODE PEMBAGIAN ====================

@Composable
private fun SplitModeToggle(
    selected: SplitMode,
    onSelect: (SplitMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
    ) {
        SplitMode.entries.forEach { mode ->
            val isSelected = mode == selected

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isSelected) ActivePink else Color.Transparent
                    )
                    .clickable(role = Role.Tab) {
                        onSelect(mode)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mode.label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSelected) Color.White else MutedGray
                )
            }
        }
    }
}

// ==================== NOMINAL ANGGOTA ====================


@Composable
private fun MemberShareRow(
    name: String,
    mode: SplitMode,
    amount: Long,
    customDigits: String,
    onCustomChange: (String) -> Unit
) {
    val bringIntoViewRequester = remember {
        BringIntoViewRequester()
    }

    val coroutineScope = rememberCoroutineScope()

        Card(
            modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkPlum,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )

            when (mode) {
                SplitMode.Equal -> {
                    Text(
                        text = formatRupiah(amount),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmountPink
                    )
                }

                SplitMode.Custom -> {
                    val textMeasurer = rememberTextMeasurer()
                    val displayAmount = if (customDigits.isEmpty()) {
                        "Rp0"
                    } else {
                        formatRupiah(customDigits.toLongOrNull() ?: 0L)
                    }

                    val textWidth = textMeasurer.measure(
                        text = AnnotatedString(displayAmount),
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    ).size.width

                    PlainTextField(
                        value = customDigits,
                        onValueChange = onCustomChange,
                        placeholder = "Rp0",
                        textStyle = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmountPink,
                            textAlign = TextAlign.End
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        visualTransformation = RupiahVisualTransformation,
                        alignEnd = true,
                        modifier = Modifier
                            .width(with(androidx.compose.ui.platform.LocalDensity.current) {
                                (textWidth + 8.dp.roundToPx()).toDp()
                            })
                            .bringIntoViewRequester(
                                bringIntoViewRequester
                            )
                            .onFocusChanged { focusState ->
                                if (focusState.isFocused) {
                                    coroutineScope.launch {
                                        delay(350)
                                        bringIntoViewRequester.bringIntoView()
                                    }
                                }
                            }
                    )
                }
            }
        }
    }
}


// ==================== KONFIRMASI ====================

@Composable
private fun ConfirmBar(
    distributed: Long,
    remaining: Long,
    showMismatch: Boolean,
    enabled: Boolean,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    topStart = 24.dp,
                    topEnd = 24.dp
                )
            )
            .background(Color.White)
            .navigationBarsPadding()
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 14.dp,
                bottom = 12.dp
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Total Pembagian",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MutedGray
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = formatRupiah(distributed),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MutedGray
            )

            if (showMismatch && remaining != 0L) {
                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = if (remaining > 0) {
                        "Kurang ${formatRupiah(remaining)}"
                    } else {
                        "Lebih ${formatRupiah(-remaining)}"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ErrorRed
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    ConfirmBrush,
                    alpha = if (enabled) 1f else 0.5f
                )
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onConfirm
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Konfirmasi Split Bill",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// ==================== COMPONENT KECIL ====================

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = DarkPlum,
        modifier = modifier
    )
}

@Composable
private fun PlainTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    alignEnd: Boolean = false
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .drawBehind {
                drawLine(
                    color = Color(0xFFCB6B8E),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            .padding(bottom = 6.dp),
        textStyle = textStyle,
        singleLine = true,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        cursorBrush = SolidColor(RosePink),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = if (alignEnd) {
                    Alignment.CenterEnd
                } else {
                    Alignment.CenterStart
                }
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = textStyle.copy(
                            color = MutedGray.copy(alpha = 0.5f)
                        )
                    )
                }

                innerTextField()
            }
        }
    )
}

// ==================== BORDER DASH ====================

private fun Modifier.dashedCircleBorder(
    color: Color
): Modifier = drawBehind {
    val stroke = 1.dp.toPx()

    drawCircle(
        color = color,
        radius = size.minDimension / 2f - stroke / 2f,
        style = Stroke(
            width = stroke,
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(10f, 8f)
            )
        )
    )
}

// ==================== RUPIAH ====================

private object RupiahVisualTransformation : VisualTransformation {

    override fun filter(
        text: AnnotatedString
    ): TransformedText {
        val digits = text.text

        val formatted = if (digits.isEmpty()) {
            ""
        } else {
            "Rp" + digits.reversed()
                .chunked(3)
                .joinToString(".")
                .reversed()
        }

        val mapping = object : OffsetMapping {

            override fun originalToTransformed(offset: Int): Int {
                if (digits.isEmpty()) return 0
                if (offset <= 0) return 2

                var count = 0

                for (i in formatted.indices) {
                    if (formatted[i].isDigit()) {
                        count++

                        if (count == offset) {
                            return i + 1
                        }
                    }
                }

                return formatted.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                return formatted
                    .take(offset.coerceIn(0, formatted.length))
                    .count { it.isDigit() }
            }
        }

        return TransformedText(
            AnnotatedString(formatted),
            mapping
        )
    }
}

// ==================== UTIL ====================

private fun todayLabel(): String {
    return SimpleDateFormat(
        "d MMMM yyyy",
        Locale.forLanguageTag("id-ID")
    ).format(Date())
}

private val RupiahFormatter: NumberFormat by lazy {
    NumberFormat.getCurrencyInstance(
        Locale.forLanguageTag("id-ID")
    ).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 0
    }
}

private fun formatRupiah(amount: Long): String {
    val formatted = synchronized(RupiahFormatter) {
        RupiahFormatter.format(amount)
    }

    return formatted.filterNot {
        it.isWhitespace()
    }
}
