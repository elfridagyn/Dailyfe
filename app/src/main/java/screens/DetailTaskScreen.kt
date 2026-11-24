
package screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.feature.todo.model.TodoItem

private val DetailBgColor = Color(0xFFFFF7F5)
private val DetailDarkPlum = Color(0xFF493B45)
private val DetailRosePink = Color(0xFFE98FA8)
private val DetailMutedPink = Color(0xFFB99DA5)
private val DetailPeach = Color(0xFFF4A58A)
private val DetailLightPink = Color(0xFFFBE5EC)

@Composable
fun DetailTaskScreen(
    task: TodoItem,
    onBack: () -> Unit,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    if (task.isCompleted) {
        CompletedTaskScreen(
            task = task,
            onBack = onBack,
            onCancelComplete = onToggleComplete
        )
    } else {
        IncompleteTaskScreen(
            task = task,
            onBack = onBack,
            onToggleComplete = onToggleComplete,
            onEdit = onEdit,
            onDelete = onDelete
        )
    }
}

// TAMPILAN TUGAS SELESAI
@Composable
private fun CompletedTaskScreen(
    task: TodoItem,
    onBack: () -> Unit,
    onCancelComplete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DetailBgColor)
    ) {

        // HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            DetailRosePink,
                            DetailPeach
                        )
                    ),
                    shape = RoundedCornerShape(
                        bottomStart = 30.dp,
                        bottomEnd = 30.dp
                    )
                )
                .statusBarsPadding()
                .height(120.dp)
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.align(Alignment.TopStart),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(56.dp)
                        .clickable { onBack() },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.18f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "‹",
                            fontSize = 42.sp,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "Detail tugas",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // KONTEN SELESAI
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(48.dp))

            // IKON CENTANG
            Surface(
                modifier = Modifier.size(112.dp),
                shape = RoundedCornerShape(25.dp),
                color = DetailLightPink
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "✓",
                        fontSize = 54.sp,
                        color = DetailRosePink,
                        fontWeight = FontWeight.Light
                    )
                }
            }

            Spacer(modifier = Modifier.height(38.dp))

            Text(
                text = "Satu langkah selesai!",
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = DetailDarkPlum,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = task.title,
                fontSize = 17.sp,
                color = DetailMutedPink,
                textAlign = TextAlign.Center,
                lineHeight = 25.sp
            )

            Spacer(modifier = Modifier.height(42.dp))

            // INFORMASI WAKTU SELESAI
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = DetailLightPink,
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 20.dp,
                            vertical = 22.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "✓",
                        fontSize = 30.sp,
                        color = DetailRosePink,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = if (task.completedAt.isNotBlank()) {
                            "Selesai pada ${task.completedAt}"
                        } else {
                            "Tugas berhasil diselesaikan"
                        },
                        fontSize = 14.sp,
                        color = Color(0xFFAD456F),
                        lineHeight = 21.sp
                    )
                }
            }
        }

        // TOMBOL BAWAH
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = 20.dp,
                    vertical = 18.dp
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Button(
                onClick = onCancelComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp
                )
            ) {
                Text(
                    text = "Batalkan selesai",
                    color = DetailRosePink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DetailRosePink
                )
            ) {
                Text(
                    text = "Kembali ke tugas",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// TAMPILAN TUGAS BELUM SELESAI
@Composable
private fun IncompleteTaskScreen(
    task: TodoItem,
    onBack: () -> Unit,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DetailBgColor)
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 20.dp, bottom = 24.dp)
    ) {

        Text(
            text = "‹ Kembali",
            color = DetailDarkPlum,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .clickable { onBack() }
                .padding(vertical = 12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Detail Tugas",
            color = DetailDarkPlum,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(22.dp)
            ) {
                Text(
                    text = "NAMA TUGAS",
                    color = DetailMutedPink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = task.title,
                    color = DetailDarkPlum,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                DetailInfo(
                    label = "Prioritas",
                    value = task.priority.ifBlank {
                        "Belum ditentukan"
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                DetailInfo(
                    label = "Tenggat Tugas",
                    value = task.deadline.ifBlank {
                        "Belum ditentukan"
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                DetailInfo(
                    label = "Status",
                    value = "Belum Selesai"
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onToggleComplete,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DetailRosePink
            )
        ) {
            Text(
                text = "Tandai Selesai",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onEdit,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = "Edit Tugas",
                color = DetailDarkPlum,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = "Hapus Tugas",
                color = Color(0xFFD9536F),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DetailInfo(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            color = DetailMutedPink,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = value,
            color = DetailDarkPlum,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
