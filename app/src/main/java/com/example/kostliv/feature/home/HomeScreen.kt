
package com.example.kostliv.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RosePink = Color(0xFFE98FA8)
private val Peach = Color(0xFFF4A58A)
private val Background = Color(0xFFFFF7F5)
private val DarkPlum = Color(0xFF493B45)
private val MutedText = Color(0xFF927F88)

private data class FeatureItem(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val screen: String
)

@Composable
fun HomeScreen(
    onFeatureClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val features = listOf(
        FeatureItem("Keuangan", Icons.Outlined.AccountBalanceWallet, Color(0xFFFFE5E9), "dompetku"),
        FeatureItem("Tugas", Icons.Outlined.CheckCircle, Color(0xFFE1F5EF), "todo"),
        FeatureItem("Kebiasaan", Icons.Outlined.LocalFireDepartment, Color(0xFFFFEBDD), "habit"),
        FeatureItem("Pengingat", Icons.Outlined.Alarm, Color(0xFFFFE3EA), "reminder"),
        FeatureItem("Jurnal", Icons.Outlined.EditNote, Color(0xFFF0E5FF), "journal"),
        FeatureItem("Split Bill", Icons.Outlined.ReceiptLong, Color(0xFFFFF0D5), "splitbill")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
    ) {

        // HEADER DAN KARTU FITUR
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(450.dp)
        ) {

            // HEADER GRADASI
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(285.dp)
                    .clip(
                        RoundedCornerShape(
                            bottomStart = 28.dp,
                            bottomEnd = 28.dp
                        )
                    )
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(RosePink, Peach)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {

                // SAPAAN
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                Color.White.copy(alpha = 0.25f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "D",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Halo, Selamat Datang!",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )

                        Text(
                            text = "Yuk, mulai atur harimu",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.sp
                        )
                    }

                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.25f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifikasi",
                                tint = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // SALDO
                Text(
                    text = "Ringkasan bulan ini",
                    color = Color.White,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "Rp1.250.000",
                    color = Color.White,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(7.dp))

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = "Saldo bulan ini",
                        color = Color.White,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(
                            horizontal = 11.dp,
                            vertical = 5.dp
                        )
                    )
                }
            }

            // KARTU FITUR
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .align(Alignment.BottomCenter),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(5.dp)
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 16.dp
                    )
                ) {
                    Text(
                        text = "Fitur Dailyfe",
                        color = DarkPlum,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    features.chunked(3).forEachIndexed { index, rowFeatures ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            rowFeatures.forEach { feature ->
                                FeatureMenuItem(
                                    feature = feature,
                                    onClick = {
                                        onFeatureClick(feature.screen)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (index == 0) {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }

        // HARI INI
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(top = 20.dp, bottom = 24.dp)
        ) {
            Text(
                text = "Hari ini",
                color = DarkPlum,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            TodayTaskCard(
                title = "Pemrograman Aplikasi Mobile",
                time = "08.00 - Lab Komputer 2",
                category = "Kuliah"
            )

            Spacer(modifier = Modifier.height(10.dp))

            TodayTaskCard(
                title = "Bayar Wi-Fi kost",
                time = "Rp50.000 - tanggal 10",
                category = "Tagihan"
            )
        }
    }
}

@Composable
private fun FeatureMenuItem(
    feature: FeatureItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(15.dp),
            color = feature.color
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = feature.icon,
                    contentDescription = feature.title,
                    tint = DarkPlum,
                    modifier = Modifier.size(23.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = feature.title,
            fontSize = 10.sp,
            color = DarkPlum,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun TodayTaskCard(
    title: String,
    time: String,
    category: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = DarkPlum,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = time,
                    color = MutedText,
                    fontSize = 10.sp
                )
            }

            Text(
                text = category,
                color = MutedText,
                fontSize = 10.sp
            )
        }
    }
}
