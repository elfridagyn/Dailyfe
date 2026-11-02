package com.example.kostliv.navigation

import android.net.Uri
import androidx.compose.foundation.background
import com.example.kostliv.feature.todo.TodoScheduleScreen
import java.util.Calendar
import androidx.activity.compose.BackHandler
import com.example.kostliv.feature.splitbill.CalculateManualScreen
import com.example.kostliv.feature.splitbill.ManualSplitResult
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.kostliv.feature.auth.LoginScreen
import com.example.kostliv.feature.auth.RegisterScreen
import com.example.kostliv.feature.auth.viewmodel.AuthViewModel
import com.example.kostliv.feature.dompetku.navigation.DompetKuNavigation
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuViewModel
import com.example.kostliv.feature.habit.HabitOverviewScreen
import com.example.kostliv.feature.habit.HabitViewModel
import com.example.kostliv.feature.home.HomeScreen
import com.example.kostliv.feature.profile.EditProfileScreen
import com.example.kostliv.feature.profile.ProfileScreen
import com.example.kostliv.feature.splitbill.ScanReceiptScreen
import com.example.kostliv.feature.splitbill.SplitBillOverviewScreen
import com.example.kostliv.feature.splitbill.ReceiptReviewScreen
import com.example.kostliv.feature.splitbill.ReceiptReviewData
import com.example.kostliv.feature.splitbill.ReceiptReviewItem
import com.example.kostliv.feature.splitbill.EditReceiptScreen
import com.example.kostliv.feature.splitbill.ParticipantsScreen
import com.example.kostliv.feature.splitbill.ItemAllocationScreen
import com.example.kostliv.feature.splitbill.SplitBillDetailScreen
import com.example.kostliv.feature.splitbill.PaymentStatusScreen
import com.example.kostliv.feature.splitbill.model.SplitBillParticipant
import com.example.kostliv.feature.splitbill.viewmodel.SplitBillViewModel

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

    // DATA SPLIT BILL
    var selectedParticipants by remember {
        mutableStateOf(listOf<String>())
    }

    var selectedPayer by remember {
        mutableStateOf("")
    }

    var splitBillResults by remember {
        mutableStateOf<Map<String, Long>>(emptyMap())
    }

    var paidMembers by remember {
        mutableStateOf(setOf<String>())
    }

    var isOpeningExistingBill by remember {
        mutableStateOf(false)
    }

    // DATA HITUNG MANUAL
    var manualSplitResult by remember {
        mutableStateOf<ManualSplitResult?>(null)
    }

    // URI FOTO STRUK
    var selectedReceiptUri by remember {
        mutableStateOf<Uri?>(null)
    }

    // VIEWMODEL
    val authViewModel: AuthViewModel = viewModel()
    val habitViewModel: HabitViewModel = viewModel()
    val dompetKuViewModel: DompetKuViewModel = viewModel()
    val splitBillViewModel: SplitBillViewModel = viewModel()

    val dompetKuUiState by dompetKuViewModel.uiState.collectAsState()
    // Menghitung jumlah hari tersisa pada bulan yang dipilih
    val calendar = Calendar.getInstance()

    val selectedCalendar = Calendar.getInstance().apply {
        set(
            Calendar.YEAR,
            dompetKuUiState.selectedYear
        )
        set(
            Calendar.MONTH,
            dompetKuUiState.selectedMonth - 1
        )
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
    val authUiState by authViewModel.uiState.collectAsState()
    val splitBillUiState by splitBillViewModel.uiState.collectAsState()

    // DATA ITEM STRUK (DUMMY UNTUK PROGRESS 1)
    var receiptData by remember {
        mutableStateOf(
            ReceiptReviewData(
                title = "Split Bill",
                date = "03 November 2026",
                items = listOf(
                    ReceiptReviewItem(1, "Nasi Goreng", 1, 25000),
                    ReceiptReviewItem(2, "Mie Ayam", 1, 18000),
                    ReceiptReviewItem(3, "Es Teh", 2, 10000),
                    ReceiptReviewItem(4, "Air Mineral", 1, 5000)
                ),
                taxPercent = 10,
                service = 0L,
                discount = 0L,
                other = 0L
            )
        )
    }

    // KONDISI HALAMAN
    val isAuthScreen =
        currentScreen == "login" || currentScreen == "register"

    val isDompetKuSubScreen =
        (currentScreen == "dompetku" ||
                currentScreen == "dompetku_form") &&
                !dompetKuUiState.isRootDashboard

    val isSplitBillSubScreen =
        currentScreen.startsWith("splitbill_")
    // Mengatur tombol Back bawaan Android
    BackHandler(
        enabled = currentScreen != "login"
    ) {
        currentScreen = when (currentScreen) {
            "register" -> "login"

            "splitbill_manual" -> "splitbill"
            "splitbill_scan" -> "splitbill"
            "splitbill_review" -> "splitbill_scan"
            "splitbill_edit_receipt" -> "splitbill_review"
            "splitbill_participants" -> "splitbill_review"
            "splitbill_allocation" -> "splitbill_participants"

            "splitbill_payment" -> "splitbill_detail"

            "splitbill_detail" -> {
                when {
                    isOpeningExistingBill -> "splitbill"
                    manualSplitResult != null -> "splitbill_manual"
                    else -> "splitbill_allocation"
                }
            }

            "edit_profile" -> "profile"

            "profile", "habit", "dompetku", "todo" -> "home"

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

        else -> BottomAction(
            icon = Icons.Outlined.Add,
            label = "Tambah"
        )
    }

    Scaffold(
        containerColor = Color(0xFFFFF7F5),
        contentWindowInsets = WindowInsets(0),

        bottomBar = {
            if (
                !isAuthScreen &&
                !isDompetKuSubScreen &&
                !isSplitBillSubScreen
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
                .background(Color(0xFFFFF7F5))
                .padding(innerPadding)
        ) {

            when (currentScreen) {

                // LOGIN
                "login" -> {
                    LoginScreen(
                        errorMessage = authUiState.errorMessage,

                        onLoginClick = { email, password ->
                            val isSuccess =
                                authViewModel.login(email, password)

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

                // REGISTER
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
                        remainingMoney = dompetKuUiState.balance,
                        dailyAllowance = dailyAllowance,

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

                // FORM TAMBAH DOMPETKU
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

                // SPLIT BILL OVERVIEW
                "splitbill" -> {
                    SplitBillOverviewScreen(
                        viewModel = splitBillViewModel,

                        onBackClick = {
                            currentScreen = "home"
                            currentTab = "home"
                        },

                        onScanReceiptClick = {
                            isOpeningExistingBill = false
                            splitBillViewModel.clearCurrentBill()
                            currentScreen = "splitbill_scan"
                        },

                        onManualClick = {
                            isOpeningExistingBill = false
                            splitBillViewModel.clearCurrentBill()
                            currentScreen = "splitbill_manual"
                        },

                        onSeeAllClick = {
                            // Halaman riwayat lengkap dibuat nanti.
                        },

                        onBillClick = { bill ->
                            isOpeningExistingBill = true
                            splitBillViewModel.openBill(bill)
                            currentScreen = "splitbill_detail"
                        }
                    )
                }

                // SCAN STRUK
                "splitbill_scan" -> {
                    ScanReceiptScreen(
                        onBackClick = {
                            currentScreen = "splitbill"
                        },

                        onImageSelected = { uri ->
                            selectedReceiptUri = uri
                            currentScreen = "splitbill_review"
                        }
                    )
                }

                // REVIEW STRUK
                "splitbill_review" -> {
                    val receiptUri = selectedReceiptUri

                    if (receiptUri != null) {
                        ReceiptReviewScreen(
                            receiptUri = receiptUri,
                            data = receiptData,

                            onBackClick = {
                                currentScreen = "splitbill_scan"
                            },

                            onRescanClick = {
                                currentScreen = "splitbill_scan"
                            },

                            onEditDetailsClick = {
                                currentScreen = "splitbill_edit_receipt"
                            },

                            onConfirmClick = {
                                currentScreen = "splitbill_participants"
                            }
                        )
                    } else {
                        LaunchedEffect(Unit) {
                            currentScreen = "splitbill_scan"
                        }
                    }
                }

                // PILIH ANGGOTA
                "splitbill_participants" -> {
                    ParticipantsScreen(
                        currentUserName = profileName,

                        onBackClick = {
                            currentScreen = "splitbill_review"
                        },

                        onConfirmClick = { participants, payer ->
                            selectedParticipants = participants
                            selectedPayer = payer
                            paidMembers = setOf(payer)
                            currentScreen = "splitbill_allocation"
                        }
                    )
                }

                // ALOKASI ITEM
                "splitbill_allocation" -> {
                    ItemAllocationScreen(
                        items = receiptData.items,
                        participants = selectedParticipants,
                        taxPercent = receiptData.taxPercent,
                        service = receiptData.service,
                        discount = receiptData.discount,
                        other = receiptData.other,
                        currentUser = profileName,

                        onBackClick = {
                            currentScreen = "splitbill_participants"
                        },

                        onConfirmClick = { results ->
                            splitBillResults = results
                            currentScreen = "splitbill_detail"
                        }
                    )
                }

                // DETAIL SPLIT BILL
                "splitbill_detail" -> {

                    val existingBill = if (isOpeningExistingBill) {
                        splitBillUiState.currentBill
                    } else {
                        null
                    }

                    val detailParticipants =
                        existingBill?.participants?.map { it.name }
                            ?: selectedParticipants

                    // Model SplitBill saat ini belum menyimpan
                    // informasi khusus tentang penerima pembayaran.
                    val detailPayer = if (existingBill != null) {
                        existingBill.participants
                            .firstOrNull { it.name == profileName }
                            ?.name ?: existingBill.participants.firstOrNull()?.name.orEmpty()
                    } else {
                        selectedPayer
                    }

                    val detailTotals =
                        existingBill?.participants?.associate {
                            it.name to it.amount.toLong()
                        } ?: splitBillResults

                    val detailPaidMembers =
                        existingBill?.participants
                            ?.filter { it.isPaid }
                            ?.map { it.name }
                            ?.toSet() ?: paidMembers

                    SplitBillDetailScreen(
                        participants = detailParticipants,
                        payer = detailPayer,
                        memberTotals = detailTotals,
                        paidMembers = detailPaidMembers,

                        title = existingBill?.title
                            ?: manualSplitResult?.title
                            ?: "Makan Bersama",

                        date = existingBill?.date
                            ?: manualSplitResult?.date
                            ?: "2 November 2026",

                        onBackClick = {
                            currentScreen = when {
                                isOpeningExistingBill -> "splitbill"
                                manualSplitResult != null -> "splitbill_manual"
                                else -> "splitbill_allocation"
                            }
                        },

                        onDeleteClick = {
                            val billId = splitBillUiState.currentBill?.id

                            if (billId != null) {
                                splitBillViewModel.deleteBill(billId)
                            }

                            splitBillViewModel.clearCurrentBill()
                            isOpeningExistingBill = false
                            currentScreen = "splitbill"
                        },

                        onSettlementClick = {
                            currentScreen = "splitbill_payment"
                        },

                        onFinishClick = {
                            val billId: String
                            val billTitle: String
                            val billDate: String
                            val personalAmount: Long

                            if (isOpeningExistingBill) {
                                val bill = splitBillUiState.currentBill

                                if (bill != null) {
                                    splitBillViewModel.saveSettlement()

                                    billId = bill.id
                                    billTitle = bill.title
                                    billDate = bill.date
                                    personalAmount = bill.participants
                                        .firstOrNull { it.name.equals(profileName, ignoreCase = true) }
                                        ?.amount
                                        ?.toLong() ?: 0L

                                    dompetKuViewModel.addSplitBillExpense(
                                        splitBillId = billId,
                                        title = billTitle,
                                        amount = personalAmount,
                                        date = billDate
                                    )
                                }
                            } else {
                                val participants = selectedParticipants.map { name ->
                                    SplitBillParticipant(
                                        id = name,
                                        name = name,
                                        amount = (splitBillResults[name] ?: 0L).toDouble(),
                                        isPaid = name in paidMembers || name == selectedPayer
                                    )
                                }

                                val title = manualSplitResult?.title ?: "Makan Bersama"
                                val date = manualSplitResult?.date
                                    ?: SimpleDateFormat(
                                        "dd MMMM yyyy",
                                        Locale("id", "ID")
                                    ).format(Date())

                                splitBillViewModel.saveNewSplitBill(
                                    title = title,
                                    date = date,
                                    participants = participants
                                )

                                val savedBill = splitBillViewModel.uiState.value.currentBill

                                if (savedBill != null) {
                                    val personalAmount = savedBill.participants
                                        .firstOrNull { it.name.equals(profileName, ignoreCase = true) }
                                        ?.amount
                                        ?.toLong() ?: 0L

                                    dompetKuViewModel.addSplitBillExpense(
                                        splitBillId = savedBill.id,
                                        title = savedBill.title,
                                        amount = personalAmount,
                                        date = savedBill.date
                                    )
                                }
                            }

                            // Bersihkan data sementara setelah penyimpanan
                            isOpeningExistingBill = false
                            manualSplitResult = null
                            selectedParticipants = emptyList()
                            selectedPayer = ""
                            splitBillResults = emptyMap()
                            paidMembers = emptySet()

                            currentScreen = "splitbill"
                        }
                    )
                }

                // STATUS PEMBAYARAN
                "splitbill_payment" -> {

                    val existingBill = if (isOpeningExistingBill) {
                        splitBillUiState.currentBill
                    } else {
                        null
                    }

                    val paymentParticipants =
                        existingBill?.participants?.map { it.name }
                            ?: selectedParticipants

                    val paymentTotals =
                        existingBill?.participants?.associate {
                            it.name to it.amount.toLong()
                        } ?: splitBillResults

                    val paymentPaidMembers =
                        existingBill?.participants
                            ?.filter { it.isPaid }
                            ?.map { it.name }
                            ?.toSet() ?: paidMembers

                    val paymentPayer = if (existingBill != null) {
                        existingBill.participants
                            .firstOrNull { it.name == profileName }
                            ?.name ?: existingBill.participants.firstOrNull()?.name
                    } else {
                        selectedPayer
                    }

                    PaymentStatusScreen(
                        participants = paymentParticipants,
                        memberTotals = paymentTotals,
                        initialPaidMembers = paymentPaidMembers,
                        payer = paymentPayer,

                        onBackClick = {
                            currentScreen = "splitbill_detail"
                        },

                        onDoneClick = { updatedPaidMembers ->
                            paidMembers = updatedPaidMembers +
                                    listOfNotNull(paymentPayer)

                            if (isOpeningExistingBill) {
                                val bill = splitBillUiState.currentBill

                                bill?.let {
                                    val updatedParticipants =
                                        it.participants.map { participant ->
                                            participant.copy(
                                                isPaid = participant.name in paidMembers
                                            )
                                        }

                                    splitBillViewModel.updateCurrentBill(
                                        it.copy(
                                            participants = updatedParticipants,
                                            isSettled =
                                                updatedParticipants.isNotEmpty() &&
                                                        updatedParticipants.all { participant ->
                                                            participant.isPaid
                                                        }
                                        )
                                    )
                                }
                            }

                            currentScreen = "splitbill_detail"
                        }
                    )
                }

                // EDIT STRUK
                "splitbill_edit_receipt" -> {
                    EditReceiptScreen(
                        data = receiptData,
                        onDataChange = { updatedData ->
                            receiptData = updatedData
                        },
                        onBackClick = {
                            currentScreen = "splitbill_review"
                        },
                        onSaveClick = {
                            currentScreen = "splitbill_review"
                        }
                    )
                }


                "splitbill_manual" -> {
                    CalculateManualScreen(
                        onBackClick = {
                            currentScreen = "splitbill"
                        },
                        initialMembers = listOf(profileName),
                        initialResult = manualSplitResult,
                        onConfirm = { result ->
                            manualSplitResult = result

                            selectedParticipants = result.shares.map { it.name }

                            splitBillResults = result.shares.associate {
                                it.name to it.amount
                            }

                            selectedPayer = result.shares.firstOrNull()?.name ?: profileName
                            paidMembers = setOf(selectedPayer)

                            isOpeningExistingBill = false
                            currentScreen = "splitbill_detail"
                        }
                    )
                }

                // TODO SCHEDULE
                "todo" -> {
                    TodoScheduleScreen()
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