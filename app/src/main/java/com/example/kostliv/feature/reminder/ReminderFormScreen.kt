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
import androidx.compose.foundation.clickable
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderFormScreen(
    reminderId: String? = null,          // null = tambah baru, ada isi = edit
    onBack: () -> Unit = {},
    onSaved: () -> Unit = {},
    viewModel: ReminderViewModel = viewModel()
) {
    val existing = remember(reminderId) { reminderId?.let { viewModel.getReminder(it) } }
    val isEdit = existing != null
    val context = LocalContext.current

    var title by remember { mutableStateOf(existing?.title ?: "") }
    var type by remember { mutableStateOf(existing?.type ?: ReminderType.TAGIHAN) }
    var date by remember { mutableStateOf(existing?.date ?: "10 November 2026") }
    var showDatePicker by remember { mutableStateOf(false) }
    var time by remember { mutableStateOf(existing?.time ?: "08.00") }
    var showTimePicker by remember {
        mutableStateOf(false)
    }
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

                Box {
                    FormField(
                        value = date,
                        onValueChange = {},
                        placeholder = "Pilih tanggal",
                        trailing = {
                            Icon(
                                Icons.Default.DateRange,
                                null,
                                tint = ReminderColors.MutedPink
                            )
                        }
                    )

                    // Menangkap klik pada kolom tanggal
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable {
                                showDatePicker = true
                            }
                    )
                }

                if (showDatePicker) {
                    val datePickerState = rememberDatePickerState()

                    DatePickerDialog(
                        onDismissRequest = {
                            showDatePicker = false
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    datePickerState.selectedDateMillis?.let { millis ->
                                        val selectedDate = java.time.Instant
                                            .ofEpochMilli(millis)
                                            .atZone(java.time.ZoneOffset.UTC)
                                            .toLocalDate()

                                        date = selectedDate.format(
                                            java.time.format.DateTimeFormatter.ofPattern(
                                                "dd MMMM yyyy",
                                                java.util.Locale("id", "ID")
                                            )
                                        )
                                    }

                                    showDatePicker = false
                                }
                            ) {
                                Text("Pilih")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    showDatePicker = false
                                }
                            ) {
                                Text("Batal")
                            }
                        }
                    ) {
                        DatePicker(state = datePickerState)
                    }
                }

                FieldLabel("Jam")

                Box {
                    FormField(
                        value = time,
                        onValueChange = {},
                        placeholder = "Pilih jam",
                        trailing = {
                            Text(
                                "WIB",
                                color = ReminderColors.MutedPink,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                        }
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable {
                                showTimePicker = true
                            }
                    )
                }

                if (showTimePicker) {
                    val timePickerState = rememberTimePickerState(
                        initialHour = 8,
                        initialMinute = 0,
                        is24Hour = true
                    )

                    AlertDialog(
                        onDismissRequest = {
                            showTimePicker = false
                        },
                        title = {
                            Text("Pilih Jam")
                        },
                        text = {
                            TimePicker(state = timePickerState)
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    time = String.format(
                                        java.util.Locale.US,
                                        "%02d.%02d",
                                        timePickerState.hour,
                                        timePickerState.minute
                                    )
                                    showTimePicker = false
                                }
                            ) {
                                Text("Pilih")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    showTimePicker = false
                                }
                            ) {
                                Text("Batal")
                            }
                        }
                    )
                }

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
                    android.util.Log.d("ReminderDebug", "Tombol Simpan diklik")

                    if (title.isBlank()) {
                        titleError = true
                    } else {
                        android.util.Log.d("ReminderDebug", "Validasi judul berhasil")

                        val result = Reminder(
                            id = existing?.id ?: "",
                            title = title.trim(),
                            type = type,
                            date = date,
                            time = time,
                            repeat = repeat,
                            amount = if (type == ReminderType.TAGIHAN) amount.toLongOrNull() else null,
                            isActive = notifOn
                        )
                        android.util.Log.d("ReminderDebug", "isEdit = $isEdit")

                        if (isEdit) {
                            android.util.Log.d("ReminderDebug", "Masuk updateReminder")
                            viewModel.updateReminder(result) {
                                ReminderScheduler.schedule(context, result)
                                onSaved()
                            }
                        } else {
                            android.util.Log.d("ReminderDebug", "Masuk addReminder")
                            viewModel.addReminder(result) { savedReminder ->
                                ReminderScheduler.schedule(context, savedReminder)
                                onSaved()
                            }
                        }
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
    ReminderFormScreen(reminderId = "preview-1")
}