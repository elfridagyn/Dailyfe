package screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TodoScheduleScreen() {
    var selectedTab by remember { mutableStateOf(0) }

    val bgColor = Color(0xFFFFF7F5)
    val darkPlum = Color(0xFF493B45)
    val mutedPink = Color(0xFFB99DA5)
    val rosePink = Color(0xFFE98FA8)
    val peachColor = Color(0xFFF4A58A)

    Scaffold(
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = {}) { Text("Beranda", fontSize = 11.sp, color = mutedPink) }
                    TextButton(onClick = {}) { Text("Aktivitas", fontSize = 11.sp, color = rosePink, fontWeight = FontWeight.Bold) }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(rosePink, peachColor))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    TextButton(onClick = {}) { Text("DompetKu", fontSize = 11.sp, color = mutedPink) }
                    TextButton(onClick = {}) { Text("Profil", fontSize = 11.sp, color = mutedPink) }
                }
            }
        },
        containerColor = bgColor
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(rosePink, peachColor)
                            ),
                            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                        )
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.9f))
                            )
                            Text(
                                text = "Aktivitas",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Minggu, 01 November 2026",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TabButton("Hari Ini", selectedTab == 0) { selectedTab = 0 }
                            TabButton("Tugas", selectedTab == 1) { selectedTab = 1 }
                            TabButton("Jadwal Kuliah", selectedTab == 2) { selectedTab = 2 }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    if (selectedTab == 0 || selectedTab == 2) {
                        item {
                            Text(
                                text = "Kuliah hari ini",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = darkPlum
                            )
                        }
                        item {
                            ScheduleCard(
                                title = "Pemrograman Aplikasi Mobile",
                                detail = "08.00–10.30 • Lab Komputer 2",
                                accentColor = rosePink
                            )
                        }
                        item {
                            ScheduleCard(
                                title = "Basis Data",
                                detail = "13.00–14.40 • Ruang F2.3",
                                accentColor = mutedPink
                            )
                        }
                    }

                    if (selectedTab == 0 || selectedTab == 1) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tugas hari ini",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = darkPlum
                            )
                        }
                        item {
                            TaskCard(
                                title = "Laporan praktikum Basis Data",
                                subtitle = "Tenggat 23.59",
                                badgeText = "Tinggi",
                                badgeBg = Color(0xFFFCE4EC),
                                badgeColor = Color(0xFFC2185B),
                                isChecked = false
                            )
                        }
                        item {
                            TaskCard(
                                title = "Baca materi UX",
                                subtitle = "Tenggat 20.00",
                                badgeText = "Sedang",
                                badgeBg = Color(0xFFFFF8E1),
                                badgeColor = Color(0xFFFFA000),
                                isChecked = false
                            )
                        }
                        item {
                            TaskCard(
                                title = "Kirim tugas Mobile",
                                subtitle = "Selesai",
                                badgeText = "Selesai",
                                badgeBg = Color(0xFFE8F5E9),
                                badgeColor = Color(0xFF388E3C),
                                isChecked = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.TabButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val rosePink = Color(0xFFE98FA8)
    val darkPlum = Color(0xFF493B45)

    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) rosePink else Color.Transparent
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .weight(1f)
            .height(36.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else darkPlum
        )
    }
}

@Composable
fun ScheduleCard(title: String, detail: String, accentColor: Color) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(32.dp)
                    .background(accentColor, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, fontWeight = FontWeight.Bold, color = Color(0xFF493B45), fontSize = 14.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = detail, fontSize = 12.sp, color = Color(0xFFB99DA5))
            }
        }
    }
}

@Composable
fun TaskCard(title: String, subtitle: String, badgeText: String, badgeBg: Color, badgeColor: Color, isChecked: Boolean) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Checkbox(
                    checked = isChecked,
                    onCheckedChange = {},
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFFE98FA8))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = title, fontWeight = FontWeight.Bold, color = Color(0xFF493B45), fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = subtitle, fontSize = 11.sp, color = Color(0xFFB99DA5))
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeBg)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(text = badgeText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = badgeColor)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TodoSchedulePreview() {
    TodoScheduleScreen()
}