
package screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.feature.todo.viewmodel.TaskItem

private val DetailBackground = Color(0xFFFFF7F5)
private val DetailDarkPlum = Color(0xFF493B45)
private val DetailMutedPink = Color(0xFFB99DA5)
private val DetailRosePink = Color(0xFFE98FA8)

@Composable
fun DetailTaskScreen(
    task: TaskItem,
    onBack: () -> Unit,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DetailBackground)
            .padding(24.dp)
    ) {
        TextButton(onClick = onBack) {
            Text(
                text = "‹  Kembali",
                color = DetailRosePink,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Detail Tugas",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = DetailDarkPlum
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "NAMA TUGAS",
                    color = DetailMutedPink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = task.title,
                    color = DetailDarkPlum,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider(color = DetailBackground)

                DetailInfo(
                    label = "Prioritas",
                    value = task.priority
                )

                DetailInfo(
                    label = "Tenggat Tugas",
                    value = task.deadline.ifBlank { "Belum ditentukan" }
                )

                DetailInfo(
                    label = "Status",
                    value = if (task.isCompleted) "Selesai" else "Belum Selesai"
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onToggleComplete,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (task.isCompleted) DetailMutedPink else DetailRosePink
            )
        ) {
            Text(
                text = if (task.isCompleted) {
                    "Batalkan Selesai"
                } else {
                    "Tandai Selesai"
                },
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onEdit,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(
                text = "Edit Tugas",
                color = DetailDarkPlum
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFE56B6F)
            )
        ) {
            Text("Hapus Tugas")
        }
    }
}

@Composable
private fun DetailInfo(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            color = DetailMutedPink,
            fontSize = 13.sp
        )

        Text(
            text = value,
            color = DetailDarkPlum,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
