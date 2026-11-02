
package com.example.kostliv.feature.splitbill

import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PartRose = Color(0xFFE48AA8)
private val PartPeach = Color(0xFFF4AA8A)
private val PartSoftPink = Color(0xFFFBE1E8)
private val PartBackground = Color(0xFFFFF3F0)
private val PartDark = Color(0xFF493B45)
private val PartMuted = Color(0xFF8E8289)
private val PartMagenta = Color(0xFFB04A70)
private val PartDanger = Color(0xFFFF4D5E)

private val PartConfirmStart = Color(0xFFDC7A9C)
private val PartConfirmEnd = Color(0xFFF0A88C)

private data class PartAvatarStyle(
    val background: Color,
    val text: Color
)

private val PartAvatarStyles = listOf(
    PartAvatarStyle(Color(0xFFFBE0E8), Color(0xFFA04768)),
    PartAvatarStyle(Color(0xFFFFE5D9), Color(0xFFA04768)),
    PartAvatarStyle(Color(0xFFFFF1CD), Color(0xFFA04768))
)

@Composable
fun ParticipantsScreen(
    currentUserName: String,
    onBackClick: () -> Unit,
    onConfirmClick: (List<String>, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Nama pengguna yang sedang login.
    val selfName = currentUserName.trim().ifBlank { "Pengguna" }

    // Pengguna yang login otomatis menjadi anggota pertama.
    val participants = remember(selfName) {
        mutableStateListOf(selfName, "Andi", "Santi")
    }

    var payerName by remember(selfName) {
        mutableStateOf(selfName)
    }

    var inputName by remember { mutableStateOf("") }
    var inputFocused by remember { mutableStateOf(false) }
    var showPayerMenu by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun addParticipant(nameInput: String = inputName) {
        val name = nameInput.trim()

        when {
            name.isBlank() -> {
                errorMessage = "Masukkan nama anggota terlebih dahulu."
            }

            participants.any { it.equals(name, ignoreCase = true) } -> {
                errorMessage = "Anggota sudah ditambahkan."
            }

            else -> {
                participants.add(name)
                inputName = ""
                errorMessage = null
            }
        }
    }

    // Membuka pemilih kontak bawaan Android.
    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { contactUri ->

        if (contactUri != null) {
            val contactName = context.contentResolver.query(
                contactUri,
                arrayOf(ContactsContract.Contacts.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(
                        ContactsContract.Contacts.DISPLAY_NAME
                    )
                    if (index >= 0) cursor.getString(index) else null
                } else {
                    null
                }
            }

            if (!contactName.isNullOrBlank()) {
                addParticipant(contactName)
            } else {
                errorMessage = "Nama kontak tidak dapat dibaca."
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PartBackground)
    ) {

        // HEADER
        val statusTop = WindowInsets.statusBars
            .asPaddingValues()
            .calculateTopPadding()

        Box(modifier = Modifier.fillMaxWidth()) {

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
                            listOf(PartRose, PartPeach)
                        )
                    )
            )

            Column(
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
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
                            tint = PartRose,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Text(
                        text = "Pilih Anggota",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Siapa saja yang ikut split bill kali ini?",
                    fontSize = 13.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                // KARTU PENERIMA PEMBAYARAN
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Bayar ke siapa?",
                                fontSize = 12.sp,
                                color = PartMuted
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvatarBubble(
                                    name = payerName,
                                    colorIndex = participants.indexOf(payerName),
                                    size = 42.dp,
                                    isSelf = payerName == selfName
                                )

                                Spacer(modifier = Modifier.width(14.dp))

                                Column {
                                    Text(
                                        text = if (payerName == selfName) {
                                            "$payerName (Anda)"
                                        } else {
                                            payerName
                                        },
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PartDark
                                    )

                                    Spacer(modifier = Modifier.height(3.dp))

                                    Text(
                                        text = if (payerName == selfName) {
                                            "Penanggung jawab bayar"
                                        } else {
                                            "Penerima pembayaran"
                                        },
                                        fontSize = 11.sp,
                                        color = PartMuted
                                    )
                                }
                            }
                        }

                        Box {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(PartSoftPink)
                                    .clickable {
                                        showPayerMenu = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Ubah penerima",
                                    tint = PartMagenta
                                )
                            }

                            StyledMenu(
                                expanded = showPayerMenu,
                                onDismiss = {
                                    showPayerMenu = false
                                }
                            ) {
                                Text(
                                    text = "Pilih penerima pembayaran",
                                    fontSize = 11.sp,
                                    color = PartMuted,
                                    modifier = Modifier.padding(
                                        horizontal = 16.dp,
                                        vertical = 8.dp
                                    )
                                )

                                participants.forEachIndexed { index, name ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                AvatarBubble(
                                                    name = name,
                                                    colorIndex = index,
                                                    size = 32.dp,
                                                    isSelf = name == selfName
                                                )

                                                Spacer(
                                                    modifier = Modifier.width(12.dp)
                                                )

                                                Text(
                                                    text = if (name == selfName) {
                                                        "$name (Anda)"
                                                    } else {
                                                        name
                                                    },
                                                    fontSize = 14.sp,
                                                    color = PartDark
                                                )
                                            }
                                        },
                                        trailingIcon = {
                                            if (name == payerName) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Dipilih",
                                                    tint = PartRose
                                                )
                                            }
                                        },
                                        onClick = {
                                            payerName = name
                                            showPayerMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // KONTEN
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(27.dp))

            // INPUT TAMBAH ANGGOTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val fieldShape = RoundedCornerShape(16.dp)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(fieldShape)
                        .background(Color.White)
                        .border(
                            1.5.dp,
                            if (inputFocused) PartRose else Color.Transparent,
                            fieldShape
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicTextField(
                        value = inputName,
                        onValueChange = {
                            inputName = it
                            errorMessage = null
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 13.sp,
                            color = PartDark
                        ),
                        cursorBrush = SolidColor(PartRose),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                addParticipant()
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .onFocusChanged {
                                inputFocused = it.isFocused
                            },
                        decorationBox = { innerTextField ->
                            Box(
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (inputName.isEmpty()) {
                                    Text(
                                        text = "Ketik nama manual",
                                        fontSize = 12.sp,
                                        color = PartMuted
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(fieldShape)
                        .background(PartSoftPink)
                        .clickable {
                            addParticipant()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah anggota",
                        tint = PartRose,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            errorMessage?.let {
                Text(
                    text = it,
                    fontSize = 11.sp,
                    color = PartDanger,
                    modifier = Modifier.padding(
                        start = 4.dp,
                        top = 6.dp
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // TAMBAH DARI KONTAK
            val contactShape = RoundedCornerShape(16.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(contactShape)
                    .background(Color.White)
                    .border(1.dp, PartRose, contactShape)
                    .clickable {
                        contactPickerLauncher.launch(null)
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Contacts,
                    contentDescription = null,
                    tint = PartMagenta,
                    modifier = Modifier.size(18.dp)
                )

                Text(
                    text = "Tambah dari Kontak",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PartMagenta,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Anggota Terpilih",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PartDark
            )

            Spacer(modifier = Modifier.height(18.dp))

            // DAFTAR ANGGOTA
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(
                    items = participants.toList(),
                    key = { it }
                ) { name ->
                    ParticipantCard(
                        name = name,
                        colorIndex = participants.indexOf(name),
                        isPayer = name == payerName,
                        isSelf = name == selfName,
                        onMakePayer = {
                            payerName = name
                        },
                        onRemove = {
                            if (name != selfName) {
                                participants.remove(name)

                                if (payerName == name) {
                                    payerName = selfName
                                }
                            }
                        }
                    )
                }
            }
        }

        // TOMBOL KONFIRMASI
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
                        listOf(PartConfirmStart, PartConfirmEnd)
                    )
                )
                .clickable {
                    if (participants.size < 2) {
                        errorMessage = "Tambahkan minimal satu anggota lain."
                    } else {
                        onConfirmClick(
                            participants.toList(),
                            payerName
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Konfirmasi Anggota",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun StyledMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.widthIn(min = 230.dp),
        shape = RoundedCornerShape(20.dp),
        containerColor = Color.White,
        tonalElevation = 0.dp,
        shadowElevation = 10.dp,
        content = content
    )
}

@Composable
private fun AvatarBubble(
    name: String,
    colorIndex: Int,
    size: Dp,
    isSelf: Boolean = false
) {
    val style = PartAvatarStyles[
        colorIndex.coerceAtLeast(0) % PartAvatarStyles.size
    ]

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(style.background),
        contentAlignment = Alignment.Center
    ) {
        if (isSelf) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                tint = style.text,
                modifier = Modifier.size(size * 0.58f)
            )
        } else {
            Text(
                text = name.firstOrNull()?.uppercase() ?: "?",
                fontSize = (size.value * 0.35f).sp,
                fontWeight = FontWeight.Bold,
                color = style.text
            )
        }
    }
}

@Composable
private fun ParticipantCard(
    name: String,
    colorIndex: Int,
    isPayer: Boolean,
    isSelf: Boolean,
    onMakePayer: () -> Unit,
    onRemove: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Box {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    menuOpen = true
                },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 14.dp,
                        vertical = 14.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarBubble(
                    name = name,
                    colorIndex = colorIndex,
                    size = 40.dp,
                    isSelf = isSelf
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (isSelf) {
                            "$name (Anda)"
                        } else {
                            name
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PartDark
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (isPayer) {
                            "Penanggung jawab bayar"
                        } else {
                            "Telah ditambahkan"
                        },
                        fontSize = 11.sp,
                        color = PartMuted
                    )
                }

                if (isPayer) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Penerima pembayaran",
                        tint = PartRose,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        StyledMenu(
            expanded = menuOpen,
            onDismiss = {
                menuOpen = false
            }
        ) {
            if (!isPayer) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Jadikan penerima pembayaran",
                            fontSize = 13.sp,
                            color = PartDark
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = PartRose
                        )
                    },
                    onClick = {
                        menuOpen = false
                        onMakePayer()
                    }
                )
            }

            // Pengguna yang sedang login tidak boleh dihapus.
            if (!isSelf) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Hapus anggota",
                            fontSize = 13.sp,
                            color = PartDanger
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = PartDanger
                        )
                    },
                    onClick = {
                        menuOpen = false
                        onRemove()
                    }
                )
            }
        }
    }
}
