package com.example.kostliv.navigation

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

import com.example.kostliv.data.ActionType
import com.example.kostliv.data.ActivityNotificationManager
import com.example.kostliv.data.NotificationCategory
import com.example.kostliv.data.remote.SupabaseClient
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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kostliv.feature.dompetku.model.TransactionCategory
import com.example.kostliv.feature.dompetku.model.TransactionType
import com.example.kostliv.feature.dompetku.screens.CategoryBudgetScreen
import com.example.kostliv.feature.dompetku.screens.DompetKuScreen
import com.example.kostliv.feature.dompetku.screens.MonthlyBudgetScreen
import com.example.kostliv.feature.dompetku.screens.TransactionDetailScreen
import com.example.kostliv.feature.dompetku.screens.TransactionFormScreen
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuScreenRoute
import androidx.navigation.navigation
import androidx.navigation.NavHostController
import androidx.navigation.NavGraphBuilder
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuViewModel
import com.example.kostliv.feature.habit.*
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
import com.example.kostliv.feature.reminder.ReminderListScreen
import com.example.kostliv.feature.reminder.ReminderDetailScreen
import com.example.kostliv.feature.reminder.ReminderFormScreen
import com.example.kostliv.feature.reminder.ReminderViewModel
import com.example.kostliv.feature.splitbill.SplitBillDraft
import com.example.kostliv.feature.splitbill.viewmodel.SplitBillViewModel
import com.example.kostliv.feature.todo.TodoScheduleScreen
import com.example.kostliv.feature.todo.ScheduleRepository
import com.example.kostliv.feature.todo.TaskRepository
import com.example.kostliv.feature.todo.model.TodoItem
import com.example.kostliv.feature.todo.model.ScheduleItem
import com.example.kostliv.ui.screens.SupabaseConnectionTestScreen

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks

import screens.AddTaskScreen
import screens.AddScheduleScreen
import screens.DetailTaskScreen

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun AppNavigation(
    intent: android.content.Intent? = null
) {

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val scheduleRepository = remember {
        ScheduleRepository()
    }

    val taskRepository = remember {
        TaskRepository()
    }

    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route.orEmpty().substringBefore('/')
    val currentScreen = when {
        route.startsWith("dompetku_") -> "dompetku"
        route.startsWith("splitbill_") -> "splitbill"
        route.startsWith("reminder_") -> "reminder"
        route.startsWith("habit_") -> "habit"
        route.isEmpty() -> "splash"
        else -> route
    }

    fun open(target: String) {
        if (navController.currentDestination?.route == target) return
        if (target in setOf("home", "welcome", "login")) {
            if (!navController.popBackStack(target, false)) {
                navController.navigate(target) {
                    popUpTo(navController.graph.id)
                    launchSingleTop = true
                }
            }
        } else if (!navController.popBackStack(target, false)) {
            navController.navigate(target) { launchSingleTop = true }
        }
    }

    var resetEmail by rememberSaveable {
        mutableStateOf("")
    }

    var registerEmail by rememberSaveable {
        mutableStateOf("")
    }

    val currentTab = when {
        currentScreen == "dompetku" -> "finance"
        currentScreen.startsWith("todo") -> "activity"
        currentScreen == "profile" -> "profile"
        else -> "home"
    }

    // DATA TODO DAN SCHEDULE

    var todoItems by remember {
        mutableStateOf<List<TodoItem>>(emptyList())
    }

    var scheduleItems by remember {
        mutableStateOf<List<ScheduleItem>>(emptyList())
    }

    // NAVIGASI FITUR TODO

    var showTodoAddOptions by remember {
        mutableStateOf(false)
    }

    // DATA PROFIL

    var profileName by remember {
        mutableStateOf("Pengguna")
    }

    var profileEmail by remember {
        mutableStateOf("")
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

    // VIEWMODEL

    val authViewModel: AuthViewModel = viewModel()
    val habitViewModel: HabitViewModel = viewModel()
    val dompetKuViewModel: DompetKuViewModel = viewModel()
    val splitBillViewModel: SplitBillViewModel = viewModel()
    val journalViewModel: JournalViewModel = viewModel()
    val reminderViewModel: ReminderViewModel = viewModel()

    val authUiState by authViewModel.uiState.collectAsState()

    // LOGOUT

    LaunchedEffect(authUiState.logoutCompleted) {
        if (authUiState.logoutCompleted) {
            navController.navigate("login") { popUpTo(navController.graph.id) }

            splitBillViewModel.clearBills()
            dompetKuViewModel.clearData()

            // Bersihkan jadwal dari state lokal saat logout.
            scheduleItems = emptyList()

            // Bersihkan tugas dari state lokal saat logout.
            todoItems = emptyList()

            authViewModel.consumeLogoutCompleted()
        }
    }

    LaunchedEffect(authUiState.userEmail, authUiState.userName) {
        if (authUiState.userEmail.isNotBlank()) profileEmail = authUiState.userEmail
        if (authUiState.userName.isNotBlank()) profileName = authUiState.userName
    }

    // NAVIGASI SETELAH LOGIN BERHASIL

    LaunchedEffect(authUiState.isLoggedIn) {
        if (authUiState.isLoggedIn) {
            profileEmail = authUiState.userEmail
            profileName = authUiState.userName

            splitBillViewModel.fetchSplitBills()
            dompetKuViewModel.fetchDompetKuData()

            // Ambil jadwal milik pengguna yang sedang login.
            scheduleRepository.getSchedules()
                .onSuccess { schedules ->
                    scheduleItems = schedules
                }
                .onFailure { error ->
                    android.util.Log.e(
                        "ScheduleRepository",
                        "Gagal mengambil jadwal",
                        error
                    )
                }

            // Ambil tugas milik pengguna yang sedang login.
            taskRepository.getTasks()
                .onSuccess { tasks ->
                    todoItems = tasks
                }
                .onFailure { error ->
                    android.util.Log.e(
                        "TaskRepository",
                        "Gagal mengambil tugas",
                        error
                    )

                    Toast.makeText(
                        context,
                        "Gagal memuat tugas: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            if (navController.currentDestination?.route in setOf("login", "register", "welcome")) open("home")
        }
    }

    // NAVIGASI SETELAH REGISTER BERHASIL

    LaunchedEffect(authUiState.registrationCompleted) {
        if (authUiState.registrationCompleted) {
            registerEmail = authUiState.userEmail
            profileName = authUiState.userName
            profileEmail = authUiState.userEmail

            open("register_sent")

            authViewModel.consumeRegistrationCompleted()
        }
    }

    // NAVIGASI SETELAH EMAIL RESET TERKIRIM

    LaunchedEffect(authUiState.resetEmailSent) {
        if (authUiState.resetEmailSent) {
            resetEmail = authUiState.userEmail
            open("reset_sent")

            authViewModel.consumeResetEmailSent()
        }
    }

    // HANDLE DEEP LINK

    LaunchedEffect(intent) {
        if (intent != null) {
            val data = intent.data

            if (
                data != null &&
                data.scheme == "dailyfe" &&
                data.host == "auth-callback"
            ) {
                val isRecovery =
                    data.encodedFragment?.contains("type=recovery") == true ||
                            data.getQueryParameter("type") == "recovery" ||
                            data.toString().contains("type=recovery")

                try {
                    SupabaseClient.client.handleDeeplinks(
                        intent = intent,
                        onSessionSuccess = {
                            if (isRecovery) {
                                open("reset_password")
                            }
                        },
                        onError = {
                            if (isRecovery) {
                                open("reset_password")
                            }
                        }
                    )
                } catch (_: Exception) {
                }

                if (isRecovery) {
                    open("reset_password")
                }
            }
        }
    }

    LaunchedEffect(authUiState.passwordResetCompleted) {
        if (authUiState.passwordResetCompleted) {
            open("login")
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

                    open("journal")
                }
            }
        }
    }

    val dompetKuUiState by dompetKuViewModel.uiState.collectAsState()

    // Keep the feature state in sync with the single navigation back stack.
    LaunchedEffect(entry) {
        val arguments = entry?.arguments
        val destination = entry?.destination?.route
        val walletRoute = when (destination) {
            DompetKuNavRoutes.DASHBOARD -> DompetKuScreenRoute.Dashboard
            DompetKuNavRoutes.DETAIL -> DompetKuScreenRoute.Detail(arguments?.getString("transactionId").orEmpty())
            DompetKuNavRoutes.FORM -> DompetKuScreenRoute.Form(
                isEdit = arguments?.getBoolean("isEdit") ?: false,
                editTransactionId = arguments?.getString("transactionId")?.takeIf { it.isNotBlank() },
                initialType = runCatching {
                    TransactionType.valueOf(arguments?.getString("type").orEmpty())
                }.getOrDefault(TransactionType.EXPENSE)
            )
            DompetKuNavRoutes.MONTHLY_BUDGET -> DompetKuScreenRoute.MonthlyBudgetRoute
            DompetKuNavRoutes.CATEGORY_BUDGET -> DompetKuScreenRoute.CategoryBudgetRoute(
                runCatching {
                    TransactionCategory.valueOf(arguments?.getString("categoryName").orEmpty())
                }.getOrDefault(TransactionCategory.MAKANAN)
            )
            else -> null
        }
        walletRoute?.let(dompetKuViewModel::syncCurrentRoute)
    }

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

    val isDompetKuSubScreen = currentScreen == "dompetku" && route != DompetKuNavRoutes.DASHBOARD
    val isSplitBillSubScreen = currentScreen == "splitbill" && route != "splitbill"

    val isJournalSubScreen = currentScreen in listOf(
        "journal_form",
        "journal_detail",
        "journal_edit"
    )

    val isProfileSubScreen = currentScreen in listOf(
        "edit_profile",
        "notifications",
        "activity_notifications",
        "privacy_security",
        "app_settings",
        "help"
    )

    val isTodoSubScreen = currentScreen in listOf(
        "todo_form",
        "todo_detail",
        "todo_edit",
        "todo_schedule_form",
        "todo_schedule_edit"
    )

    val habitUiState by habitViewModel.uiState.collectAsState()

    LaunchedEffect(habitUiState.currentScreen, route) {
        if (route.startsWith("habit_") && habitUiState.currentScreen == HabitScreenType.OVERVIEW) open("habit")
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
                !isProfileSubScreen &&
                !isTodoSubScreen
            ) {
                DynamicBottomBar(
                    currentTab = currentTab,
                    centerAction = centerAction,

                    onTabSelected = { tab ->

                        val destination = when (tab) {
                            "activity" -> "todo"
                            "finance" -> DompetKuNavRoutes.DASHBOARD
                            "profile" -> "profile"
                            else -> "home"
                        }
                        navController.navigate(destination) {
                            popUpTo("home")
                            launchSingleTop = true
                        }
                    },

                    onCenterAction = {
                        when (currentScreen) {
                            "habit" -> {
                                habitViewModel.openAddForm()
                                open("habit_add")
                            }

                            "dompetku", "home" -> {
                                if (currentScreen == "home") open(DompetKuNavRoutes.DASHBOARD)
                                open(DompetKuNavRoutes.form())

                            }

                            "reminder" -> {
                                open("reminder_add")
                            }

                            "splitbill" -> {
                                splitBillViewModel.clearCurrentBill()
                                open("splitbill_scan")
                            }

                            "journal" -> {
                                open("journal_form")
                            }

                            "todo" -> {
                                showTodoAddOptions = true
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
                .background(Color(0xFFFFF7F5))
                .padding(innerPadding)
        ) {

            NavHost(navController = navController, startDestination = "splash") {
                composable("splash") {
                    SplashScreen(onContinue = {
                        val signedIn = authUiState.isLoggedIn || SupabaseClient.client.auth.currentUserOrNull() != null
                        navController.navigate(if (signedIn) "home" else "login") {
                            popUpTo("splash") { inclusive = true }
                        }
                    })
                }
                composable("welcome") {
                    BackHandler { authViewModel.clearMessage(); open("welcome") }
                    AuthCardLayout {
                        WelcomeCard(
                            onLoginClick = {
                                authViewModel.clearMessage()
                                open("login")
                            },
                            onRegisterClick = {
                                authViewModel.clearMessage()
                                open("register")
                            }
                        )
                    }
                }
                composable("login") {
                    BackHandler { authViewModel.clearMessage(); open("welcome") }
                    AuthCardLayout {
                        LoginCard(
                            errorMessage = authUiState.errorMessage,

                            onLoginClick = { email, password ->
                                authViewModel.login(email, password)
                            },

                            onRegisterClick = {
                                authViewModel.clearMessage()
                                open("register")
                            },

                            onForgotPasswordClick = {
                                authViewModel.clearMessage()
                                open("forgot_password")
                            }
                        )
                    }
                }
                composable("register") {
                    BackHandler { authViewModel.clearMessage(); open("welcome") }
                    AuthCardLayout {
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
                                open("login")
                            }
                        )
                    }
                }
                composable("supabase_test") {

                    SupabaseConnectionTestScreen()
                }
                composable("forgot_password") {
                    BackHandler { authViewModel.clearMessage(); open("login") }
                    ForgotPasswordScreen(
                        errorMessage = authUiState.errorMessage,

                        onBackClick = {
                            authViewModel.clearMessage()
                            open("login")
                        },

                        onSendClick = { email ->
                            authViewModel.sendResetEmail(email)
                        }
                    )
                }
                composable("reset_sent") {
                    BackHandler { authViewModel.clearMessage(); open("login") }
                    ResetSentScreen(
                        email = resetEmail,
                        onBackToLogin = {
                            authViewModel.clearMessage()
                            open("login")
                        }
                    )
                }
                composable("reset_password") {
                    BackHandler { authViewModel.clearMessage(); open("login") }
                    ResetPasswordScreen(
                        errorMessage = authUiState.errorMessage,
                        isLoading = authUiState.isLoading,

                        onBackClick = {
                            authViewModel.clearMessage()
                            open("login")
                        },

                        onSubmitClick = { newPassword, _ ->
                            authViewModel.updatePassword(newPassword)
                        }
                    )
                }
                composable("register_sent") {
                    BackHandler { authViewModel.clearMessage(); open("login") }
                    RegisterSentScreen(
                        email = registerEmail,
                        onBackToLogin = {
                            authViewModel.clearMessage()
                            open("login")
                        }
                    )
                }
                composable("home") {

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

                    val remainingMoney = dompetKuUiState.totalBudgetRemaining

                    HomeScreen(
                        profileName = profileName,
                        remainingMoney = remainingMoney,
                        dailyAllowance = dailyAllowance,
                        hasBudget = dompetKuUiState.totalBudgetLimit > 0L,
                        todoItems = todoItems,
                        scheduleItems = scheduleItems,

                        onFeatureClick = { destination -> open(destination) },

                        onNotificationClick = {
                            open("activity_notifications")
                        }
                    )
                }
                navigation(startDestination = DompetKuNavRoutes.DASHBOARD, route = "dompetku") {
                    dompetKuDestinations(navController, dompetKuViewModel)
                }
                composable("habit") {
                    HabitOverviewContent(habitUiState, habitViewModel::selectDate, habitViewModel::previousWeek,
                        habitViewModel::nextWeek, { habit ->
                            habitViewModel.selectHabitForDetail(habit)
                            open("habit_detail")
                        }, { habitViewModel.toggleCheckHabit(it, habitUiState.selectedDate) },
                        habitViewModel::loadHabits, { open("home") })
                }
                composable("habit_detail") {
                    BackHandler { habitViewModel.navigateBackToOverview(); open("home") }
                    HabitDetailContent(habitUiState, { habitViewModel.navigateBackToOverview(); open("habit") },
                        { habit -> habitViewModel.openEditForm(habit); open("habit_edit") },
                        habitViewModel::deleteHabit, habitViewModel::toggleCheckHabit)
                }
                listOf("habit_add", "habit_edit").forEach { form ->
                    composable(form) {
                        BackHandler { habitViewModel.navigateBackToOverview(); open("home") }
                        HabitFormContent(habitUiState, { habitViewModel.navigateBackToOverview(); open("habit") }, habitViewModel::saveHabit)
                    }
                }
                splitBillDestinations(navController, splitBillViewModel, dompetKuViewModel, { profileName })
                composable("todo") {

                    TodoScheduleScreen(
                        todoItems = todoItems,
                        scheduleItems = scheduleItems,

                        onTodoCheckedChange = { todoId, isChecked ->
                            val targetTodo = todoItems.find {
                                it.id == todoId
                            }

                            if (targetTodo != null) {
                                val updatedTodo = targetTodo.copy(
                                    isCompleted = isChecked,
                                    completedAt = if (isChecked) {
                                        SimpleDateFormat(
                                            "dd MMM yyyy, HH.mm",
                                            Locale("id", "ID")
                                        ).format(Date())
                                    } else {
                                        ""
                                    }
                                )

                                coroutineScope.launch {
                                    taskRepository.updateTask(updatedTodo)
                                        .onSuccess {
                                            todoItems = todoItems.map { todo ->
                                                if (todo.id == todoId) {
                                                    updatedTodo
                                                } else {
                                                    todo
                                                }
                                            }

                                            ActivityNotificationManager.addNotification(
                                                title = if (isChecked) {
                                                    "Tugas Selesai"
                                                } else {
                                                    "Status Tugas Diubah"
                                                },
                                                message = "${if (isChecked) "Menyelesaikan" else "Membatalkan penyelesaian"} tugas '${targetTodo.title}'",
                                                category = NotificationCategory.TODO,
                                                actionType = ActionType.UPDATE
                                            )
                                        }
                                        .onFailure { error ->
                                            Toast.makeText(
                                                context,
                                                "Gagal memperbarui tugas: ${error.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                }
                            }
                        },

                        onTodoClick = { todoId ->
                            open("todo_detail/${Uri.encode(todoId)}")
                        },

                        onAddTaskClick = {

                            open("todo_form")
                        },

                        onScheduleClick = { scheduleId ->
                            open("todo_schedule_edit/${Uri.encode(scheduleId)}")
                        }
                    )
                }
                listOf("todo_form", "todo_edit").forEach { screen ->
                    val path = if (screen.endsWith("_edit")) "$screen/{id}" else screen
                    composable(path) { entry ->
                        val editingTask = if (screen == "todo_edit") {
                            todoItems.find {
                                it.id == entry.arguments?.getString("id")
                            }
                        } else {
                            null
                        }

                        if (screen == "todo_edit" && editingTask == null) {
                            LaunchedEffect(Unit) {
                                open("todo")
                            }
                        } else {
                            AddTaskScreen(
                                initialTask = editingTask,

                                onBack = {
                                    navController.popBackStack()
                                },

                                onSave = { title, description, priority, label, deadline ->
                                    val taskTime = deadline.substringAfterLast(" ").trim()

                                    val taskToSave = if (editingTask == null) {
                                        TodoItem(
                                            id = UUID.randomUUID().toString(),
                                            title = title,
                                            time = taskTime,
                                            category = label,
                                            deadline = deadline,
                                            priority = priority,
                                            description = description,
                                            label = label
                                        )
                                    } else {
                                        editingTask.copy(
                                            title = title,
                                            time = taskTime,
                                            category = label,
                                            deadline = deadline,
                                            priority = priority,
                                            description = description,
                                            label = label
                                        )
                                    }

                                    coroutineScope.launch {
                                        val result = if (editingTask == null) {
                                            taskRepository.addTask(taskToSave)
                                        } else {
                                            taskRepository.updateTask(taskToSave)
                                        }

                                        result.onSuccess {
                                            if (editingTask == null) {
                                                todoItems = todoItems + taskToSave

                                                ActivityNotificationManager.addNotification(
                                                    title = "Tugas Ditambahkan",
                                                    message = "Menambahkan tugas '$title'",
                                                    category = NotificationCategory.TODO,
                                                    actionType = ActionType.UPDATE
                                                )
                                            } else {
                                                todoItems = todoItems.map { task ->
                                                    if (task.id == taskToSave.id) {
                                                        taskToSave
                                                    } else {
                                                        task
                                                    }
                                                }

                                                ActivityNotificationManager.addNotification(
                                                    title = "Tugas Diperbarui",
                                                    message = "Mengubah tugas '$title'",
                                                    category = NotificationCategory.TODO,
                                                    actionType = ActionType.UPDATE
                                                )
                                            }

                                            open("todo")

                                        }.onFailure { error ->
                                            Toast.makeText(
                                                context,
                                                "Gagal menyimpan tugas: ${error.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
                composable("todo_detail/{id}") { entry ->

                    val selectedTask = todoItems.find {
                        it.id == entry.arguments?.getString("id")
                    }

                    if (selectedTask == null) {
                        LaunchedEffect(Unit) {
                            open("todo")
                        }
                    } else {
                        DetailTaskScreen(
                            task = selectedTask,

                            onBack = {
                                open("todo")
                            },

                            onToggleComplete = {
                                val completed = !selectedTask.isCompleted

                                val updatedTask = selectedTask.copy(
                                    isCompleted = completed,
                                    completedAt = if (completed) {
                                        SimpleDateFormat(
                                            "dd MMM yyyy, HH.mm",
                                            Locale("id", "ID")
                                        ).format(Date())
                                    } else {
                                        ""
                                    }
                                )

                                coroutineScope.launch {
                                    taskRepository.updateTask(updatedTask)
                                        .onSuccess {
                                            todoItems = todoItems.map { task ->
                                                if (task.id == selectedTask.id) {
                                                    updatedTask
                                                } else {
                                                    task
                                                }
                                            }
                                        }
                                        .onFailure { error ->
                                            Toast.makeText(
                                                context,
                                                "Gagal memperbarui status tugas: ${error.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                }
                            },

                            onEdit = {
                                open("todo_edit/${Uri.encode(selectedTask.id)}")
                            },

                            onDelete = {
                                coroutineScope.launch {
                                    taskRepository.deleteTask(selectedTask.id)
                                        .onSuccess {
                                            todoItems = todoItems.filter {
                                                it.id != selectedTask.id
                                            }

                                            open("todo")

                                            ActivityNotificationManager.addNotification(
                                                title = "Tugas Dihapus",
                                                message = "Menghapus tugas '${selectedTask.title}'",
                                                category = NotificationCategory.TODO,
                                                actionType = ActionType.UPDATE
                                            )
                                        }
                                        .onFailure { error ->
                                            Toast.makeText(
                                                context,
                                                "Gagal menghapus tugas: ${error.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                }
                            }
                        )
                    }
                }
                listOf("todo_schedule_form", "todo_schedule_edit").forEach { screen ->
                    val path = if (screen.endsWith("_edit")) "$screen/{id}" else screen
                    composable(path) { entry ->
                        val editingSchedule =
                            if (screen == "todo_schedule_edit") {
                                scheduleItems.find {
                                    it.id == entry.arguments?.getString("id")
                                }
                            } else {
                                null
                            }

                        if (
                            screen == "todo_schedule_edit" &&
                            editingSchedule == null
                        ) {
                            LaunchedEffect(Unit) {
                                open("todo")
                            }
                        } else {
                            AddScheduleScreen(
                                initialSchedule = editingSchedule,

                                onBack = {

                                    open("todo")
                                },

                                onSave = { schedule ->
                                    coroutineScope.launch {
                                        val result =
                                            if (editingSchedule == null) {
                                                scheduleRepository.addSchedule(schedule)
                                            } else {
                                                scheduleRepository.updateSchedule(schedule)
                                            }

                                        result.onSuccess {
                                            scheduleItems =
                                                if (editingSchedule == null) {
                                                    scheduleItems + schedule
                                                } else {
                                                    scheduleItems.map { item ->
                                                        if (item.id == schedule.id) {
                                                            schedule
                                                        } else {
                                                            item
                                                        }
                                                    }
                                                }

                                            ActivityNotificationManager.addNotification(
                                                title = if (editingSchedule == null) {
                                                    "Jadwal Ditambahkan"
                                                } else {
                                                    "Jadwal Diperbarui"
                                                },
                                                message = if (editingSchedule == null) {
                                                    "Menambahkan jadwal '${schedule.courseName}'"
                                                } else {
                                                    "Mengubah jadwal '${schedule.courseName}'"
                                                },
                                                category = NotificationCategory.TODO,
                                                actionType = ActionType.UPDATE
                                            )

                                            open("todo")

                                        }

                                        result.onFailure { error ->
                                            Toast.makeText(
                                                context,
                                                error.message ?: "Gagal menyimpan jadwal",
                                                Toast.LENGTH_LONG
                                            ).show()

                                            android.util.Log.e(
                                                "ScheduleRepository",
                                                "Gagal menyimpan jadwal",
                                                error
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
                reminderDestinations(navController, reminderViewModel, ::open)
                composable("profile") {

                    ProfileScreen(
                        profileName = profileName,
                        profileEmail = profileEmail,
                        profileImageUri = profileImageUri,
                        completedTaskCount = todoItems.count {
                            it.isCompleted
                        },
                        completedHabitCount = habitUiState.completedCount,
                        totalHabitCount = habitUiState.totalCount,

                        onEditProfile = {
                            open("edit_profile")
                        },

                        onActivityNotificationsClick = {

                            open("activity_notifications")
                        },

                        onNotificationsClick = {

                            open("notifications")
                        },

                        onPrivacySecurityClick = {
                            open("privacy_security")
                        },

                        onAppSettingsClick = {
                            open("app_settings")
                        },

                        onHelpClick = {
                            open("help")
                        },

                        onLogout = {
                            authViewModel.logout()
                        }
                    )
                }
                composable("activity_notifications") {

                    ActivityNotificationScreen(onBack = { navController.popBackStack() })
                }
                composable("notifications") {

                    NotificationSettingsScreen(
                        onBack = {
                            open("profile")
                        }
                    )
                }
                composable("privacy_security") {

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
                            open("profile")
                        }
                    )
                }
                composable("app_settings") {

                    AppSettingsScreen(
                        currentCurrency = currentCurrency,

                        onCurrencyChanged = { currency ->
                            currentCurrency = currency
                        },

                        onBack = {
                            open("profile")
                        }
                    )
                }
                composable("help") {

                    HelpScreen(
                        onBack = {
                            open("profile")
                        }
                    )
                }
                composable("edit_profile") {

                    EditProfileScreen(
                        initialName = profileName,
                        initialEmail = profileEmail,
                        initialPhone = profilePhone,

                        onBack = {
                            open("profile")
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

                            open("profile")
                        },

                        profileImageUri = profileImageUri,

                        onPhotoSelected = { uri ->
                            profileImageUri = uri
                        }
                    )
                }
                journalDestinations(navController, journalViewModel)
            }

            // DIALOG PILIHAN TAMBAH AKTIVITAS

            if (showTodoAddOptions && currentScreen == "todo") {
                AlertDialog(
                    onDismissRequest = {
                        showTodoAddOptions = false
                    },

                    title = {
                        Text("Tambah Aktivitas")
                    },

                    text = {
                        Column {
                            TextButton(
                                onClick = {
                                    showTodoAddOptions = false

                                    open("todo_form")
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Tambah Tugas")
                            }

                            TextButton(
                                onClick = {
                                    showTodoAddOptions = false

                                    open("todo_schedule_form")
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Tambah Jadwal Kuliah")
                            }
                        }
                    },

                    confirmButton = {
                        TextButton(
                            onClick = {
                                showTodoAddOptions = false
                            }
                        ) {
                            Text("Batal")
                        }
                    }
                )
            }
        }
    }
}

private fun readBytesAndNameFromUri(
    context: android.content.Context,
    uriString: String?
): Triple<ByteArray?, String?, String?> {

    if (
        uriString.isNullOrBlank() ||
        !uriString.startsWith("content://")
    ) {
        return Triple(null, null, null)
    }

    return try {
        val uri = Uri.parse(uriString)
        val mimeType = context.contentResolver.getType(uri)
        val inputStream = context.contentResolver.openInputStream(uri)
        val bytes = inputStream?.use { it.readBytes() }

        var fileName =
            "journal_image_${System.currentTimeMillis()}.jpg"

        context.contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )?.use { cursor ->

            val nameIndex = cursor.getColumnIndex(
                android.provider.OpenableColumns.DISPLAY_NAME
            )

            if (cursor.moveToFirst() && nameIndex != -1) {
                fileName = cursor.getString(nameIndex) ?: fileName
            }
        }

        Triple(bytes, fileName, mimeType)

    } catch (_: Exception) {
        Triple(null, null, null)
    }
}

@Composable
private fun AuthCardLayout(content: @Composable () -> Unit) {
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

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            AuthBrandHeader()
        }
        content()
    }
}

private object DompetKuNavRoutes {
    const val DASHBOARD = "dompetku_dashboard"
    const val DETAIL = "dompetku_detail/{transactionId}"
    const val FORM = "dompetku_form?isEdit={isEdit}&transactionId={transactionId}&type={type}"
    const val MONTHLY_BUDGET = "dompetku_monthly_budget"
    const val CATEGORY_BUDGET = "dompetku_category_budget/{categoryName}"

    fun detail(transactionId: String): String = "dompetku_detail/${Uri.encode(transactionId)}"

    fun form(
        isEdit: Boolean = false,
        transactionId: String? = null,
        type: TransactionType = TransactionType.EXPENSE
    ): String {
        val txPart = if (transactionId != null) Uri.encode(transactionId) else ""
        return "dompetku_form?isEdit=$isEdit&transactionId=$txPart&type=${type.name}"
    }

    fun categoryBudget(category: TransactionCategory): String =
        "dompetku_category_budget/${category.name}"
}

private fun NavGraphBuilder.dompetKuDestinations(navController: NavHostController, viewModel: DompetKuViewModel) {
    val navigateToDashboard = { navController.popBackStack(DompetKuNavRoutes.DASHBOARD, false); Unit }
    composable(DompetKuNavRoutes.DASHBOARD) {
        val uiState by viewModel.uiState.collectAsState()
        DompetKuScreen(
            uiState = uiState,
            onSelectFilter = viewModel::selectFilter,
            onSelectMonthYear = viewModel::selectMonthYear,
            onTransactionClick = { txId ->
                navController.navigate(DompetKuNavRoutes.detail(txId))
            },
            onOpenMonthlyBudget = {
                navController.navigate(DompetKuNavRoutes.MONTHLY_BUDGET)
            },
            onOpenAddExpense = {
                navController.navigate(
                    DompetKuNavRoutes.form(isEdit = false, type = TransactionType.EXPENSE)
                )
            },
            onOpenAddIncome = {
                navController.navigate(
                    DompetKuNavRoutes.form(isEdit = false, type = TransactionType.INCOME)
                )
            }
        )
    }

    composable(
        route = DompetKuNavRoutes.DETAIL,
        arguments = listOf(
            navArgument("transactionId") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val txId = backStackEntry.arguments?.getString("transactionId").orEmpty()
        val uiState by viewModel.uiState.collectAsState()
        val transaction = uiState.allTransactions.find { it.id == txId }
        TransactionDetailScreen(
            transaction = transaction,
            onBackClick = { navController.popBackStack() },
            onEditClick = { id ->
                val txType = viewModel.getTransactionById(id)?.type ?: TransactionType.EXPENSE
                navController.navigate(
                    DompetKuNavRoutes.form(isEdit = true, transactionId = id, type = txType)
                )
            },
            onDeleteConfirm = { id ->
                viewModel.deleteTransaction(id)
                navController.popBackStack(DompetKuNavRoutes.DASHBOARD, inclusive = false)
            }
        )
    }

    composable(
        route = DompetKuNavRoutes.FORM,
        arguments = listOf(
            navArgument("isEdit") {
                type = NavType.BoolType
                defaultValue = false
            },
            navArgument("transactionId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
            navArgument("type") {
                type = NavType.StringType
                defaultValue = TransactionType.EXPENSE.name
            }
        )
    ) { backStackEntry ->
        val uiState by viewModel.uiState.collectAsState()
        val args = backStackEntry.arguments
        val isEdit = args?.getBoolean("isEdit") ?: false
        val editTxId = args?.getString("transactionId")?.takeIf { it.isNotBlank() }
        val typeName = args?.getString("type") ?: TransactionType.EXPENSE.name
        val initialType = runCatching { TransactionType.valueOf(typeName) }
            .getOrDefault(TransactionType.EXPENSE)
        val existingTx = editTxId?.let { viewModel.getTransactionById(it) }

        TransactionFormScreen(
            isEdit = isEdit,
            existingTransaction = existingTx,
            initialType = initialType,
            defaultMonth = uiState.selectedMonth,
            defaultYear = uiState.selectedYear,
            onBackClick = {
                if (!navController.popBackStack()) {
                    navigateToDashboard()
                }
            },
            onSaveNew = { type, title, amount, category, day, month, year, notes, receiptUri, receiptFileName ->
                viewModel.addTransaction(
                    type = type,
                    title = title,
                    amount = amount,
                    category = category,
                    day = day,
                    month = month,
                    year = year,
                    notes = notes,
                    receiptUri = receiptUri,
                    receiptFileName = receiptFileName
                )
                navigateToDashboard()
            },
            onSaveEdit = { id, type, title, amount, category, day, month, year, notes, receiptUri, receiptFileName ->
                viewModel.updateTransaction(
                    transactionId = id,
                    type = type,
                    title = title,
                    amount = amount,
                    category = category,
                    day = day,
                    month = month,
                    year = year,
                    notes = notes,
                    receiptUri = receiptUri,
                    receiptFileName = receiptFileName
                )
                navController.popBackStack()
            }
        )
    }

    composable(DompetKuNavRoutes.MONTHLY_BUDGET) {
        val uiState by viewModel.uiState.collectAsState()
        MonthlyBudgetScreen(
            uiState = uiState,
            onBackClick = { navController.popBackStack() },
            onSelectMonthYear = viewModel::selectMonthYear,
            onOpenCategoryBudget = { category ->
                navController.navigate(DompetKuNavRoutes.categoryBudget(category))
            },
            onSaveBudgetConfirm = {
                navController.popBackStack(DompetKuNavRoutes.DASHBOARD, inclusive = false)
            }
        )
    }

    composable(
        route = DompetKuNavRoutes.CATEGORY_BUDGET,
        arguments = listOf(
            navArgument("categoryName") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val catName = backStackEntry.arguments?.getString("categoryName")
            ?: TransactionCategory.MAKANAN.name
        val initialCategory = runCatching { TransactionCategory.valueOf(catName) }
            .getOrDefault(TransactionCategory.MAKANAN)

        CategoryBudgetScreen(
            initialCategory = initialCategory,
            getCategoryLimit = { category -> viewModel.getCategoryBudgetLimit(category) },
            getCategoryUsed = { category -> viewModel.getCategoryUsedAmount(category) },
            onBackClick = { navController.popBackStack() },
            onSaveBudget = { category, limit ->
                viewModel.saveCategoryBudget(category, limit)
                navController.popBackStack()
            },
            onDeleteBudget = { category ->
                viewModel.deleteCategoryBudget(category)
                navController.popBackStack()
            }
        )
    }
}

private object JournalNavRoutes {
    const val OVERVIEW = "journal"
    const val FORM = "journal_form"
    const val DETAIL = "journal_detail/{journalId}"
    const val EDIT = "journal_edit/{journalId}"

    fun detail(journalId: String) = "journal_detail/${Uri.encode(journalId)}"
    fun edit(journalId: String) = "journal_edit/${Uri.encode(journalId)}"
}

private fun NavGraphBuilder.journalDestinations(
    navController: NavHostController,
    journalViewModel: JournalViewModel
) {
    composable(JournalNavRoutes.OVERVIEW) {
        val uiState by journalViewModel.uiState.collectAsState()
        JournalScreen(
            uiState = uiState,
            onCardClick = { id -> navController.navigate(JournalNavRoutes.detail(id)) },
            onMoodFilterSelected = { mood -> journalViewModel.selectMoodFilter(mood) },
            onDayChartClick = { daySummary -> journalViewModel.selectGraphDay(daySummary) },
            onAddNewJournal = { navController.navigate(JournalNavRoutes.FORM) },
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(JournalNavRoutes.FORM) {
        val context = LocalContext.current
        AddJournalScreen(
            onBack = { navController.popBackStack() },
            onSave = { newEntry ->
                val (bytes, fileName, mimeType) = readBytesAndNameFromUri(context, newEntry.photoUri)
                journalViewModel.addJournal(newEntry, bytes, fileName, mimeType)
            }
        )
    }

    composable(
        route = JournalNavRoutes.DETAIL,
        arguments = listOf(navArgument("journalId") { type = NavType.StringType })
    ) { backStackEntry ->
        val journalId = backStackEntry.arguments?.getString("journalId")
        val uiState by journalViewModel.uiState.collectAsState()
        val currentEntry = uiState.entries.find { it.id == journalId }

        JournalDetailScreen(
            entry = currentEntry,
            onBack = { navController.popBackStack() },
            onEdit = { id -> navController.navigate(JournalNavRoutes.edit(id)) },
            onDelete = { id -> journalViewModel.deleteJournal(id) }
        )
    }

    composable(
        route = JournalNavRoutes.EDIT,
        arguments = listOf(navArgument("journalId") { type = NavType.StringType })
    ) { backStackEntry ->
        val context = LocalContext.current
        val journalId = backStackEntry.arguments?.getString("journalId")
        val uiState by journalViewModel.uiState.collectAsState()
        val currentEntry = uiState.entries.find { it.id == journalId }

        EditJournalScreen(
            entry = currentEntry,
            onBack = { navController.popBackStack() },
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
}

private fun NavGraphBuilder.splitBillDestinations(
    navController: NavHostController,
    splitBillViewModel: SplitBillViewModel,
    dompetKuViewModel: DompetKuViewModel,
    userName: () -> String
) {
    navigation(startDestination = "splitbill", route = "splitbill_graph") {
        composable("splitbill") { entry ->
            val owner = remember(entry) { navController.getBackStackEntry("splitbill_graph") }
            val draft: SplitBillDraft = viewModel(owner)
            draft.Overview(
                splitBillViewModel = splitBillViewModel,
                onOpenScan = { navController.navigate("splitbill_scan") },
                onOpenCalculateManual = { navController.navigate("splitbill_calculate_manual") },
                onOpenHistory = { navController.navigate("splitbill_history") },
                onOpenDetail = { navController.navigate("splitbill_detail") },
                onBack = { navController.popBackStack() }
            )
        }
        composable("splitbill_history") { entry ->
            val owner = remember(entry) { navController.getBackStackEntry("splitbill_graph") }
            val draft: SplitBillDraft = viewModel(owner)
            draft.History(
                splitBillViewModel = splitBillViewModel,
                onOpenDetail = { navController.navigate("splitbill_detail") },
                onBack = { navController.popBackStack() }
            )
        }
        composable("splitbill_scan") { entry ->
            val owner = remember(entry) { navController.getBackStackEntry("splitbill_graph") }
            val draft: SplitBillDraft = viewModel(owner)
            draft.Scan(
                onOpenReview = { navController.navigate("splitbill_review") },
                onBack = { navController.popBackStack() }
            )
        }
        composable("splitbill_review") { entry ->
            val owner = remember(entry) { navController.getBackStackEntry("splitbill_graph") }
            val draft: SplitBillDraft = viewModel(owner)
            draft.Review(
                onOpenEditReceipt = { navController.navigate("splitbill_edit_receipt") },
                onOpenParticipants = { navController.navigate("splitbill_participants") },
                onBack = { navController.popBackStack() }
            )
        }
        composable("splitbill_edit_receipt") { entry ->
            val owner = remember(entry) { navController.getBackStackEntry("splitbill_graph") }
            val draft: SplitBillDraft = viewModel(owner)
            draft.EditReceipt(
                onBack = { navController.popBackStack() }
            )
        }
        composable("splitbill_participants") { entry ->
            val owner = remember(entry) { navController.getBackStackEntry("splitbill_graph") }
            val draft: SplitBillDraft = viewModel(owner)
            draft.Participants(
                profileName = userName(),
                onOpenAllocation = { navController.navigate("splitbill_allocation") },
                onBack = { navController.popBackStack() }
            )
        }
        composable("splitbill_allocation") { entry ->
            val owner = remember(entry) { navController.getBackStackEntry("splitbill_graph") }
            val draft: SplitBillDraft = viewModel(owner)
            draft.Allocation(
                profileName = userName(),
                onOpenDetail = { navController.navigate("splitbill_detail") },
                onBack = { navController.popBackStack() }
            )
        }
        composable("splitbill_calculate_manual") { entry ->
            val owner = remember(entry) { navController.getBackStackEntry("splitbill_graph") }
            val draft: SplitBillDraft = viewModel(owner)
            draft.CalculateManual(
                profileName = userName(),
                onOpenDetail = { navController.navigate("splitbill_detail") },
                onBack = { navController.popBackStack() }
            )
        }
        composable("splitbill_detail") { entry ->
            val owner = remember(entry) { navController.getBackStackEntry("splitbill_graph") }
            val draft: SplitBillDraft = viewModel(owner)
            draft.Detail(
                profileName = userName(),
                splitBillViewModel = splitBillViewModel,
                dompetKuViewModel = dompetKuViewModel,
                onOpenPaymentStatus = { navController.navigate("splitbill_payment_status") },
                onBack = { navController.popBackStack() },
                onOverview = { navController.popBackStack("splitbill", false) }
            )
        }
        composable("splitbill_payment_status") { entry ->
            val owner = remember(entry) { navController.getBackStackEntry("splitbill_graph") }
            val draft: SplitBillDraft = viewModel(owner)
            draft.PaymentStatus(
                splitBillViewModel = splitBillViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

private fun NavGraphBuilder.reminderDestinations(
    navController: NavHostController,
    reminderViewModel: ReminderViewModel,
    open: (String) -> Unit
) {
    composable("reminder") {
        ReminderListScreen(onAddClick = { open("reminder_add") },
            onItemClick = { id -> open("reminder_detail/${Uri.encode(id)}") },
            onBackClick = { open("home") }, viewModel = reminderViewModel)
    }
    composable("reminder_detail/{id}") { entry ->
        ReminderDetailScreen(reminderId = entry.arguments?.getString("id").orEmpty(),
            onBack = { navController.popBackStack() },
            onEdit = { id -> open("reminder_edit/${Uri.encode(id)}") },
            onDeleted = { navController.popBackStack() }, viewModel = reminderViewModel)
    }
    listOf("reminder_add", "reminder_edit/{id}").forEach { form ->
        composable(form) { entry ->
            ReminderFormScreen(reminderId = entry.arguments?.getString("id"),
                onBack = { navController.popBackStack() }, onSaved = { navController.popBackStack() },
                viewModel = reminderViewModel)
        }
    }
}
