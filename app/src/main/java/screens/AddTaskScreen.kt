package screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AddBackground = Color(0xFFFFF7F5)
private val AddDarkPlum = Color(0xFF493B45)
private val AddMutedPink = Color(0xFFB99DA5)
private val AddRosePink = Color(0xFFE98FA8)

@Composable
fun AddTaskScreen(
    onBack: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var taskTitle by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Sedang") }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AddBackground)
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text(
                    text = "‹ Kembali",
                    color = AddRosePink,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Tambah Tugas",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = AddDarkPlum
        )

        Text(
            text = "Catat tugas kuliahmu agar tidak terlewat.",
            fontSize = 14.sp,
            color = AddMutedPink
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Nama Tugas",
            fontWeight = FontWeight.SemiBold,
            color = AddDarkPlum
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = taskTitle,
            onValueChange = { taskTitle = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Masukkan nama tugas") },
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Tenggat Tugas",
            fontWeight = FontWeight.SemiBold,
            color = AddDarkPlum
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = deadline,
            onValueChange = { deadline = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Contoh: 23.59") },
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Prioritas",
            fontWeight = FontWeight.SemiBold,
            color = AddDarkPlum
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(priority, color = AddDarkPlum)
                    Text("⌄", color = AddMutedPink)
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                listOf("Rendah", "Sedang", "Tinggi").forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            priority = it
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                onSave(taskTitle.trim(), deadline.trim(), priority)
            },
            enabled = taskTitle.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AddRosePink
            ),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(
                text = "Simpan Tugas",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
