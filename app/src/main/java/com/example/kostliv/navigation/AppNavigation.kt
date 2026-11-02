package com.example.kostliv.navigation

import android.net.Uri
import com.example.kostliv.feature.dompetku.navigation.DompetKuNavigation
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuViewModel
import com.example.kostliv.feature.habit.HabitOverviewScreen
import com.example.kostliv.feature.habit.HabitViewModel
import com.example.kostliv.feature.profile.EditProfileScreen
import androidx.compose.foundation.layout.Box
import com.example.kostliv.feature.profile.ProfileScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.feature.auth.LoginScreen
import com.example.kostliv.feature.auth.RegisterScreen
import com.example.kostliv.feature.home.HomeScreen

private val BackgroundColor = Color(0xFFFFF7F5)
private val RosePink = Color(0xFFE98FA8)
private val DarkPlum = Color(0xFF493B45)

@Composable
fun AppNavigation() {

    // Mulai dari halaman login
    var currentScreen by remember { mutableStateOf("login") }
    var profileName by remember {
        mutableStateOf("Elfrida Gyon Widad")
    }
    var profileEmail by remember {
        mutableStateOf("elfrida@email.com")
    }
    var profilePhone by remember {
        mutableStateOf("08xxxxxxxxxx")
    }
    var profileImageUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var currentTab by remember { mutableStateOf("home") }
    val habitViewModel = remember { HabitViewModel() }
    val dompetKuViewModel = remember { DompetKuViewModel() }
    val dompetKuUiState by dompetKuViewModel.uiState.collectAsState()

    val isAuthScreen = currentScreen == "login" || currentScreen == "register"
    val isDompetKuSubScreen =
        (currentScreen == "dompetku" || currentScreen == "dompetku_form") && !dompetKuUiState.isRootDashboard

    val centerAction = when (currentScreen) {
        "splitbill" -> BottomAction(
            icon = Icons.Outlined.QrCodeScanner,
            label = "Scan"
        )

        "journal" -> BottomAction(
            icon = Icons.Outlined.Add,
            label = "Tulis"
        )

        else -> BottomAction(
            icon = Icons.Outlined.Add,
            label = "Tambah"
        )
    }

    Scaffold(
        containerColor = BackgroundColor,
        contentWindowInsets = WindowInsets(0.dp),

        bottomBar = {
            // Navbar disembunyikan di login, register, dan sub-screen DompetKu
            if (!isAuthScreen && !isDompetKuSubScreen) {
                DynamicBottomBar(
                    currentTab = currentTab,
                    centerAction = centerAction,

                    onTabSelected = { tab ->
                        currentTab = tab

                        if (tab == "finance") {
                            dompetKuViewModel.openDashboard()
                        }

                        currentScreen = when (tab) {
                            "home" -> "home"
                            "activity" -> "todo"
                            "finance" -> "dompetku"
                            "profile" -> "profile"
                            else -> "home"
                        }
                    },

                    onCenterAction = {
                        if (currentScreen == "dompetku") {
                            dompetKuViewModel.openAddExpenseForm()
                        } else {
                            currentScreen = when (currentScreen) {
                                "splitbill" -> "splitbill_scan"
                                "journal" -> "journal_form"
                                "dompetku" -> "dompetku_form"
                                "todo" -> "todo_form"
                                "habit" -> "habit_form"
                                "reminder" -> "reminder_form"
                                else -> "home_form"
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->

        when (currentScreen) {

            "login" -> LoginScreen(
                onLoginClick = { email, password ->
                    if (email.isNotBlank() && password.isNotBlank()) {
                        currentScreen = "home"
                        currentTab = "home"
                    }
                },
                onRegisterClick = { currentScreen = "register" }
            )

            "register" -> RegisterScreen(
                onRegisterClick = { name, email, password ->
                    if (
                        name.isNotBlank() &&
                        email.isNotBlank() &&
                        password.isNotBlank()
                    ) {
                        // Simulasi pendaftaran berhasil
                        currentScreen = "login"
                    }
                },
                onLoginClick = { currentScreen = "login" }
            )

            "home" -> HomeScreen(
                profileName = profileName,
                onFeatureClick = { screen ->
                    if (screen == "dompetku") {
                        dompetKuViewModel.openDashboard()
                    }
                    currentScreen = screen

                    currentTab = when (screen) {
                        "todo" -> "activity"
                        "dompetku" -> "finance"
                        else -> "home"
                    }
                },
                modifier = Modifier.padding(innerPadding)
            )

            "dompetku" -> {
                DompetKuNavigation(
                    viewModel = dompetKuViewModel
                )
            }

            "dompetku_form" -> {
                LaunchedEffect(Unit) {
                    dompetKuViewModel.openAddExpenseForm()
                    currentScreen = "dompetku"
                }
            }

            "habit" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    HabitOverviewScreen(
                        viewModel = habitViewModel
                    )
                }
            }
            "profile" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    ProfileScreen(
                        profileName = profileName,
                        profileEmail = profileEmail,
                        profileImageUri = profileImageUri,
                        onEditProfile = {
                            currentScreen = "edit_profile"
                        },
                        onLogout = {
                            currentScreen = "login"
                            currentTab = "home"
                        }
                    )
                }
            }
            "edit_profile" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    EditProfileScreen(
                        initialName = profileName,
                        initialEmail = profileEmail,
                        initialPhone = profilePhone,
                        profileImageUri = profileImageUri,
                        onBack = {
                            currentScreen = "profile"
                        },
                        onSave = { name, email, phone ->
                            profileName = name
                            profileEmail = email
                            profilePhone = phone
                            currentScreen = "profile"
                        },
                        onPhotoSelected = { uri ->
                            profileImageUri = uri
                        }
                    )
                }
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundColor)
                    .padding(innerPadding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.Top
            ) {

                Text(
                    text = "Dailyfe",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlum
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = when (currentScreen) {
                        "todo" -> "To-do List & Schedule"
                        "dompetku" -> "DompetKu"
                        "habit" -> "Habit Tracker"
                        "reminder" -> "Reminders"
                        "journal" -> "Journal & Mood"
                        "splitbill" -> "Split Bill"
                        "profile" -> "Profil"
                        "edit_profile" -> "Edit Profil"
                        "splitbill_scan" -> "Scan Struk"
                        "journal_form" -> "Tulis Jurnal"
                        "dompetku_form" -> "Tambah Transaksi"
                        "todo_form" -> "Tambah Kegiatan"
                        "habit_form" -> "Tambah Kebiasaan"
                        "reminder_form" -> "Tambah Pengingat"
                        "home_form" -> "Tambah Aktivitas"
                        else -> "Halaman Dailyfe"
                    },
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkPlum
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Halaman ini masih dalam tahap pengembangan.",
                    fontSize = 14.sp,
                    color = DarkPlum
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        currentScreen = "home"
                        currentTab = "home"
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RosePink
                    )
                ) {
                    Text(
                        text = "Kembali ke Beranda",
                        color = Color.White
                    )
                }
            }
        }
    }
}
