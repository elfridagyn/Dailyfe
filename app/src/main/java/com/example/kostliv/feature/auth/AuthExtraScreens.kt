
package com.example.kostliv.feature.auth

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.R
import kotlinx.coroutines.delay

private val AuthRose = Color(0xFFE98FA8)
private val AuthPeach = Color(0xFFF4A58A)
private val AuthBackground = Color(0xFFFFF7F5)
private val AuthDark = Color(0xFF493B45)
private val AuthMuted = Color(0xFFB99DA5)
private val AuthBorder = Color(0xFFEADDE1)

// ---------------- SHARED COMPONENTS ----------------

@Composable
private fun AuthGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(AuthRose, AuthPeach)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun AuthLogo(
    size: Dp = 80.dp
) {
    Image(
        painter = painterResource(id = R.drawable.logo_dailyfe),
        contentDescription = "Dailyfe Logo",
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(24.dp))
    )
}

@Composable
private fun AuthHeader(
    onBackClick: () -> Unit,
    title: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(AuthRose, AuthPeach)),
                RoundedCornerShape(
                    bottomStart = 28.dp,
                    bottomEnd = 28.dp
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    Color.White.copy(alpha = 0.28f),
                    RoundedCornerShape(12.dp)
                )
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        if (title != null) {
            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ---------------- AUTH BRAND HEADER ----------------

// Header ini akan tetap diam saat card Welcome, Login,
// dan Register berpindah halaman.

@Composable
fun AuthBrandHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AuthLogo(size = 80.dp)

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Dailyfe",
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Make your day more organized",
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

// ---------------- WELCOME CARD ----------------

// Isi card dipisah agar bisa dianimasikan sendiri.

@Composable
fun WelcomeCard(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.White,
                RoundedCornerShape(
                    topStart = 32.dp,
                    topEnd = 32.dp
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 28.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Mulai perjalananmu!",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = AuthDark,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Masuk ke akunmu atau buat akun baru.",
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = AuthMuted,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(28.dp))

        AuthGradientButton(
            text = "Masuk",
            onClick = onLoginClick
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Buat Akun",
            color = AuthRose,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .clickable(onClick = onRegisterClick)
                .padding(vertical = 4.dp, horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "YOUR DAILY LIFE COMPANION",
            color = AuthMuted,
            fontSize = 10.sp,
            letterSpacing = 1.5.sp,
            textAlign = TextAlign.Center
        )
    }
}

// ---------------- SPLASH SCREEN ----------------

@Composable
fun SplashScreen(
    onContinue: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1800)
        onContinue()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(AuthRose, AuthPeach)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AuthLogo(size = 80.dp)

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Dailyfe",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Make your day more organized",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
        }

        Text(
            text = "YOUR DAILY LIFE COMPANION",
            fontSize = 10.sp,
            letterSpacing = 2.sp,
            color = Color.White.copy(alpha = 0.8f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
        )
    }
}

// ---------------- WELCOME SCREEN ----------------

// Wrapper ini tetap disediakan agar pemanggilan lama
// tidak langsung error sebelum AppNavigation diperbarui.

@Composable
fun WelcomeScreen(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(AuthRose, AuthPeach)
                )
            )
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            AuthBrandHeader()
        }

        WelcomeCard(
            onLoginClick = onLoginClick,
            onRegisterClick = onRegisterClick
        )
    }
}

// ---------------- FORGOT PASSWORD SCREEN ----------------

@Composable
fun ForgotPasswordScreen(
    onBackClick: () -> Unit,
    onSendClick: (String) -> Unit,
    errorMessage: String? = null
) {
    var email by remember {
        mutableStateOf("")
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AuthRose,
        unfocusedBorderColor = AuthBorder,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedTextColor = AuthDark,
        unfocusedTextColor = AuthDark,
        cursorColor = AuthRose
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthBackground)
    ) {
        AuthHeader(
            onBackClick = onBackClick,
            title = "Lupa Password?"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        Color(0xFFFFEFC7),
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.MailOutline,
                    contentDescription = null,
                    tint = AuthRose,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Jangan khawatir! Masukkan email yang terdaftar. Kami akan mengirimkan instruksi untuk mengatur ulang password-mu.",
                color = AuthMuted,
                fontSize = 13.sp,
                lineHeight = 21.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Email",
                color = AuthDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "nama@email.com",
                        color = AuthMuted
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = errorMessage,
                    color = Color(0xFFD9534F),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            AuthGradientButton(
                text = "Kirim Instruksi Reset",
                onClick = {
                    onSendClick(email)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Sudah ingat password? Masuk",
                color = AuthMuted,
                fontSize = 11.sp,
                modifier = Modifier.clickable(
                    onClick = onBackClick
                )
            )
        }
    }
}

// ---------------- RESET SENT SCREEN ----------------

@Composable
fun ResetSentScreen(
    email: String,
    onBackToLogin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthBackground)
    ) {
        AuthHeader(onBackClick = onBackToLogin)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        Color(0xFFFFE3EA),
                        RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = AuthRose,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Cek Email Kamu!",
                color = AuthDark,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Instruksi untuk mengatur ulang password telah disiapkan untuk:",
                color = AuthMuted,
                fontSize = 13.sp,
                lineHeight = 21.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = email,
                color = AuthRose,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Silahkan periksa kotak masuk email mu. Jika tidak menemukannya, cek juga folder spam.",
                color = AuthMuted,
                fontSize = 12.sp,
                lineHeight = 20.sp
            )
        }

        // Tombol tetap berada di bagian bawah.

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            AuthGradientButton(
                text = "Kembali ke Login",
                onClick = onBackToLogin
            )
        }
    }
}

// ---------------- REGISTER SENT SCREEN (VERIFIKASI EMAIL) ----------------

@Composable
fun RegisterSentScreen(
    email: String,
    onBackToLogin: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthBackground)
    ) {
        AuthHeader(onBackClick = onBackToLogin)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        Color(0xFFFFE3EA),
                        RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.MailOutline,
                    contentDescription = null,
                    tint = AuthRose,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Pendaftaran Berhasil!",
                color = AuthDark,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Kami telah mengirimkan email verifikasi untuk mengaktifkan akunmu ke:",
                color = AuthMuted,
                fontSize = 13.sp,
                lineHeight = 21.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = email,
                color = AuthRose,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Silahkan periksa kotak masuk emailmu dan klik tautan verifikasi sebelum masuk. Jika tidak menemukannya, cek juga folder spam.",
                color = AuthMuted,
                fontSize = 12.sp,
                lineHeight = 20.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            AuthGradientButton(
                text = "Buka Aplikasi Email",
                onClick = {
                    val intent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
                        addCategory(android.content.Intent.CATEGORY_APP_EMAIL)
                        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        try {
                            val mailtoIntent = android.content.Intent(android.content.Intent.ACTION_SENDTO, android.net.Uri.parse("mailto:"))
                            context.startActivity(mailtoIntent)
                        } catch (ex: Exception) {
                            // ignore
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onBackToLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, AuthBorder)
            ) {
                Text(
                    text = "Kembali ke Login",
                    color = AuthDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

// ---------------- RESET PASSWORD SCREEN (BUAT PASSWORD BARU) ----------------

@Composable
fun ResetPasswordScreen(
    onBackClick: () -> Unit,
    onSubmitClick: (String, String) -> Unit,
    errorMessage: String? = null,
    isLoading: Boolean = false
) {
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AuthRose,
        unfocusedBorderColor = AuthBorder,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedTextColor = AuthDark,
        unfocusedTextColor = AuthDark,
        cursorColor = AuthRose
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthBackground)
    ) {
        AuthHeader(
            onBackClick = onBackClick,
            title = "Buat Password Baru"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        Color(0xFFFFE3EA),
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = AuthRose,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Buat Password Baru",
                color = AuthDark,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Password barumu harus berbeda dari password yang digunakan sebelumnya.",
                color = AuthMuted,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // PASSWORD BARU
            Text(
                text = "Password Baru",
                color = AuthDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = newPassword,
                onValueChange = {
                    newPassword = it
                    localError = null
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Minimal 6 karakter",
                        color = AuthMuted
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                        Icon(
                            imageVector = if (newPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (newPasswordVisible) "Sembunyikan password" else "Tampilkan password",
                            tint = AuthMuted
                        )
                    }
                },
                colors = fieldColors
            )

            Spacer(modifier = Modifier.height(16.dp))

            // KONFIRMASI PASSWORD BARU
            Text(
                text = "Konfirmasi Password Baru",
                color = AuthDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    localError = null
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Ulangi password baru",
                        color = AuthMuted
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                        Icon(
                            imageVector = if (confirmPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (confirmPasswordVisible) "Sembunyikan password" else "Tampilkan password",
                            tint = AuthMuted
                        )
                    }
                },
                colors = fieldColors
            )

            val displayError = localError ?: errorMessage
            if (displayError != null) {
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = displayError,
                    color = Color(0xFFD9534F),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            AuthGradientButton(
                text = if (isLoading) "Memproses..." else "Simpan Password Baru",
                onClick = {
                    if (newPassword.isBlank() || confirmPassword.isBlank()) {
                        localError = "Semua kolom password wajib diisi."
                        return@AuthGradientButton
                    }
                    if (newPassword.length < 6) {
                        localError = "Password minimal 6 karakter."
                        return@AuthGradientButton
                    }
                    if (newPassword != confirmPassword) {
                        localError = "Konfirmasi password tidak cocok."
                        return@AuthGradientButton
                    }
                    onSubmitClick(newPassword, confirmPassword)
                }
            )
        }
    }
}
