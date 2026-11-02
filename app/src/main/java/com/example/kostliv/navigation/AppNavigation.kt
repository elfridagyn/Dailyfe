
package com.example.kostliv.navigation

import android.net.Uri
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import com.example.kostliv.feature.dompetku.navigation.DompetKuNavigation
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuViewModel
import com.example.kostliv.feature.habit.HabitOverviewScreen
import com.example.kostliv.feature.habit.HabitViewModel
import com.example.kostliv.feature.profile.EditProfileScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.kostliv.feature.auth.LoginScreen
import com.example.kostliv.feature.auth.RegisterScreen
import com.example.kostliv.feature.home.HomeScreen
import com.example.kostliv.feature.profile.ProfileScreen
import com.example.kostliv.feature.profile.EditProfileScreen
import com.example.kostliv.feature.habit.HabitOverviewScreen
import com.example.kostliv.feature.habit.HabitViewModel

@Composable
fun AppNavigation() {

    var currentScreen by remember { mutableStateOf("login") }
    var currentTab by remember { mutableStateOf("home") }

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

    val habitViewModel: HabitViewModel = viewModel()

    val isAuthScreen =
        currentScreen == "login" || currentScreen == "register"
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
        containerColor = Color(0xFFFFF7F5),
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (!isAuthScreen) {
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
                        when (currentScreen) {
                            "habit" -> {
                                habitViewModel.openAddForm()
                            }

                            else -> {
                                currentScreen = when (currentScreen) {
                                    "splitbill" -> "splitbill_scan"
                                    "journal" -> "journal_form"
                                    "dompetku" -> "dompetku_form"
                                    "todo" -> "todo_form"
                                    "reminder" -> "reminder_form"
                                    else -> "home_form"
                                }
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            when (currentScreen) {

                // LOGIN
                "login" -> {
                    LoginScreen(
                        onLoginClick = { email, _ ->
                            profileEmail = email
                            currentScreen = "home"
                            currentTab = "home"
                        },
                        onRegisterClick = {
                            currentScreen = "register"
                        }
                    )
                }

                // REGISTER
                "register" -> {
                    RegisterScreen(
                        onRegisterClick = { name, email, _ ->
                            profileName = name
                            profileEmail = email
                            currentScreen = "home"
                            currentTab = "home"
                        },
                        onLoginClick = {
                            currentScreen = "login"
                        }
                    )
                }

                // HOME
                "home" -> {
                    HomeScreen(
                        profileName = profileName,
                        onFeatureClick = { screen ->
                            currentScreen = screen

                            currentTab = when (screen) {
                                "todo", "habit" -> "activity"
                                "dompetku" -> "finance"
                                "profile" -> "profile"
                                else -> "home"
                            }
                        }
                    )
                }

                // HABIT TRACKER
                "habit" -> {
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

                // PROFILE
                "profile" -> {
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

                // EDIT PROFILE
                "edit_profile" -> {
                    EditProfileScreen(
                        initialName = profileName,
                        initialEmail = profileEmail,
                        initialPhone = profilePhone,

                        onBack = {
                            currentScreen = "profile"
                        },

                        onSave = { name, email, phone ->
                            profileName = name
                            profileEmail = email
                            profilePhone = phone
                            currentScreen = "profile"
                        },

                        profileImageUri = profileImageUri,

                        onPhotoSelected = { uri ->
                            profileImageUri = uri
                        }
                    )
                }

                // PLACEHOLDER FITUR LAIN
                else -> {
                    FeaturePlaceholder(
                        screen = currentScreen,
                        onBack = {
                            currentScreen = when {
                                currentScreen.startsWith("dompetku_") -> "dompetku"
                                currentScreen.startsWith("todo_") -> "todo"
                                currentScreen.startsWith("reminder_") -> "reminder"
                                currentScreen.startsWith("journal_") -> "journal"
                                currentScreen.startsWith("splitbill_") -> "splitbill"
                                currentScreen.endsWith("_detail") -> "home"
                                else -> "home"
                            }

                            currentTab = when (currentScreen) {
                                "todo", "habit" -> "activity"
                                "dompetku" -> "finance"
                                else -> "home"
                            }
                        }
                    )
                }
            }
        }
    }
}

// HALAMAN SEMENTARA UNTUK FITUR YANG BELUM DIINTEGRASIKAN
@Composable
private fun FeaturePlaceholder(
    screen: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = screen.replace("_", " ").uppercase(),
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Halaman fitur sedang dalam proses pengembangan."
        )

        TextButton(
            onClick = onBack
        ) {
            Text("Kembali")
        }
    }
}
