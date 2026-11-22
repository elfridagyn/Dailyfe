package com.example.kostliv.feature.reminder

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ReminderFormScreen(
    reminderId: Int? = null,          // null = tambah baru, ada isi = edit
    onBack: () -> Unit = {},
    onSaved: () -> Unit = {},
    viewModel: ReminderViewModel = viewModel()
) {
    val existing = remember(reminderId) { reminderId?.let { viewModel.getReminder(it) } }
    val isEdit = existing != null

    var title by remember { mutableStateOf(existing?.title ?: "") }
    var type by remember { mutableStateOf(existing?.type ?: ReminderType.TAGIHAN) }
    var date by remember { mutableStateOf(existing?.date ?: "10 November 2026") }
    var time by remember { mutableStateOf(existing?.time ?: "08.00") }
    var repeat by remember { mutableStateOf(existing?.repeat ?: ReminderRepeat.SEKALI) }
    var amount by remember { mutableStateOf(existing?.amount?.toString() ?: "") }
    var notifOn by remember { mutableStateOf(existing?.isActive ?: true) }
    var titleError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReminderColors.Background)
    ) {
        FormHeader(
            title = if (isEdit) "Edit pengingat" else "Pengingat baru",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(28.dp), clip = false)
                    .background(Color.White, RoundedCornerShape(28.dp))
                    .padding(20.dp)
            ) {
                FieldLabel("Judul", topPadding = 0)
                FormField(
                    value = title,
                    onValueChange = { title = it; titleError = false },
                    placeholder = "Apa yang perlu diingat?",
                    isError = titleError
                )
                if (titleError) {
                    Text("Judul tidak boleh kosong", color = Color(0xFFD32F2F), fontSize = 12.sp)
                }

                Spacer(Modifier.height(16.dp))
                OptionRow(
                    options = listOf("Kegiatan", "Tagihan"),
                    selectedIndex = if (type == ReminderType.KEGIATAN) 0 else 1,
                    onSelect = { type = if (it == 0) ReminderType.KEGIATAN else ReminderType.TAGIHAN }
                )

                FieldLabel("Tanggal")
                // Sementara berupa teks. Nanti bisa diganti DatePicker.
                FormField(
                    value = date,
                    onValueChange = { date = it },
                    placeholder = "Pilih tanggal",
                    trailing = { Icon(Icons.Default.DateRange, null, tint = ReminderColors.MutedPink) }
                )

                FieldLabel("Jam")
                // Sementara berupa teks. Nanti bisa diganti TimePicker.
                FormField(
                    value = time,
                    onValueChange = { time = it },
                    placeholder = "08.00",
                    trailing = { Text("WIB", color = ReminderColors.MutedPink, fontSize = 13.sp, modifier = Modifier.padding(end = 12.dp)) }
                )

                FieldLabel("Ulangi")
                OptionRow(
                    options = ReminderRepeat.values().map { it.label },
                    selectedIndex = repeat.ordinal,
                    onSelect = { repeat = ReminderRepeat.values()[it] }
                )

                if (type == ReminderType.TAGIHAN) {
                    FieldLabel("Nominal tagihan")
                    FormField(
                        value = amount,
                        onValueChange = { new -> amount = new.filter { it.isDigit() } },
                        placeholder = "Contoh: 750000",
                        keyboardType = KeyboardType.Number
                    )
                }

                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Aktifkan notifikasi",
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ReminderColors.DarkPlum
                    )
                    Switch(
                        checked = notifOn,
                        onCheckedChange = { notifOn = it },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = ReminderColors.DeepRose,
                            checkedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFEBDDE2),
                            uncheckedThumbColor = Color.White,
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }
            }
        }

        // Tombol simpan
        Box(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .fillMaxWidth()
                .height(56.dp)
                .background(
                    Brush.horizontalGradient(listOf(ReminderColors.DeepRose, ReminderColors.Peach)),
                    RoundedCornerShape(28.dp)
                )
                .clickable {
                    if (title.isBlank()) {
                        titleError = true
                    } else {
                        val result = Reminder(
                            id = existing?.id ?: 0,
                            title = title.trim(),
                            type = type,
                            date = date,
                            time = time,
                            repeat = repeat,
                            amount = if (type == ReminderType.TAGIHAN) amount.toLongOrNull() else null,
                            isActive = notifOn
                        )
                        if (isEdit) viewModel.updateReminder(result) else viewModel.addReminder(result)
                        onSaved()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text("Simpan pengingat", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun FormHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(ReminderColors.RosePink, ReminderColors.Peach)),
                RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = "Kembali",
                tint = ReminderColors.RosePink,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.width(16.dp))
        Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FieldLabel(text: String, topPadding: Int = 16) {
    Text(
        text,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = ReminderColors.MutedPink,
        modifier = Modifier.padding(top = topPadding.dp, bottom = 8.dp)
    )
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = ReminderColors.MutedPink) },
        singleLine = true,
        isError = isError,
        shape = RoundedCornerShape(20.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        trailingIcon = trailing,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ReminderColors.DeepRose,
            unfocusedBorderColor = Color(0xFFE5E7EB),
            focusedTextColor = ReminderColors.DarkPlum,
            unfocusedTextColor = ReminderColors.DarkPlum,
            cursorColor = ReminderColors.DeepRose
        )
    )
}

@Composable
private fun OptionRow(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .background(
                        if (selected) ReminderColors.DeepRose else Color.Transparent,
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (selected) Color.White else ReminderColors.MutedPink,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Pengingat baru")
@Composable
private fun ReminderFormNewPreview() {
    ReminderFormScreen()
}

@Preview(showBackground = true, name = "Edit pengingat")
@Composable
private fun ReminderFormEditPreview() {
    ReminderFormScreen(reminderId = 1)
}