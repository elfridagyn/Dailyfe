
package com.example.kostliv.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RosePink = Color(0xFFE98FA8)
private val Peach = Color(0xFFF4A58A)
private val BackgroundPink = Color(0xFFFFF7F5)
private val DarkPlum = Color(0xFF493B45)
private val MutedPink = Color(0xFFB99DA5)
private val FieldBorder = Color(0xFFEADDE1)
private val ErrorRed = Color(0xFFD9534F)

@Composable
fun RegisterCard(
    onRegisterClick: (String, String, String) -> Unit,
    onLoginClick: () -> Unit,
    errorMessage: String? = null
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var confirmPasswordError by remember {
        mutableStateOf<String?>(null)
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RosePink,
        unfocusedBorderColor = FieldBorder,
        focusedContainerColor = BackgroundPink,
        unfocusedContainerColor = BackgroundPink,
        focusedTextColor = DarkPlum,
        unfocusedTextColor = DarkPlum,
        focusedPlaceholderColor = MutedPink,
        unfocusedPlaceholderColor = MutedPink,
        cursorColor = RosePink
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding(),
        shape = RoundedCornerShape(
            topStart = 36.dp,
            topEnd = 36.dp
        ),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 22.dp, bottom = 14.dp)
        ) {
            Text(
                text = "Buat akun",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPlum
            )

            Text(
                text = "Mulai atur aktivitasmu bersama Dailyfe!",
                fontSize = 12.sp,
                color = MutedPink
            )

            Spacer(modifier = Modifier.height(12.dp))

            // NAMA
            FieldLabel("Nama lengkap")

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Masukkan nama lengkap")
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors
            )

            Spacer(modifier = Modifier.height(8.dp))

            // EMAIL
            FieldLabel("Email")

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("nama@email.com")
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors
            )

            Spacer(modifier = Modifier.height(8.dp))

            // PASSWORD
            FieldLabel("Kata sandi")

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    confirmPasswordError = null
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Minimal 6 karakter")
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        }
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Outlined.VisibilityOff
                            } else {
                                Icons.Outlined.Visibility
                            },
                            contentDescription = if (passwordVisible) {
                                "Sembunyikan kata sandi"
                            } else {
                                "Tampilkan kata sandi"
                            },
                            tint = MutedPink
                        )
                    }
                },
                colors = fieldColors
            )

            Spacer(modifier = Modifier.height(8.dp))

            // KONFIRMASI PASSWORD
            FieldLabel("Konfirmasi kata sandi")

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    confirmPasswordError = null
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Ulangi kata sandi")
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                visualTransformation = if (confirmPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            confirmPasswordVisible =
                                !confirmPasswordVisible
                        }
                    ) {
                        Icon(
                            imageVector = if (confirmPasswordVisible) {
                                Icons.Outlined.VisibilityOff
                            } else {
                                Icons.Outlined.Visibility
                            },
                            contentDescription = if (confirmPasswordVisible) {
                                "Sembunyikan kata sandi"
                            } else {
                                "Tampilkan kata sandi"
                            },
                            tint = MutedPink
                        )
                    }
                },
                colors = fieldColors
            )

            // ERROR KONFIRMASI PASSWORD
            if (confirmPasswordError != null) {
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = confirmPasswordError!!,
                    color = ErrorRed,
                    fontSize = 12.sp
                )
            }

            // ERROR DARI AUTH VIEWMODEL
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = errorMessage,
                    color = ErrorRed,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // TOMBOL BUAT AKUN
            Button(
                onClick = {
                    if (password != confirmPassword) {
                        confirmPasswordError =
                            "Konfirmasi kata sandi tidak cocok."
                    } else {
                        confirmPasswordError = null
                        onRegisterClick(name, email, password)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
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
                                colors = listOf(RosePink, Peach)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Buat Akun",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // NAVIGASI KE LOGIN
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Sudah punya akun? ",
                    fontSize = 12.sp,
                    color = MutedPink
                )

                Text(
                    text = "Masuk",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = RosePink,
                    modifier = Modifier.clickable(
                        onClick = onLoginClick
                    )
                )
            }
        }
    }
}

// Wrapper untuk pemanggilan RegisterScreen yang lama
@Composable
fun RegisterScreen(
    onRegisterClick: (String, String, String) -> Unit,
    onLoginClick: () -> Unit,
    errorMessage: String? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RosePink, Peach)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            AuthBrandHeader()
        }

        RegisterCard(
            onRegisterClick = onRegisterClick,
            onLoginClick = onLoginClick,
            errorMessage = errorMessage
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = DarkPlum
    )
}
