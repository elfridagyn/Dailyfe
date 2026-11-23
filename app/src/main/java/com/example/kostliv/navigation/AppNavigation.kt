package com.example.kostliv.navigation

import android.net.Uri
import com.example.kostliv.ui.screens.SupabaseConnectionTestScreen
import androidx.compose.runtime.mutableIntStateOf
import com.example.kostliv.feature.reminder.ReminderNavGraph
import com.example.kostliv.feature.reminder.ReminderViewModel
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DocumentScanner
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.kostliv.data.ActionType
import com.example.kostliv.data.ActivityNotificationManager
import com.example.kostliv.data.NotificationCategory
import com.example.kostliv.feature.auth.AuthBrandHeader
import com.example.kostliv.feature.auth.WelcomeCard
import com.example.kostliv.feature.auth.LoginCard
import com.example.kostliv.feature.auth.RegisterCard
import com.example.kostliv.feature.auth.SplashScreen
import com.example.kostliv.feature.auth.ForgotPasswordScreen
import com.example.kostliv.feature.auth.ResetSentScreen
import com.example.kostliv.feature.auth.ResetPasswordScreen
import com.example.kostliv.feature.auth.RegisterSentScreen
import com.example.kostliv.feature.auth.viewmodel.AuthViewModel
import io.github.jan.supabase.auth.handleDeeplinks

import com.example.kostliv.feature.dompetku.navigation.DompetKuNavigation
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuViewModel

import com.example.kostliv.feature.habit.HabitOverviewScreen
import com.example.kostliv.feature.habit.HabitViewModel

import com.example.kostliv.feature.home.HomeScreen

import com.example.kostliv.feature.journal.screens.AddJournalScreen
import com.example.kostliv.feature.journal.screens.EditJournalScreen
import com.example.kostliv.feature.journal.screens.JournalDetailScreen
import com.example.kostliv.feature.journal.screens.JournalScreen
import com.example.kostliv.feature.journal.viewmodel.JournalUiEvent
import com.example.kostliv.feature.journal.viewmodel.JournalViewModel

import com.example.kostliv.feature.profile.EditProfileScreen
import com.example.kostliv.feature.profile.ProfileScreen
import com.example.kostliv.feature.profile.NotificationScreen
import com.example.kostliv.feature.profile.ActivityNotificationScreen
import com.example.kostliv.feature.profile.NotificationSettingsScreen
import com.example.kostliv.feature.profile.PrivacySecurityScreen
import com.example.kostliv.feature.profile.AppSettingsScreen
import com.example.kostliv.feature.profile.HelpScreen

import com.example.kostliv.feature.splitbill.SplitBillNavHost
import com.example.kostliv.feature.splitbill.viewmodel.SplitBillViewModel

import com.example.kostliv.feature.todo.model.TodoItem
import com.example.kostliv.feature.todo.model.ScheduleItem
import com.example.kostliv.feature.todo.TodoScheduleScreen

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


@Composable
fun AppNavigation(
    intent: android.content.Intent? = null
) {

    var currentScreen by remember {
        mutableStateOf("splash")
    }

    var previousScreen by remember {
        mutableStateOf("home")
    }

    var resetEmail by remember {
        mutableStateOf("")
    }

    var registerEmail by remember {
        mutableStateOf("")
    }

    var currentTab by remember {
        mutableStateOf("home")
    }

    // DATA TODO DAN SCHEDULE

    var todoItems by remember {
        mutableStateOf(
            listOf(
                TodoItem(
                    id = "todo-1",
                    title = "Mengerjakan tugas Android",
                    time = "09.00",
                    category = "Kuliah"
                ),
                TodoItem(
                    id = "todo-2",
                    title = "Membaca materi UI/UX",
                    time = "13.00",
                    category = "Belajar"
                ),
                TodoItem(
                    id = "todo-3",
                    title = "Membeli kebutuhan kos",
                    time = "17.00",
                    category = "Pribadi"
                )
            )
        )
    }

    var scheduleItems by remember {
        mutableStateOf<List<ScheduleItem>>(emptyList())
    }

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

    var hideBalance by remember {
        mutableStateOf(false)
    }

    var currentCurrency by remember {
        mutableStateOf("IDR (Rp)")
    }

    // DATA SPLIT BILL

    var isSplitBillSubScreen by remember {
        mutableStateOf(false)
    }

    var scanReceiptRequest by remember {
        mutableIntStateOf(0)
    }

    // DATA JOURNAL

    var selectedJournalId by remember {
        mutableStateOf<String?>(null)
    }

    var addReminderRequest by remember {
        mutableIntStateOf(0)
    }

    // VIEWMODEL


    val authViewModel: AuthViewModel = viewModel()
    val habitViewModel: HabitViewModel = viewModel()
    val dompetKuViewModel: DompetKuViewModel = viewModel()
    val splitBillViewModel: SplitBillViewModel = viewModel()
    val journalViewModel: JournalViewModel = viewModel()
    val reminderViewModel: ReminderViewModel = viewModel()

    val authUiState by authViewModel.uiState.collectAsState()
    LaunchedEffect(authUiState.logoutCompleted) {
        if (authUiState.logoutCompleted) {
            currentScreen = "welcome"
            currentTab = "home"
            splitBillViewModel.clearBills()
            dompetKuViewModel.clearData()

            authViewModel.consumeLogoutCompleted()
        }
    }
// NAVIGASI SETELAH LOGIN BERHASIL
    LaunchedEffect(authUiState.isLoggedIn) {
        if (authUiState.isLoggedIn) {
            profileEmail = authUiState.userEmail
            profileName = authUiState.userName
            splitBillViewModel.fetchSplitBills()
            dompetKuViewModel.fetchDompetKuData()

            currentScreen = "home"
            currentTab = "home"
        }
    }

// NAVIGASI SETELAH REGISTER BERHASIL
    LaunchedEffect(authUiState.registrationCompleted) {
        if (authUiState.registrationCompleted) {
            registerEmail = authUiState.userEmail
            profileName = authUiState.userName
            profileEmail = authUiState.userEmail

            currentScreen = "register_sent"

            authViewModel.consumeRegistrationCompleted()
        }
    }

// NAVIGASI SETELAH EMAIL RESET TERKIRIM
    LaunchedEffect(authUiState.resetEmailSent) {
        if (authUiState.resetEmailSent) {
            resetEmail = authUiState.userEmail
            currentScreen = "reset_sent"

            authViewModel.consumeResetEmailSent()
        }
    }

// HANDLE DEEP LINK (MISAL RESET PASSWORD RECOVERY)
    LaunchedEffect(intent) {
        if (intent != null) {
            val data = intent.data
            if (data != null && data.scheme == "dailyfe" && data.host == "auth-callback") {
                val isRecovery = data.encodedFragment?.contains("type=recovery") == true ||
                        data.getQueryParameter("type") == "recovery" ||
                        data.toString().contains("type=recovery")

                try {
                    com.example.kostliv.data.remote.SupabaseClient.client.handleDeeplinks(
                        intent = intent,
                        onSessionSuccess = {
                            if (isRecovery) {
                                currentScreen = "reset_password"
                            }
                        },
                        onError = {
                            if (isRecovery) {
                                currentScreen = "reset_password"
                            }
                        }
                    )
                } catch (_: Exception) {}

                if (isRecovery) {
                    currentScreen = "reset_password"
                }
            }
        }
    }

    LaunchedEffect(authUiState.passwordResetCompleted) {
        if (authUiState.passwordResetCompleted) {
            currentScreen = "login"
            authViewModel.consumePasswordResetCompleted()
        }
    }

    // NAVIGASI JOURNAL SETELAH OPERASI REMOTE SUKSES
    LaunchedEffect(Unit) {
        journalViewModel.uiEvent.collect { event ->
            when (event) {
                is JournalUiEvent.SaveSuccess,
                is JournalUiEvent.UpdateSuccess,
                is JournalUiEvent.DeleteSuccess -> {
                    selectedJournalId = null
                    currentScreen = "journal"
                }
            }
        }
    }

    val dompetKuUiState by dompetKuViewModel.uiState.collectAsState()
    val journalUiState by journalViewModel.uiState.collectAsState()

    // PERHITUNGAN UANG HARIAN

    val calendar = Calendar.getInstance()

    val selectedCalendar = Calendar.getInstance().apply {
        set(Calendar.YEAR, dompetKuUiState.selectedYear)
        set(Calendar.MONTH, dompetKuUiState.selectedMonth - 1)
    }

    val isCurrentMonth =
        calendar.get(Calendar.MONTH) == dompetKuUiState.selectedMonth - 1 &&
                calendar.get(Calendar.YEAR) == dompetKuUiState.selectedYear

    val daysInMonth = selectedCalendar.getActualMaximum(
        Calendar.DAY_OF_MONTH
    )

    val daysRemaining = if (isCurrentMonth) {
        daysInMonth - calendar.get(Calendar.DAY_OF_MONTH) + 1
    } else {
        daysInMonth
    }

    val dailyAllowance = if (daysRemaining > 0) {
        dompetKuUiState.totalBudgetRemaining / daysRemaining
    } else {
        0L
    }

    // UANG TERSISA

    val remainingMoney = dompetKuUiState.totalBudgetRemaining



    // KONDISI HALAMAN

    val isAuthScreen = currentScreen in listOf(
        "splash",
        "welcome",
        "login",
        "register",
        "forgot_password",
        "reset_sent",
        "reset_password",
        "register_sent",
        "supabase_test"
    )

    val isAuthCardScreen = currentScreen in listOf(
        "welcome",
        "login",
        "register"
    )

    val isDompetKuSubScreen =
        (currentScreen == "dompetku" ||
                currentScreen == "dompetku_form") &&
                !dompetKuUiState.isRootDashboard

    val isJournalSubScreen =
        currentScreen in listOf(
            "journal_form",
            "journal_detail",
            "journal_edit"
        )

    val isProfileSubScreen =
        currentScreen in listOf(
            "edit_profile",
            "notifications",
            "activity_notifications",
            "privacy_security",
            "app_settings",
            "help"
        )

    val habitUiState by habitViewModel.uiState.collectAsState()

    // BACK HANDLER AUTENTIKASI

    BackHandler(
        enabled = isAuthScreen && currentScreen != "splash"
    ) {
        currentScreen = when (currentScreen) {
            "welcome" -> "welcome"
            "login", "register" -> "welcome"
            "forgot_password", "reset_sent", "reset_password", "register_sent" -> "login"
            else -> "welcome"
        }

        authViewModel.clearMessage()
    }

    // BACK HANDLER FITUR

    BackHandler(
        enabled = !isAuthScreen && currentScreen != "home"
    ) {
        currentScreen = when (currentScreen) {

            "journal_edit" -> "journal_detail"
            "journal_detail" -> "journal"
            "journal_form" -> "journal"

            "activity_notifications" -> if (previousScreen == "home") "home" else "profile"
            "notifications" -> "profile"
            "edit_profile" -> "profile"
            "privacy_security" -> "profile"
            "app_settings" -> "profile"
            "help" -> "profile"

            "profile",
            "habit",
            "dompetku",
            "todo",
            "journal" -> "home"

            else -> "home"
        }

        if (currentScreen == "home") {
            currentTab = "home"
        }
    }

    // TOMBOL TENGAH NAVBAR

    val centerAction = when (currentScreen) {

        "splitbill" -> BottomAction(
            icon = Icons.Outlined.DocumentScanner,
            label = "Scan"
        )

        "journal" -> BottomAction(
            icon = Icons.Outlined.Add,
            label = "Tulis"
        )

        "reminder" -> BottomAction(
            icon = Icons.Outlined.Add,
            label = "Tambah Pengingat"
        )

        else -> BottomAction(
            icon = Icons.Outlined.Add,
            label = "Tambah"
        )
    }

    // TAMPILKAN SPLASH SCREEN DULU TANPA SCAFFOLD / TRANSISI

    if (currentScreen == "splash") {
        SplashScreen(
            onContinue = {
                currentScreen = "welcome"
            }
        )
        return
    }

    // SCAFFOLD UTAMA

    Scaffold(
        containerColor = Color(0xFFFFF7F5),
        contentWindowInsets = WindowInsets(0),

        bottomBar = {

            if (
                !isAuthScreen &&
                !isDompetKuSubScreen &&
                !isSplitBillSubScreen &&
                !isJournalSubScreen &&
                !isProfileSubScreen
            ) {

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

                            "dompetku", "home" -> {
                                dompetKuViewModel.openAddExpenseForm()
                                currentScreen = "dompetku"
                                currentTab = "finance"
                            }

                            "reminder" -> {
                                addReminderRequest++
                            }

                            "splitbill" -> scanReceiptRequest++
                            "journal" -> currentScreen = "journal_form"
                            "todo" -> currentScreen = "todo_form"

                        }
                    }
                )
            }
        }

    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFFF7F5))
                .padding(innerPadding)
        ) {

            // AUTH CARD SCREEN

            if (isAuthCardScreen) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFE98FA8),
                                    Color(0xFFF4A58A)
                                )
                            )
                        )
                ) {

                    // HEADER DAILYFE

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        AuthBrandHeader()
                    }

                    // ANIMASI KARTU AUTENTIKASI

                    AnimatedContent(
                        targetState = currentScreen,

                        transitionSpec = {

                            (
                                    slideInVertically(
                                        animationSpec = tween(400)
                                    ) { fullHeight ->
                                        fullHeight
                                    } + fadeIn(
                                        animationSpec = tween(300)
                                    )
                                    ) togetherWith (
                                    slideOutVertically(
                                        animationSpec = tween(350)
                                    ) { fullHeight ->
                                        -fullHeight
                                    } + fadeOut(
                                        animationSpec = tween(200)
                                    )
                                    )
                        },

                        label = "Auth Card Transition"

                    ) { cardScreen ->

                        when (cardScreen) {

                            // WELCOME CARD

                            "welcome" -> {

                                WelcomeCard(
                                    onLoginClick = {
                                        authViewModel.clearMessage()
                                        currentScreen = "login"
                                    },

                                    onRegisterClick = {
                                        authViewModel.clearMessage()
                                        currentScreen = "register"
                                    }
                                )
                            }

                            // LOGIN CARD

                            "login" -> {

                                LoginCard(
                                    errorMessage = authUiState.errorMessage,

                                    onLoginClick = { email, password ->
                                        authViewModel.login(email, password)
                                    },

                                    onRegisterClick = {
                                        authViewModel.clearMessage()
                                        currentScreen = "register"
                                    },

                                    onForgotPasswordClick = {
                                        authViewModel.clearMessage()
                                        currentScreen = "forgot_password"
                                    }
                                )
                            }

                            // REGISTER CARD

                            "register" -> {

                                RegisterCard(
                                    errorMessage = authUiState.errorMessage,

                                    onRegisterClick = { name, email, password ->
                                        authViewModel.register(
                                            name = name,
                                            email = email,
                                            password = password
                                        )
                                    },

                                    onLoginClick = {
                                        authViewModel.clearMessage()
                                        currentScreen = "login"
                                    }
                                )
                            }
                        }
                    }
                }

            } else {

                // ANIMASI HALAMAN LAIN

                AnimatedContent(
                    targetState = currentScreen,

                    transitionSpec = {

                        (
                                fadeIn(
                                    animationSpec = tween(
                                        durationMillis = 400
                                    )
                                ) +
                                        slideInVertically(
                                            animationSpec = tween(
                                                durationMillis = 400
                                            ),
                                            initialOffsetY = { fullHeight ->
                                                fullHeight / 8
                                            }
                                        )
                                ) togetherWith (
                                fadeOut(
                                    animationSpec = tween(
                                        durationMillis = 250
                                    )
                                ) +
                                        slideOutVertically(
                                            animationSpec = tween(
                                                durationMillis = 250
                                            ),
                                            targetOffsetY = { fullHeight ->
                                                -fullHeight / 8
                                            }
                                        )
                                )
                    },

                    label = "Dailyfe Page Transition"

                ) { screen ->

                    when (screen) {
                        // SUPABASE CONNECTION TEST

                        "supabase_test" -> {

                            SupabaseConnectionTestScreen()

                        }

                        // FORGOT PASSWORD

                        "forgot_password" -> {

                            ForgotPasswordScreen(
                                errorMessage = authUiState.errorMessage,

                                onBackClick = {
                                    authViewModel.clearMessage()
                                    currentScreen = "login"
                                },

                                onSendClick = { email ->
                                    authViewModel.sendResetEmail(email)
                                }
                            )
                        }

                        // RESET SENT

                        "reset_sent" -> {

                            ResetSentScreen(
                                email = resetEmail,

                                onBackToLogin = {
                                    authViewModel.clearMessage()
                                    currentScreen = "login"
                                }
                            )
                        }

                        // RESET PASSWORD (BUAT PASSWORD BARU)

                        "reset_password" -> {

                            ResetPasswordScreen(
                                errorMessage = authUiState.errorMessage,
                                isLoading = authUiState.isLoading,

                                onBackClick = {
                                    authViewModel.clearMessage()
                                    currentScreen = "login"
                                },

                                onSubmitClick = { newPassword, _ ->
                                    authViewModel.updatePassword(newPassword)
                                }
                            )
                        }

                        // REGISTER SENT

                        "register_sent" -> {

                            RegisterSentScreen(
                                email = registerEmail,

                                onBackToLogin = {
                                    authViewModel.clearMessage()
                                    currentScreen = "login"
                                }
                            )
                        }

                        // HOME

                        "home" -> {

                            HomeScreen(
                                profileName = profileName,
                                remainingMoney = remainingMoney,
                                dailyAllowance = dailyAllowance,
                                hasBudget = dompetKuUiState.totalBudgetLimit > 0L,
                                todoItems = todoItems,
                                scheduleItems = scheduleItems,

                                onFeatureClick = { destination ->

                                    currentScreen = destination

                                    currentTab = when (destination) {
                                        "todo" -> "activity"
                                        "dompetku" -> "finance"
                                        "profile" -> "profile"
                                        else -> "home"
                                    }
                                },

                                onNotificationClick = {
                                    previousScreen = currentScreen
                                    currentScreen = "activity_notifications"
                                }
                            )
                        }

                        // DOMPETKU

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

                        // HABIT TRACKER

                        "habit" -> {

                            HabitOverviewScreen(
                                viewModel = habitViewModel,
                                onBackClick = {
                                    currentScreen = "home"
                                    currentTab = "home"
                                }
                            )
                        }

                        // SPLIT BILL

                        "splitbill" -> {

                            SplitBillNavHost(
                                onExit = {
                                    currentScreen = "home"
                                    currentTab = "home"
                                },
                                profileName = profileName,
                                scanRequest = scanReceiptRequest,
                                onSubScreenChange = { isSubScreen ->
                                    isSplitBillSubScreen = isSubScreen
                                },
                                splitBillViewModel = splitBillViewModel,
                                dompetKuViewModel = dompetKuViewModel
                            )
                        }

                        // TODO SCHEDULE

                        "todo" -> {

                            TodoScheduleScreen(
                                todoItems = todoItems,
                                scheduleItems = scheduleItems,

                                onTodoCheckedChange = { todoId, isChecked ->

                                    val targetTodo = todoItems.find { it.id == todoId }
                                    val title = targetTodo?.title ?: "Tugas"
                                    ActivityNotificationManager.addNotification(
                                        title = if (isChecked) "Tugas Selesai" else "Status Tugas Diubah",
                                        message = "${if (isChecked) "Menyelesaikan" else "Membatalkan penyelesaian"} tugas '$title'",
                                        category = NotificationCategory.TODO,
                                        actionType = ActionType.UPDATE
                                    )

                                    todoItems = todoItems.map { todo ->

                                        if (todo.id == todoId) {

                                            todo.copy(
                                                isCompleted = isChecked
                                            )

                                        } else {

                                            todo
                                        }
                                    }
                                }
                            )
                        }

                        // REMINDER

                        // REMINDER

                        "reminder" -> {

                            ReminderNavGraph(
                                onExit = {
                                    currentScreen = "home"
                                    currentTab = "home"
                                },

                                showAddButton = false,

                                addReminderRequest = addReminderRequest,

                                viewModel = reminderViewModel
                            )
                        }

                        // PROFILE

                        "profile" -> {

                            ProfileScreen(
                                profileName = profileName,
                                profileEmail = profileEmail,
                                profileImageUri = profileImageUri,
                                completedTaskCount = todoItems.count { it.isCompleted },
                                completedHabitCount = habitUiState.completedCount,
                                totalHabitCount = habitUiState.totalCount,
                                onEditProfile = {
                                    currentScreen = "edit_profile"
                                },
                                onActivityNotificationsClick = {
                                    previousScreen = currentScreen
                                    currentScreen = "activity_notifications"
                                },
                                onNotificationsClick = {
                                    previousScreen = currentScreen
                                    currentScreen = "notifications"
                                },
                                onPrivacySecurityClick = {
                                    currentScreen = "privacy_security"
                                },
                                onAppSettingsClick = {
                                    currentScreen = "app_settings"
                                },
                                onHelpClick = {
                                    currentScreen = "help"
                                },
                                onLogout = {
                                    authViewModel.logout()
                                }
                            )
                        }

                        // ACTIVITY NOTIFICATIONS

                        "activity_notifications" -> {
                            ActivityNotificationScreen(
                                onBack = {
                                    currentScreen = if (previousScreen == "home") "home" else "profile"
                                }
                            )
                        }

                        // NOTIFICATIONS SETTINGS

                        "notifications" -> {
                            NotificationSettingsScreen(
                                onBack = {
                                    currentScreen = "profile"
                                }
                            )
                        }

                        // PRIVACY & SECURITY

                        "privacy_security" -> {
                            PrivacySecurityScreen(
                                hideBalance = hideBalance,
                                onHideBalanceChanged = { enabled ->
                                    hideBalance = enabled
                                },
                                onChangePassword = { newPassword ->
                                    authViewModel.updatePassword(newPassword)
                                },
                                onDeleteAccount = {
                                    authViewModel.logout()
                                },
                                onBack = {
                                    currentScreen = "profile"
                                }
                            )
                        }

                        // APP SETTINGS

                        "app_settings" -> {
                            AppSettingsScreen(
                                currentCurrency = currentCurrency,
                                onCurrencyChanged = { currency ->
                                    currentCurrency = currency
                                },
                                onBack = {
                                    currentScreen = "profile"
                                }
                            )
                        }

                        // HELP / BANTUAN

                        "help" -> {
                            HelpScreen(
                                onBack = {
                                    currentScreen = "profile"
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
                                    authViewModel.updateProfile(name) { success, _ ->
                                        if (success) {
                                            profileName = name
                                        }
                                    }
                                    profileEmail = email
                                    profilePhone = phone

                                    ActivityNotificationManager.addNotification(
                                        title = "Profil Diperbarui",
                                        message = "Mengubah profil pengguna menjadi '$name'",
                                        category = NotificationCategory.PROFILE,
                                        actionType = ActionType.EDIT
                                    )

                                    currentScreen = "profile"
                                },

                                profileImageUri = profileImageUri,

                                onPhotoSelected = { uri ->
                                    profileImageUri = uri
                                }
                            )
                        }

                        // JOURNAL OVERVIEW

                        "journal" -> {

                            JournalScreen(
                                uiState = journalUiState,

                                onCardClick = { journalId ->

                                    selectedJournalId = journalId

                                    currentScreen = "journal_detail"
                                },

                                onMoodFilterSelected = { mood ->
                                    journalViewModel.selectMoodFilter(mood)
                                },

                                onDayChartClick = { daySummary ->
                                    journalViewModel.selectGraphDay(daySummary)
                                },

                                onAddNewJournal = {
                                    currentScreen = "journal_form"
                                },

                                onBackClick = {
                                    currentScreen = "home"
                                    currentTab = "home"
                                }
                            )
                        }

                        // TAMBAH JURNAL

                        "journal_form" -> {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            AddJournalScreen(
                                onBack = {
                                    currentScreen = "journal"
                                },

                                onSave = { newEntry ->
                                    val (bytes, fileName, mimeType) = readBytesAndNameFromUri(context, newEntry.photoUri)
                                    journalViewModel.addJournal(newEntry, bytes, fileName, mimeType)
                                }
                            )
                        }

                        // DETAIL JURNAL

                        "journal_detail" -> {

                            val currentEntry =
                                journalUiState.entries.find {
                                    it.id == selectedJournalId
                                }

                            JournalDetailScreen(
                                entry = currentEntry,

                                onBack = {
                                    currentScreen = "journal"
                                },

                                onEdit = { journalId ->

                                    selectedJournalId = journalId

                                    currentScreen = "journal_edit"
                                },

                                onDelete = { journalId ->

                                    journalViewModel.deleteJournal(journalId)
                                }
                            )
                        }

                        // EDIT JURNAL

                        "journal_edit" -> {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            val currentEntry =
                                journalUiState.entries.find {
                                    it.id == selectedJournalId
                                }

                            EditJournalScreen(
                                entry = currentEntry,

                                onBack = {
                                    currentScreen = "journal_detail"
                                },

                                onSave = { updatedEntry ->
                                    val oldPhotoUri = currentEntry?.photoUri
                                    val newPhotoUri = updatedEntry.photoUri
                                    val removeImage = oldPhotoUri != null && newPhotoUri == null
                                    val isNewImage = newPhotoUri != null && newPhotoUri != oldPhotoUri && newPhotoUri.startsWith("content://")

                                    val (bytes, fileName, mimeType) = if (isNewImage) {
                                        readBytesAndNameFromUri(context, newPhotoUri)
                                    } else {
                                        Triple(null, null, null)
                                    }

                                    journalViewModel.updateJournal(
                                        updatedEntry = updatedEntry,
                                        newImageBytes = bytes,
                                        newImageFileName = fileName,
                                        newImageMimeType = mimeType,
                                        removeExistingImage = removeImage
                                    )

                                    journalViewModel.selectMoodFilter(null)
                                }
                            )
                        }

                        // PLACEHOLDER FITUR LAIN

                        else -> {

                            FeaturePlaceholder(
                                screen = screen,

                                onBack = {

                                    currentScreen = when {

                                        screen.startsWith("dompetku_") ->
                                            "dompetku"

                                        screen.startsWith("todo_") ->
                                            "todo"

                                        screen.startsWith("reminder_") ->
                                            "reminder"

                                        screen.startsWith("journal_") ->
                                            "journal"

                                        screen.startsWith("splitbill_") ->
                                            "splitbill"

                                        else -> "home"
                                    }

                                    currentTab = when (currentScreen) {

                                        "todo" -> "activity"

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
    }
}


// PLACEHOLDER HALAMAN

@Composable
private fun FeaturePlaceholder(
    screen: String,
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = screen
                .replace("_", " ")
                .uppercase(),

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

private fun readBytesAndNameFromUri(context: android.content.Context, uriString: String?): Triple<ByteArray?, String?, String?> {
    if (uriString.isNullOrBlank() || !uriString.startsWith("content://")) return Triple(null, null, null)
    return try {
        val uri = Uri.parse(uriString)
        val mimeType = context.contentResolver.getType(uri)
        val inputStream = context.contentResolver.openInputStream(uri)
        val bytes = inputStream?.readBytes()
        var fileName = "journal_image_${System.currentTimeMillis()}.jpg"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex != -1) {
                fileName = cursor.getString(nameIndex) ?: fileName
            }
        }
        Triple(bytes, fileName, mimeType)
    } catch (_: Exception) {
        Triple(null, null, null)
    }
}