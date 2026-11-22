package com.example.kostliv.navigation

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.kostliv.feature.auth.ForgotPasswordScreen
import com.example.kostliv.feature.auth.LoginCard
import com.example.kostliv.feature.auth.RegisterCard
import com.example.kostliv.feature.auth.RegisterSentScreen
import com.example.kostliv.feature.auth.ResetPasswordScreen
import com.example.kostliv.feature.auth.ResetSentScreen
import com.example.kostliv.feature.auth.SplashScreen
import com.example.kostliv.feature.auth.WelcomeCard
import com.example.kostliv.feature.auth.viewmodel.AuthViewModel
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
import com.example.kostliv.feature.reminder.ReminderNavGraph
import com.example.kostliv.feature.reminder.ReminderViewModel
import com.example.kostliv.feature.splitbill.SplitBillNavHost
import com.example.kostliv.feature.splitbill.viewmodel.SplitBillViewModel
import com.example.kostliv.feature.todo.TodoScheduleScreen
import com.example.kostliv.feature.todo.model.ScheduleItem
import com.example.kostliv.feature.todo.model.TodoItem
import com.example.kostliv.ui.screens.SupabaseConnectionTestScreen
import io.github.jan.supabase.auth.handleDeeplinks
import java.util.Calendar

object AppNavRoutes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val RESET_SENT = "reset_sent"
    const val RESET_PASSWORD = "reset_password"
    const val REGISTER_SENT = "register_sent"
    const val SUPABASE_TEST = "supabase_test"

    const val HOME = "home"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"

    const val JOURNAL = "journal"
    const val JOURNAL_FORM = "journal_form"
    const val JOURNAL_DETAIL = "journal_detail/{journalId}"
    const val JOURNAL_EDIT = "journal_edit/{journalId}"

    fun journalDetail(id: String) = "journal_detail/$id"
    fun journalEdit(id: String) = "journal_edit/$id"

    const val HABIT = "habit"
    const val SPLITBILL = "splitbill"
    const val TODO = "todo"
    const val REMINDER = "reminder"
    const val DOMPETKU = "dompetku"
}

@Composable
fun AppNavigation(
    intent: Intent? = null
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppNavRoutes.SPLASH

    var resetEmail by remember { mutableStateOf("") }
    var registerEmail by remember { mutableStateOf("") }

    // DATA TODO DAN SCHEDULE
    var todoItems by remember {
        mutableStateOf(
            listOf(
                TodoItem(id = "todo-1", title = "Mengerjakan tugas Android", time = "09.00", category = "Kuliah"),
                TodoItem(id = "todo-2", title = "Membaca materi UI/UX", time = "13.00", category = "Belajar"),
                TodoItem(id = "todo-3", title = "Membeli kebutuhan kos", time = "17.00", category = "Pribadi")
            )
        )
    }
    var scheduleItems by remember { mutableStateOf<List<ScheduleItem>>(emptyList()) }

    // DATA PROFIL
    var profileName by remember { mutableStateOf("Elfrida Gyon Widad") }
    var profileEmail by remember { mutableStateOf("elfrida@email.com") }
    var profilePhone by remember { mutableStateOf("08xxxxxxxxxx") }
    var profileImageUri by remember { mutableStateOf<Uri?>(null) }

    // DATA SPLIT BILL & REMINDER
    var isSplitBillSubScreen by remember { mutableStateOf(false) }
    var scanReceiptRequest by remember { mutableIntStateOf(0) }
    var addReminderRequest by remember { mutableIntStateOf(0) }

    // VIEWMODELS
    val authViewModel: AuthViewModel = viewModel()
    val habitViewModel: HabitViewModel = viewModel()
    val dompetKuViewModel: DompetKuViewModel = viewModel()
    val splitBillViewModel: SplitBillViewModel = viewModel()
    val journalViewModel: JournalViewModel = viewModel()
    val reminderViewModel: ReminderViewModel = viewModel()

    val authUiState by authViewModel.uiState.collectAsState()
    val dompetKuUiState by dompetKuViewModel.uiState.collectAsState()
    val journalUiState by journalViewModel.uiState.collectAsState()
    val habitUiState by habitViewModel.uiState.collectAsState()

    // HANDLE DEEP LINK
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
                                navController.navigate(AppNavRoutes.RESET_PASSWORD) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onError = {
                            if (isRecovery) {
                                navController.navigate(AppNavRoutes.RESET_PASSWORD) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                } catch (_: Exception) {}

                if (isRecovery) {
                    navController.navigate(AppNavRoutes.RESET_PASSWORD) {
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    // NAVIGASI SETELAH LOGOUT BERHASIL
    LaunchedEffect(authUiState.logoutCompleted) {
        if (authUiState.logoutCompleted) {
            splitBillViewModel.clearBills()
            dompetKuViewModel.clearData()
            journalViewModel.clearData()
            authViewModel.consumeLogoutCompleted()

            navController.navigate(AppNavRoutes.WELCOME) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    // PENANGANAN ERROR AUTH
    LaunchedEffect(authUiState.errorMessage) {
        val error = authUiState.errorMessage
        if (!error.isNullOrBlank()) {
            android.widget.Toast.makeText(
                navController.context,
                error,
                android.widget.Toast.LENGTH_LONG
            ).show()
            authViewModel.clearMessage()
        }
    }

    // NAVIGASI SETELAH LOGIN BERHASIL
    LaunchedEffect(authUiState.isLoggedIn) {
        if (authUiState.isLoggedIn) {
            profileEmail = authUiState.userEmail
            profileName = authUiState.userName
            splitBillViewModel.fetchSplitBills()
            dompetKuViewModel.fetchDompetKuData()

            navController.navigate(AppNavRoutes.HOME) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    // NAVIGASI SETELAH REGISTER BERHASIL
    LaunchedEffect(authUiState.registrationCompleted) {
        if (authUiState.registrationCompleted) {
            registerEmail = authUiState.userEmail
            profileName = authUiState.userName
            profileEmail = authUiState.userEmail

            navController.navigate(AppNavRoutes.REGISTER_SENT) {
                launchSingleTop = true
            }
            authViewModel.consumeRegistrationCompleted()
        }
    }

    // NAVIGASI SETELAH EMAIL RESET TERKIRIM
    LaunchedEffect(authUiState.resetEmailSent) {
        if (authUiState.resetEmailSent) {
            resetEmail = authUiState.userEmail
            navController.navigate(AppNavRoutes.RESET_SENT) {
                launchSingleTop = true
            }
            authViewModel.consumeResetEmailSent()
        }
    }

    LaunchedEffect(authUiState.passwordResetCompleted) {
        if (authUiState.passwordResetCompleted) {
            navController.navigate(AppNavRoutes.LOGIN) {
                popUpTo(AppNavRoutes.LOGIN) { inclusive = true }
            }
            authViewModel.consumePasswordResetCompleted()
        }
    }

    // JOURNAL UI EVENTS
    LaunchedEffect(Unit) {
        journalViewModel.uiEvent.collect { event ->
            when (event) {
                is JournalUiEvent.SaveSuccess,
                is JournalUiEvent.UpdateSuccess,
                is JournalUiEvent.DeleteSuccess -> {
                    navController.popBackStack(AppNavRoutes.JOURNAL, inclusive = false)
                }
            }
        }
    }

    // PERHITUNGAN UANG HARIAN
    val calendar = Calendar.getInstance()
    val selectedCalendar = Calendar.getInstance().apply {
        set(Calendar.YEAR, dompetKuUiState.selectedYear)
        set(Calendar.MONTH, dompetKuUiState.selectedMonth - 1)
    }
    val isCurrentMonth = calendar.get(Calendar.MONTH) == dompetKuUiState.selectedMonth - 1 &&
            calendar.get(Calendar.YEAR) == dompetKuUiState.selectedYear
    val daysInMonth = selectedCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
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

    // KONDISI TAB & BOTTOM BAR
    val currentTab = when {
        currentRoute.startsWith("todo") -> "activity"
        currentRoute.startsWith("dompetku") -> "finance"
        currentRoute.startsWith("profile") -> "profile"
        else -> "home"
    }

    val isAuthRoute = currentRoute in listOf(
        AppNavRoutes.SPLASH,
        AppNavRoutes.WELCOME,
        AppNavRoutes.LOGIN,
        AppNavRoutes.REGISTER,
        AppNavRoutes.FORGOT_PASSWORD,
        AppNavRoutes.RESET_SENT,
        AppNavRoutes.RESET_PASSWORD,
        AppNavRoutes.REGISTER_SENT,
        AppNavRoutes.SUPABASE_TEST
    )

    val isDompetKuSubScreen = currentRoute.startsWith(AppNavRoutes.DOMPETKU) && !dompetKuUiState.isRootDashboard
    val isJournalSubScreen = currentRoute in listOf(AppNavRoutes.JOURNAL_FORM, AppNavRoutes.JOURNAL_DETAIL, AppNavRoutes.JOURNAL_EDIT)
    val showBottomBar = !isAuthRoute && !isDompetKuSubScreen && !isSplitBillSubScreen && !isJournalSubScreen

    val centerAction = when (currentRoute) {
        AppNavRoutes.SPLITBILL -> BottomAction(icon = Icons.Outlined.DocumentScanner, label = "Scan")
        AppNavRoutes.JOURNAL -> BottomAction(icon = Icons.Outlined.Add, label = "Tulis")
        AppNavRoutes.REMINDER -> BottomAction(icon = Icons.Outlined.Add, label = "Tambah Pengingat")
        else -> BottomAction(icon = Icons.Outlined.Add, label = "Tambah")
    }

    // BACK HANDLER
    BackHandler(enabled = currentRoute in listOf(AppNavRoutes.LOGIN, AppNavRoutes.REGISTER, AppNavRoutes.FORGOT_PASSWORD, AppNavRoutes.RESET_SENT, AppNavRoutes.RESET_PASSWORD, AppNavRoutes.REGISTER_SENT)) {
        when (currentRoute) {
            AppNavRoutes.LOGIN, AppNavRoutes.REGISTER -> navController.navigate(AppNavRoutes.WELCOME) {
                popUpTo(AppNavRoutes.WELCOME) { inclusive = true }
            }
            else -> navController.navigate(AppNavRoutes.LOGIN) {
                popUpTo(AppNavRoutes.LOGIN) { inclusive = true }
            }
        }
        authViewModel.clearMessage()
    }

    BackHandler(enabled = !isAuthRoute && currentRoute != AppNavRoutes.HOME) {
        navController.popBackStack()
    }

    Scaffold(
        containerColor = Color(0xFFFFF7F5),
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                DynamicBottomBar(
                    currentTab = currentTab,
                    centerAction = centerAction,
                    onTabSelected = { tab ->
                        val targetRoute = when (tab) {
                            "home" -> AppNavRoutes.HOME
                            "activity" -> AppNavRoutes.TODO
                            "finance" -> AppNavRoutes.DOMPETKU
                            "profile" -> AppNavRoutes.PROFILE
                            else -> AppNavRoutes.HOME
                        }
                        navController.navigate(targetRoute) {
                            popUpTo(AppNavRoutes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onCenterAction = {
                        when (currentRoute) {
                            AppNavRoutes.HABIT -> habitViewModel.openAddForm()
                            AppNavRoutes.HOME, AppNavRoutes.DOMPETKU -> {
                                dompetKuViewModel.openAddExpenseForm()
                                navController.navigate(AppNavRoutes.DOMPETKU) {
                                    launchSingleTop = true
                                }
                            }
                            AppNavRoutes.REMINDER -> addReminderRequest++
                            AppNavRoutes.SPLITBILL -> scanReceiptRequest++
                            AppNavRoutes.JOURNAL -> navController.navigate(AppNavRoutes.JOURNAL_FORM)
                            AppNavRoutes.TODO -> navController.navigate(AppNavRoutes.TODO)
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
            NavHost(
                navController = navController,
                startDestination = AppNavRoutes.SPLASH,
                enterTransition = { fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 8 } },
                exitTransition = { fadeOut(tween(250)) + slideOutVertically(tween(250)) { -it / 8 } },
                popEnterTransition = { fadeIn(tween(400)) + slideInVertically(tween(400)) { -it / 8 } },
                popExitTransition = { fadeOut(tween(250)) + slideOutVertically(tween(250)) { it / 8 } }
            ) {
                composable(AppNavRoutes.SPLASH) {
                    SplashScreen(
                        onContinue = {
                            navController.navigate(AppNavRoutes.WELCOME) {
                                popUpTo(AppNavRoutes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }
                composable(AppNavRoutes.WELCOME) {
                    AuthBackgroundLayout {
                        WelcomeCard(
                            onLoginClick = {
                                authViewModel.clearMessage()
                                navController.navigate(AppNavRoutes.LOGIN)
                            },
                            onRegisterClick = {
                                authViewModel.clearMessage()
                                navController.navigate(AppNavRoutes.REGISTER)
                            }
                        )
                    }
                }
                composable(AppNavRoutes.LOGIN) {
                    AuthBackgroundLayout {
                        LoginCard(
                            errorMessage = authUiState.errorMessage,
                            onLoginClick = { email, password ->
                                authViewModel.login(email, password)
                            },
                            onRegisterClick = {
                                authViewModel.clearMessage()
                                navController.navigate(AppNavRoutes.REGISTER)
                            },
                            onForgotPasswordClick = {
                                authViewModel.clearMessage()
                                navController.navigate(AppNavRoutes.FORGOT_PASSWORD)
                            }
                        )
                    }
                }
                composable(AppNavRoutes.REGISTER) {
                    AuthBackgroundLayout {
                        RegisterCard(
                            errorMessage = authUiState.errorMessage,
                            onRegisterClick = { name, email, password ->
                                authViewModel.register(name, email, password)
                            },
                            onLoginClick = {
                                authViewModel.clearMessage()
                                navController.navigate(AppNavRoutes.LOGIN)
                            }
                        )
                    }
                }
                composable(AppNavRoutes.SUPABASE_TEST) {
                    SupabaseConnectionTestScreen()
                }
                composable(AppNavRoutes.FORGOT_PASSWORD) {
                    ForgotPasswordScreen(
                        errorMessage = authUiState.errorMessage,
                        onBackClick = {
                            authViewModel.clearMessage()
                            navController.popBackStack()
                        },
                        onSendClick = { email ->
                            authViewModel.sendResetEmail(email)
                        }
                    )
                }
                composable(AppNavRoutes.RESET_SENT) {
                    ResetSentScreen(
                        email = resetEmail,
                        onBackToLogin = {
                            authViewModel.clearMessage()
                            navController.navigate(AppNavRoutes.LOGIN) {
                                popUpTo(AppNavRoutes.LOGIN) { inclusive = true }
                            }
                        }
                    )
                }
                composable(AppNavRoutes.RESET_PASSWORD) {
                    ResetPasswordScreen(
                        errorMessage = authUiState.errorMessage,
                        isLoading = authUiState.isLoading,
                        onBackClick = {
                            authViewModel.clearMessage()
                            navController.navigate(AppNavRoutes.LOGIN) {
                                popUpTo(AppNavRoutes.LOGIN) { inclusive = true }
                            }
                        },
                        onSubmitClick = { newPassword, _ ->
                            authViewModel.updatePassword(newPassword)
                        }
                    )
                }
                composable(AppNavRoutes.REGISTER_SENT) {
                    RegisterSentScreen(
                        email = registerEmail,
                        onBackToLogin = {
                            authViewModel.clearMessage()
                            navController.navigate(AppNavRoutes.LOGIN) {
                                popUpTo(AppNavRoutes.LOGIN) { inclusive = true }
                            }
                        }
                    )
                }
                composable(AppNavRoutes.HOME) {
                    HomeScreen(
                        profileName = profileName,
                        remainingMoney = remainingMoney,
                        dailyAllowance = dailyAllowance,
                        hasBudget = dompetKuUiState.totalBudgetLimit > 0L,
                        todoItems = todoItems,
                        scheduleItems = scheduleItems,
                        onFeatureClick = { destination ->
                            navController.navigate(destination) {
                                launchSingleTop = true
                            }
                        }
                    )
                }
                composable(AppNavRoutes.DOMPETKU) {
                    DompetKuNavigation(viewModel = dompetKuViewModel)
                }
                composable(AppNavRoutes.HABIT) {
                    HabitOverviewScreen(viewModel = habitViewModel)
                }
                composable(AppNavRoutes.SPLITBILL) {
                    SplitBillNavHost(
                        onExit = {
                            navController.popBackStack(AppNavRoutes.HOME, inclusive = false)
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
                composable(AppNavRoutes.TODO) {
                    TodoScheduleScreen(
                        todoItems = todoItems,
                        scheduleItems = scheduleItems,
                        onTodoCheckedChange = { todoId, isChecked ->
                            todoItems = todoItems.map { todo ->
                                if (todo.id == todoId) todo.copy(isCompleted = isChecked) else todo
                            }
                        }
                    )
                }
                composable(AppNavRoutes.REMINDER) {
                    ReminderNavGraph(
                        onExit = {
                            navController.popBackStack(AppNavRoutes.HOME, inclusive = false)
                        },
                        showAddButton = false,
                        addReminderRequest = addReminderRequest,
                        viewModel = reminderViewModel
                    )
                }
                composable(AppNavRoutes.PROFILE) {
                    ProfileScreen(
                        profileName = profileName,
                        profileEmail = profileEmail,
                        profileImageUri = profileImageUri,
                        completedTaskCount = todoItems.count { it.isCompleted },
                        completedHabitCount = habitUiState.completedCount,
                        totalHabitCount = habitUiState.totalCount,
                        onEditProfile = {
                            navController.navigate(AppNavRoutes.EDIT_PROFILE)
                        },
                        onLogout = {
                            authViewModel.logout()
                        }
                    )
                }
                composable(AppNavRoutes.EDIT_PROFILE) {
                    EditProfileScreen(
                        initialName = profileName,
                        initialEmail = profileEmail,
                        initialPhone = profilePhone,
                        onBack = {
                            navController.popBackStack()
                        },
                        onSave = { name, email, phone ->
                            authViewModel.updateProfile(name) { success, _ ->
                                if (success) {
                                    profileName = name
                                }
                            }
                            profileEmail = email
                            profilePhone = phone
                            navController.popBackStack()
                        },
                        profileImageUri = profileImageUri,
                        onPhotoSelected = { uri ->
                            profileImageUri = uri
                        }
                    )
                }
                composable(AppNavRoutes.JOURNAL) {
                    JournalScreen(
                        uiState = journalUiState,
                        onCardClick = { journalId ->
                            navController.navigate(AppNavRoutes.journalDetail(journalId))
                        },
                        onMoodFilterSelected = { mood ->
                            journalViewModel.selectMoodFilter(mood)
                        },
                        onDayChartClick = { daySummary ->
                            journalViewModel.selectGraphDay(daySummary)
                        },
                        onAddNewJournal = {
                            navController.navigate(AppNavRoutes.JOURNAL_FORM)
                        }
                    )
                }
                composable(AppNavRoutes.JOURNAL_FORM) {
                    AddJournalScreen(
                        onBack = {
                            navController.popBackStack()
                        },
                        onSave = { newEntry ->
                            journalViewModel.addJournal(newEntry)
                        }
                    )
                }
                composable(
                    route = AppNavRoutes.JOURNAL_DETAIL,
                    arguments = listOf(navArgument("journalId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val journalId = backStackEntry.arguments?.getString("journalId")
                    val currentEntry = journalUiState.entries.find { it.id == journalId }
                    JournalDetailScreen(
                        entry = currentEntry,
                        onBack = {
                            navController.popBackStack()
                        },
                        onEdit = { id ->
                            navController.navigate(AppNavRoutes.journalEdit(id))
                        },
                        onDelete = { id ->
                            journalViewModel.deleteJournal(id)
                        }
                    )
                }
                composable(
                    route = AppNavRoutes.JOURNAL_EDIT,
                    arguments = listOf(navArgument("journalId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val journalId = backStackEntry.arguments?.getString("journalId")
                    val currentEntry = journalUiState.entries.find { it.id == journalId }
                    EditJournalScreen(
                        entry = currentEntry,
                        onBack = {
                            navController.popBackStack()
                        },
                        onSave = { updatedEntry ->
                            journalViewModel.updateJournal(updatedEntry)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthBackgroundLayout(
    content: @Composable () -> Unit
) {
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
            com.example.kostliv.feature.auth.AuthBrandHeader()
        }
        content()
    }
}
