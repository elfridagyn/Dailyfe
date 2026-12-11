
package screens

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.kostliv.feature.todo.model.ScheduleItem
import java.util.Calendar
import java.util.UUID

private val BackgroundColor = Color(0xFFFFF7F5)
private val DarkPlum = Color(0xFF493B45)
private val MutedPink = Color(0xFFB99DA5)
private val RosePink = Color(0xFFE98FA8)
private val PeachColor = Color(0xFFF4A58A)
private val BorderColor = Color(0xFFE4EAE5)

@Composable
fun AddScheduleScreen(
    onBack: () -> Unit,
    onSave: (ScheduleItem) -> Unit,
    initialSchedule: ScheduleItem? = null
) {
    val context = LocalContext.current

    val days = listOf(
        "Senin", "Selasa", "Rabu", "Kamis", "Jumat"
    )

    val oldTimes = initialSchedule?.time
        ?.split("-")
        ?.map { it.trim() }
        ?: emptyList()

    var courseName by remember(initialSchedule?.id) {
        mutableStateOf(initialSchedule?.courseName ?: "")
    }

    var lecturer by remember(initialSchedule?.id) {
        mutableStateOf(initialSchedule?.lecturer ?: "")
    }

    var room by remember(initialSchedule?.id) {
        mutableStateOf(initialSchedule?.room ?: "")
    }

    var selectedDay by remember(initialSchedule?.id) {
        mutableStateOf(initialSchedule?.day ?: "Senin")
    }

    var startTime by remember(initialSchedule?.id) {
        mutableStateOf(
            if (oldTimes.size == 2) oldTimes[0]
            else initialSchedule?.startTime ?: ""
        )
    }

    var endTime by remember(initialSchedule?.id) {
        mutableStateOf(
            if (oldTimes.size == 2) oldTimes[1]
            else initialSchedule?.endTime ?: ""
        )
    }

    val isEditing = initialSchedule != null

    fun showTimePicker(
        currentTime: String,
        onTimeSelected: (String) -> Unit
    ) {
        val parts = currentTime.replace(".", ":").split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 8
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

        TimePickerDialog(
            context,
            { _, selectedHour, selectedMinute ->
                onTimeSelected(
                    String.format(
                        java.util.Locale.getDefault(),
                        "%02d.%02d",
                        selectedHour,
                        selectedMinute
                    )
                )
            },
            hour,
            minute,
            true
        ).show()
    }

    val isFormValid =
        courseName.isNotBlank() &&
                lecturer.isNotBlank() &&
                room.isNotBlank() &&
                startTime.isNotBlank() &&
                endTime.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {

        // HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(RosePink, PeachColor)
                    ),
                    shape = RoundedCornerShape(
                        bottomStart = 28.dp,
                        bottomEnd = 28.dp
                    )
                )
                .statusBarsPadding()
                .height(110.dp)
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.align(Alignment.TopStart),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onBack() },
                    shape = RoundedCornerShape(15.dp),
                    color = Color.White.copy(alpha = 0.18f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "‹",
                            fontSize = 36.sp,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = if (isEditing) {
                        "Edit jadwal kuliah"
                    } else {
                        "Jadwal kuliah baru"
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // FORM
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 18.dp, bottom = 12.dp)
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(26.dp)
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {

            FormLabel("Mata kuliah")

            FormField(
                value = courseName,
                onValueChange = { courseName = it },
                placeholder = "Nama mata kuliah"
            )

            FormLabel("Dosen")

            FormField(
                value = lecturer,
                onValueChange = { lecturer = it },
                placeholder = "Nama dosen"
            )

            FormLabel("Ruang")

            FormField(
                value = room,
                onValueChange = { room = it },
                placeholder = "Ruang kelas"
            )

            FormLabel("Hari")

            // PILIHAN HARI
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                days.forEach { day ->
                    val shortDay = when (day) {
                        "Senin" -> "Sen"
                        "Selasa" -> "Sel"
                        "Rabu" -> "Rab"
                        "Kamis" -> "Kam"
                        else -> "Jum"
                    }

                    val selected = selectedDay == day

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clickable {
                                selectedDay = day
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) RosePink else Color.White
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = shortDay,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (selected) {
                                    Color.White
                                } else {
                                    MutedPink
                                }
                            )
                        }
                    }
                }
            }

            FormLabel("Jam mulai")

            TimeField(
                value = startTime,
                placeholder = "08.00",
                onClick = {
                    showTimePicker(startTime) {
                        startTime = it
                    }
                }
            )

            FormLabel("Jam selesai")

            TimeField(
                value = endTime,
                placeholder = "10.30",
                onClick = {
                    showTimePicker(endTime) {
                        endTime = it
                    }
                }
            )
        }

        // TOMBOL SIMPAN
        Button(
            onClick = {
                if (isFormValid) {
                    val schedule = ScheduleItem(
                        id = initialSchedule?.id
                            ?: UUID.randomUUID().toString(),
                        courseName = courseName.trim(),
                        day = selectedDay,
                        time = "${startTime.trim()} - ${endTime.trim()}",
                        room = room.trim(),
                        lecturer = lecturer.trim(),
                        startTime = startTime.trim(),
                        endTime = endTime.trim(),
                        reminderMinutes = initialSchedule?.reminderMinutes ?: 30
                    )

                    onSave(schedule)
                }
            },
            enabled = isFormValid,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = 20.dp,
                    vertical = 12.dp
                )
                .height(52.dp),
            shape = RoundedCornerShape(13.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RosePink,
                disabledContainerColor = MutedPink
            )
        ) {
            Text(
                text = "Simpan jadwal",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun FormLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = MutedPink
    )
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 14.sp,
                color = MutedPink
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(13.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BorderColor,
            unfocusedBorderColor = BorderColor,
            focusedTextColor = DarkPlum,
            unfocusedTextColor = DarkPlum,
            cursorColor = RosePink
        )
    )
}

@Composable
private fun TimeField(
    value: String,
    placeholder: String,
    onClick: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 14.sp,
                color = MutedPink
            )
        },
        trailingIcon = {
            IconButton(onClick = onClick) {
                Icon(
                    imageVector = Icons.Outlined.AccessTime,
                    contentDescription = "Pilih waktu",
                    tint = MutedPink
                )
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(13.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BorderColor,
            unfocusedBorderColor = BorderColor,
            focusedTextColor = DarkPlum,
            unfocusedTextColor = DarkPlum
        )
    )
}
