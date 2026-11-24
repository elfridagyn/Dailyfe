
package screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.feature.todo.model.TodoItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val AddBackground = Color(0xFFFFF7F5)
private val AddDarkPlum = Color(0xFF493B45)
private val AddMutedPink = Color(0xFFB99DA5)
private val AddRosePink = Color(0xFFCC6D91)
private val AddBorder = Color(0xFFDDE8DF)

private val IndonesianLocale = Locale("id", "ID")

private fun parseTaskDeadline(value: String): Calendar {
    val calendar = Calendar.getInstance()

    try {
        val formatter = SimpleDateFormat(
            "d MMMM yyyy • HH.mm",
            IndonesianLocale
        )

        val parsedDate = formatter.parse(value)

        if (parsedDate != null) {
            calendar.time = parsedDate
            return calendar
        }
    } catch (_: Exception) {
        // Gunakan tanggal dan waktu sekarang jika format lama tidak cocok.
    }

    val timeParts = value.split(".")

    if (timeParts.size == 2) {
        val hour = timeParts[0].toIntOrNull()
        val minute = timeParts[1].toIntOrNull()

        if (hour != null && minute != null) {
            calendar.set(Calendar.HOUR_OF_DAY, hour)
            calendar.set(Calendar.MINUTE, minute)
        }
    }

    return calendar
}

private fun formatTaskDeadline(calendar: Calendar): String {
    val dateFormat = SimpleDateFormat(
        "d MMMM yyyy",
        IndonesianLocale
    )

    val timeFormat = SimpleDateFormat(
        "HH.mm",
        IndonesianLocale
    )

    return "${dateFormat.format(calendar.time)} • ${timeFormat.format(calendar.time)}"
}

@Composable
fun AddTaskScreen(
    onBack: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit,
    initialTask: TodoItem? = null
) {
    val context = LocalContext.current

    val isEditMode = initialTask != null

    var taskTitle by remember(initialTask?.id) {
        mutableStateOf(initialTask?.title ?: "")
    }

    var description by remember(initialTask?.id) {
        mutableStateOf(initialTask?.description ?: "")
    }

    var priority by remember(initialTask?.id) {
        mutableStateOf(initialTask?.priority ?: "Sedang")
    }

    var label by remember(initialTask?.id) {
        mutableStateOf(initialTask?.label ?: "Tugas kuliah")
    }

    var selectedDateTime by remember(initialTask?.id) {
        mutableStateOf(
            parseTaskDeadline(
                initialTask?.deadline
                    ?: initialTask?.time
                    ?: ""
            )
        )
    }

    var showLabelMenu by remember {
        mutableStateOf(false)
    }

    val deadlineText = formatTaskDeadline(selectedDateTime)

    fun openDatePicker() {
        DatePickerDialog(
            context,
            { _, year, month, day ->

                selectedDateTime = (selectedDateTime.clone() as Calendar).apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, day)
                }

                TimePickerDialog(
                    context,
                    { _, hour, minute ->

                        selectedDateTime = (selectedDateTime.clone() as Calendar).apply {
                            set(Calendar.HOUR_OF_DAY, hour)
                            set(Calendar.MINUTE, minute)
                        }
                    },
                    selectedDateTime.get(Calendar.HOUR_OF_DAY),
                    selectedDateTime.get(Calendar.MINUTE),
                    true
                ).show()
            },
            selectedDateTime.get(Calendar.YEAR),
            selectedDateTime.get(Calendar.MONTH),
            selectedDateTime.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AddBackground)
    ) {

        // HEADER GRADASI

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(192.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE58EAA),
                            Color(0xFFF4A58A)
                        )
                    ),
                    shape = RoundedCornerShape(
                        bottomStart = 36.dp,
                        bottomEnd = 36.dp
                    )
                )
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = 28.dp,
                    bottom = 24.dp
                ),
            verticalArrangement = Arrangement.Center
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    modifier = Modifier
                        .size(64.dp)
                        .clickable { onBack() },
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.20f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "‹",
                            fontSize = 48.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Light
                        )
                    }
                }

                Spacer(modifier = Modifier.width(20.dp))

                Text(
                    text = if (isEditMode) "Edit tugas" else "Tugas baru",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // FORM TUGAS

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(
                    horizontal = 24.dp,
                    vertical = 16.dp
                )
                .background(
                    Color.White,
                    RoundedCornerShape(30.dp)
                )
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            // JUDUL TUGAS

            FormLabel("Judul tugas")

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = taskTitle,
                onValueChange = { taskTitle = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "Apa yang ingin kamu selesaikan?",
                        color = AddMutedPink
                    )
                },
                shape = RoundedCornerShape(17.dp),
                singleLine = true,
                colors = taskFieldColors()
            )

            Spacer(modifier = Modifier.height(30.dp))

            // DESKRIPSI

            FormLabel("Deskripsi")

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
                placeholder = {
                    Text(
                        "Tambahkan langkah kecilmu...",
                        color = AddMutedPink
                    )
                },
                shape = RoundedCornerShape(17.dp),
                colors = taskFieldColors()
            )

            Spacer(modifier = Modifier.height(30.dp))

            // PRIORITAS

            FormLabel("Prioritas")

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                listOf("Rendah", "Sedang", "Tinggi").forEach { item ->

                    val isSelected = priority == item

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .background(
                                color = if (isSelected) AddRosePink else Color.Transparent,
                                shape = RoundedCornerShape(15.dp)
                            )
                            .clickable {
                                priority = item
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item,
                            color = if (isSelected) Color.White else AddMutedPink,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            // LABEL

            FormLabel("Label")

            Spacer(modifier = Modifier.height(10.dp))

            Box {

                OutlinedTextField(
                    value = label,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showLabelMenu = true
                        },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowRight,
                            contentDescription = "Pilih label",
                            tint = AddMutedPink,
                            modifier = Modifier.size(32.dp)
                        )
                    },
                    shape = RoundedCornerShape(17.dp),
                    colors = taskFieldColors()
                )

                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable {
                            showLabelMenu = true
                        }
                )

                DropdownMenu(
                    expanded = showLabelMenu,
                    onDismissRequest = {
                        showLabelMenu = false
                    },
                    modifier = Modifier.background(Color.White)
                ) {
                    listOf(
                        "Tugas kuliah",
                        "Praktikum",
                        "Ujian",
                        "Proyek",
                        "Lainnya"
                    ).forEach { item ->

                        DropdownMenuItem(
                            text = {
                                Text(
                                    item,
                                    color = AddDarkPlum
                                )
                            },
                            onClick = {
                                label = item
                                showLabelMenu = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            // TENGGAT

            FormLabel("Tenggat")

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = deadlineText,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        openDatePicker()
                    },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = "Pilih tanggal dan waktu",
                        tint = AddMutedPink,
                        modifier = Modifier
                            .size(30.dp)
                            .clickable {
                                openDatePicker()
                            }
                    )
                },
                shape = RoundedCornerShape(17.dp),
                colors = taskFieldColors()
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        // TOMBOL SIMPAN

        Button(
            onClick = {
                onSave(
                    taskTitle.trim(),
                    description.trim(),
                    priority,
                    label,
                    deadlineText
                )
            },
            enabled = taskTitle.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    bottom = 20.dp
                )
                .height(60.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AddRosePink,
                disabledContainerColor = AddMutedPink
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = "Simpan tugas",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun FormLabel(
    text: String
) {
    Text(
        text = text,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = AddMutedPink
    )
}

@Composable
private fun taskFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AddBorder,
    unfocusedBorderColor = AddBorder,
    focusedTextColor = AddDarkPlum,
    unfocusedTextColor = AddDarkPlum,
    cursorColor = AddRosePink,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)
