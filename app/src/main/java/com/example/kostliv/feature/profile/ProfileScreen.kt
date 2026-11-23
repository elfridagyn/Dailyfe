package com.example.kostliv.feature.profile

import android.net.Uri
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RosePink = Color(0xFFE98FA8)
private val Peach = Color(0xFFF4A58A)
private val BackgroundPink = Color(0xFFFFF7F5)
private val DarkPlum = Color(0xFF493B45)
private val MutedPink = Color(0xFFB99DA5)
private val DividerColor = MutedPink.copy(alpha = 0.2f)

@Composable
fun ProfileScreen(
    profileName: String,
    profileEmail: String,
    profileImageUri: Uri?,
    completedTaskCount: Int,
    completedHabitCount: Int,
    totalHabitCount: Int,
    onEditProfile: () -> Unit,
    onActivityNotificationsClick: () -> Unit = {},
    onNotificationsClick: () -> Unit,
    onPrivacySecurityClick: () -> Unit,
    onAppSettingsClick: () -> Unit,
    onHelpClick: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
){
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPink)
            .verticalScroll(rememberScrollState())
    ) {

        // HEADER DAN KARTU RINGKASAN
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
        ) {

            // HEADER GRADASI
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(235.dp)
                    .clip(
                        RoundedCornerShape(
                            bottomStart = 36.dp,
                            bottomEnd = 36.dp
                        )
                    )
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(RosePink, Peach)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Profil Saya",
                    color = Color.White,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileImageUri != null) {
                            AsyncImage(
                                model = profileImageUri,
                                contentDescription = "Foto profil",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.AccountCircle,
                                contentDescription = "Foto profil",
                                tint = Color.White,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profileName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )

                        Text(
                            text = profileEmail,
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp
                        )
                    }

                    Surface(
                        onClick = onEditProfile,
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.25f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit profil",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // KARTU RINGKASAN (menumpuk di bawah header)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .align(Alignment.BottomCenter),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 18.dp
                    )
                ) {
                    Text(
                        text = "Ringkasan Aktivitas",
                        color = DarkPlum,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        ProfileStat(
                            modifier = Modifier.weight(1f),
                            value = completedTaskCount.toString(),
                            label = "Tugas selesai"
                        )
                        ProfileStat(
                            modifier = Modifier.weight(1f),
                            value = completedHabitCount.toString(),
                            label = "Habit hari ini"
                        )
                        ProfileStat(
                            modifier = Modifier.weight(1f),
                            value = totalHabitCount.toString(),
                            label = "Total habit"
                        )
                    }
                }
            }
        }

        // PENGATURAN
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 24.dp)
        ) {
            Text(
                text = "Pengaturan",
                color = DarkPlum,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column {
                    ProfileMenuItem(
                        icon = Icons.Outlined.AccountCircle,
                        title = "Informasi Akun",
                        subtitle = "Nama, email, dan data diri",
                        onClick = onEditProfile
                    )

                    MenuDivider()

                    ProfileMenuItem(
                        icon = Icons.Outlined.Notifications,
                        title = "Pemberitahuan Aktivitas",
                        subtitle = "Riwayat penambahan, edit, dan hapus data",
                        onClick = onActivityNotificationsClick
                    )

                    MenuDivider()

                    ProfileMenuItem(
                        icon = Icons.Outlined.Notifications,
                        title = "Pengaturan Notifikasi",
                        subtitle = "Atur pengingat harian & preferensi",
                        onClick = onNotificationsClick
                    )

                    MenuDivider()

                    ProfileMenuItem(
                        icon = Icons.Outlined.Shield,
                        title = "Privasi dan Keamanan",
                        subtitle = "Pengaturan keamanan akun",
                        onClick = onPrivacySecurityClick
                    )

                    MenuDivider()

                    ProfileMenuItem(
                        icon = Icons.Outlined.Settings,
                        title = "Pengaturan Aplikasi",
                        subtitle = "Preferensi Dailyfe",
                        onClick = onAppSettingsClick
                    )

                    MenuDivider()

                    ProfileMenuItem(
                        icon = Icons.Outlined.HelpOutline,
                        title = "Bantuan",
                        subtitle = "Pusat bantuan Dailyfe",
                        onClick = onHelpClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tombol keluar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Surface(
                    onClick = { showLogoutDialog = true },
                    color = Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Logout,
                            contentDescription = null,
                            tint = Color(0xFFD66F7F)
                        )

                        Text(
                            text = "Keluar dari Akun",
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp),
                            color = Color(0xFFD66F7F),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )

                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = MutedPink
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Dailyfe • Version 1.0.0",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 11.sp,
                color = MutedPink
            )
        }
    }

    // Dialog konfirmasi keluar
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Keluar dari akun?",
                    color = DarkPlum,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Apakah kamu yakin ingin keluar dari Dailyfe?",
                    color = DarkPlum
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text(
                        text = "Keluar",
                        color = RosePink,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(text = "Batal", color = MutedPink)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = DividerColor
    )
}

@Composable
private fun ProfileStat(
    modifier: Modifier = Modifier,
    value: String,
    label: String
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = RosePink
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = label,
            fontSize = 11.sp,
            color = MutedPink,
            maxLines = 1
        )
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        color = Color(0xFFFFF0F2),
                        shape = RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = RosePink,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlum
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MutedPink
                )
            }

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MutedPink
            )
        }
    }
}