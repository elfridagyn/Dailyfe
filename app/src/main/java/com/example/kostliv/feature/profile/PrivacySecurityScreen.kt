package com.example.kostliv.feature.profile

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RosePink = Color(0xFFE98FA8)
private val Peach = Color(0xFFF4A58A)
private val DarkPlum = Color(0xFF493B45)
private val BackgroundPink = Color(0xFFFFF7F5)
private val MutedPink = Color(0xFFB99DA5)

@Composable
fun PrivacySecurityScreen(
    hideBalance: Boolean,
    onHideBalanceChanged: (Boolean) -> Unit,
    onChangePassword: (String) -> Unit,
    onDeleteAccount: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var biometricEnabled by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPink)
    ) {
        // Header Gradasi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(Brush.verticalGradient(listOf(RosePink, Peach)))
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        tint = RosePink,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = "Privasi & Keamanan",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Keamanan Akun",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    PrivacyMenuItem(
                        icon = Icons.Outlined.Lock,
                        title = "Ubah Kata Sandi",
                        subtitle = "Perbarui sandi akun Anda di Supabase",
                        onClick = {
                            errorMessage = null
                            showPasswordDialog = true
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MutedPink.copy(alpha = 0.2f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Autentikasi Biometrik (Sidik Jari)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlum
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Gunakan pemindai biometrik perangkat",
                                fontSize = 11.sp,
                                color = MutedPink
                            )
                        }

                        Switch(
                            checked = biometricEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    val activity = context as? FragmentActivity
                                    if (activity != null) {
                                        val biometricManager = BiometricManager.from(activity)
                                        when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK)) {
                                            BiometricManager.BIOMETRIC_SUCCESS -> {
                                                val executor = ContextCompat.getMainExecutor(activity)
                                                val biometricPrompt = BiometricPrompt(
                                                    activity,
                                                    executor,
                                                    object : BiometricPrompt.AuthenticationCallback() {
                                                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                                            super.onAuthenticationSucceeded(result)
                                                            biometricEnabled = true
                                                            successMessage = "Autentikasi biometrik berhasil diaktifkan!"
                                                        }
                                                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                                            super.onAuthenticationError(errorCode, errString)
                                                            biometricEnabled = false
                                                            errorMessage = "Autentikasi biometrik dibatalkan/gagal: $errString"
                                                        }
                                                    }
                                                )
                                                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                                                    .setTitle("Konfirmasi Sidik Jari Dailyfe")
                                                    .setSubtitle("Sentuh sensor sidik jari untuk mengaktifkan biometrik")
                                                    .setNegativeButtonText("Batal")
                                                    .build()
                                                biometricPrompt.authenticate(promptInfo)
                                            }
                                            else -> {
                                                biometricEnabled = false
                                                errorMessage = "Perangkat tidak mendukung biometrik atau belum mendaftarkan sidik jari."
                                            }
                                        }
                                    } else {
                                        biometricEnabled = false
                                    }
                                } else {
                                    biometricEnabled = false
                                    successMessage = "Autentikasi biometrik dinonaktifkan."
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = RosePink,
                                uncheckedThumbColor = MutedPink,
                                uncheckedTrackColor = Color(0xFFF0E4E7)
                            )
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MutedPink.copy(alpha = 0.2f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sembunyikan Saldo DompetKu",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlum
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Tampilkan sisa saldo sebagai (Rp •••••••)",
                                fontSize = 11.sp,
                                color = MutedPink
                            )
                        }

                        Switch(
                            checked = hideBalance,
                            onCheckedChange = { onHideBalanceChanged(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = RosePink,
                                uncheckedThumbColor = MutedPink,
                                uncheckedTrackColor = Color(0xFFF0E4E7)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Danger zone card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Surface(
                    onClick = { showDeleteDialog = true },
                    color = Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hapus Akun Permanen",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD66F7F)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Hapus akun dan seluruh data dari server",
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

            if (successMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F8F0)
                ) {
                    Text(
                        text = successMessage!!,
                        color = Color(0xFF2E7D32),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFDE8E8)
                ) {
                    Text(
                        text = errorMessage!!,
                        color = Color(0xFFC62828),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }

    // Dialog Ubah Password
    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(text = "Ubah Kata Sandi", color = DarkPlum, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it },
                        label = { Text("Kata Sandi Saat Ini") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("Kata Sandi Baru (Min. 6 karakter)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newPassword.length < 6) {
                            errorMessage = "Password baru minimal 6 karakter."
                            showPasswordDialog = false
                        } else {
                            onChangePassword(newPassword)
                            showPasswordDialog = false
                            currentPassword = ""
                            newPassword = ""
                            successMessage = "Kata sandi berhasil diperbarui!"
                        }
                    }
                ) {
                    Text(text = "Simpan", color = RosePink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) {
                    Text(text = "Batal", color = MutedPink)
                }
            },
            containerColor = Color.White
        )
    }

    // Dialog Hapus Akun
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(text = "Hapus Akun Permanen?", color = Color(0xFFD66F7F), fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Tindakan ini permanen. Akun dan seluruh data Anda akan dihapus dari server Dailyfe.",
                    color = DarkPlum
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteAccount()
                    }
                ) {
                    Text(text = "Hapus Akun", color = Color(0xFFD66F7F), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(text = "Batal", color = MutedPink)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun PrivacyMenuItem(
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
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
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
