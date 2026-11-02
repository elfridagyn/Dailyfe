
package com.example.kostliv.navigation

import android.net.Uri
import com.example.kostliv.feature.auth.viewmodel.AuthViewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.example.kostliv.feature.dompetku.navigation.DompetKuNavigation
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuViewModel

@Composable
fun AppNavigation() {

    // NAVIGASI UTAMA
    var currentScreen by remember { mutableStateOf("login") }
    var currentTab by remember { mutableStateOf("home") }

    // DATA PROFIL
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

    // VIEWMODEL
    val authViewModel: AuthViewModel = viewModel()
    val habitViewModel: HabitViewModel = viewModel()
    val dompetKuViewModel: DompetKuViewModel = viewModel()

    val dompetKuUiState by dompetKuViewModel.uiState.collectAsState()
    val authUiState by authViewModel.uiState.collectAsState()

    // KONDISI HALAMAN
    val isAuthScreen =
        currentScreen == "login" || currentScreen == "register"

    val isDompetKuSubScreen =
        (currentScreen == "dompetku" ||
                currentScreen == "dompetku_form") &&
                !dompetKuUiState.isRootDashboard

    // TOMBOL TENGAH NAVBAR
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
            // Navbar disembunyikan pada login, register,
            // dan halaman turunan DompetKu.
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

                            "dompetku" -> {
                                dompetKuViewModel.openAddExpenseForm()
                            }

                            else -> {
                                currentScreen = when (currentScreen) {
                                    "splitbill" -> "splitbill_scan"
                                    "journal" -> "journal_form"
                                    "todo" -> "todo_form"
                                    "reminder" -> "reminder_form"
                                    else -> "home_form"
                                }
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

                "login" -> {
                    LoginScreen(
                        errorMessage = authUiState.errorMessage,

                        onLoginClick = { email, password ->
                            val isSuccess = authViewModel.login(email, password)

                            if (isSuccess) {
                                profileEmail = email
                                profileName = email.substringBefore("@")
                                currentScreen = "home"
                                currentTab = "home"
                            }
                        },

                        onRegisterClick = {
                            authViewModel.clearMessage()
                            currentScreen = "register"
                        }
                    )
                }

                "register" -> {
                    RegisterScreen(
                        errorMessage = authUiState.errorMessage,

                        onRegisterClick = { name, email, password ->
                            val isSuccess = authViewModel.register(
                                name = name,
                                email = email,
                                password = password
                            )

                            if (isSuccess) {
                                profileName = name
                                profileEmail = email

                                authViewModel.clearMessage()
                                currentScreen = "login"
                            }
                        },

                        onLoginClick = {
                            authViewModel.clearMessage()
                            currentScreen = "login"
                        }
                    )
                }

                // HOME
                "home" -> {
                    HomeScreen(
                        profileName = profileName,

                        onFeatureClick = { screen ->
                            if (screen == "dompetku") {
                                dompetKuViewModel.openDashboard()
                            }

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

                // DOMPETKU
                "dompetku" -> {
                    DompetKuNavigation(
                        viewModel = dompetKuViewModel
                    )
                }

                // MEMBUKA FORM TAMBAH DOMPETKU
                "dompetku_form" -> {
                    LaunchedEffect(Unit) {
                        dompetKuViewModel.openAddExpenseForm()
                        currentScreen = "dompetku"
                    }
                }

                // HABIT TRACKER
                "habit" -> {
                    HabitOverviewScreen(
                        viewModel = habitViewModel
                    )
                }

                // PROFILE
                "profile" -> {
                    ProfileScreen(
                        profileName = profileName,
                        profileEmail = profileEmail,
                        profileImageUri = profileImageUri,

                        onEditProfile = {
                            currentScreen = "edit_profile"
                        },

                        onLogout = {
                            authViewModel.logout()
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
                                currentScreen.startsWith("dompetku_") ->
                                    "dompetku"

                                currentScreen.startsWith("todo_") ->
                                    "todo"

                                currentScreen.startsWith("reminder_") ->
                                    "reminder"

                                currentScreen.startsWith("journal_") ->
                                    "journal"

                                currentScreen.startsWith("splitbill_") ->
                                    "splitbill"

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

// PLACEHOLDER HALAMAN YANG BELUM DIINTEGRASIKAN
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
