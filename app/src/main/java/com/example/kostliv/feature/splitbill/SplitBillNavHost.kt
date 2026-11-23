package com.example.kostliv.feature.splitbill

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuViewModel
import com.example.kostliv.feature.splitbill.model.SplitBillItem
import com.example.kostliv.feature.splitbill.model.SplitBillParticipant
import com.example.kostliv.feature.splitbill.viewmodel.SplitBillViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface SplitBillRoute {
    object Overview : SplitBillRoute
    object Scan : SplitBillRoute
    object Review : SplitBillRoute
    object EditReceipt : SplitBillRoute
    object Participants : SplitBillRoute
    object Allocation : SplitBillRoute
    object CalculateManual : SplitBillRoute
    object Detail : SplitBillRoute
    object PaymentStatus : SplitBillRoute
    object History : SplitBillRoute
}

@Composable
fun SplitBillNavHost(
    onExit: () -> Unit = {},
    profileName: String = "Elfrida Gyon Widad",
    scanRequest: Int = 0,
    onSubScreenChange: (Boolean) -> Unit = {},
    splitBillViewModel: SplitBillViewModel = viewModel(),
    dompetKuViewModel: DompetKuViewModel = viewModel()
) {
    val backStack = remember {
        mutableStateListOf<SplitBillRoute>(SplitBillRoute.Overview)
    }

    var lastHandledScanRequest by remember {
        mutableIntStateOf(0)
    }

    // Split bill internal states
    var selectedParticipants by remember { mutableStateOf(listOf<String>()) }
    var selectedPayer by remember { mutableStateOf("") }
    var splitBillResults by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var paidMembers by remember { mutableStateOf(setOf<String>()) }
    var isOpeningExistingBill by remember { mutableStateOf(false) }
    var manualSplitResult by remember { mutableStateOf<ManualSplitResult?>(null) }
    var selectedReceiptUri by remember { mutableStateOf<Uri?>(null) }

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

    val splitBillUiState by splitBillViewModel.uiState.collectAsState()

    fun navigate(route: SplitBillRoute) {
        backStack.add(route)
    }

    fun back() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        } else {
            onExit()
        }
    }

    fun popToOverview() {
        backStack.clear()
        backStack.add(SplitBillRoute.Overview)
    }

    fun resetAndPopToOverview() {
        isOpeningExistingBill = false
        manualSplitResult = null
        selectedParticipants = emptyList()
        selectedPayer = ""
        splitBillResults = emptyMap()
        paidMembers = emptySet()
        popToOverview()
    }

    LaunchedEffect(backStack.size) {
        onSubScreenChange(backStack.last() != SplitBillRoute.Overview)
    }

    LaunchedEffect(scanRequest) {
        if (scanRequest > 0 && scanRequest != lastHandledScanRequest) {
            lastHandledScanRequest = scanRequest
            if (backStack.lastOrNull() != SplitBillRoute.Scan) {
                isOpeningExistingBill = false
                splitBillViewModel.clearCurrentBill()
                navigate(SplitBillRoute.Scan)
            }
        }
    }

    BackHandler(enabled = backStack.size > 1) {
        back()
    }

    when (backStack.last()) {
        SplitBillRoute.Overview -> {
            SplitBillOverviewScreen(
                viewModel = splitBillViewModel,
                onBackClick = { onExit() },
                onScanReceiptClick = {
                    isOpeningExistingBill = false
                    splitBillViewModel.clearCurrentBill()
                    navigate(SplitBillRoute.Scan)
                },
                onManualClick = {
                    isOpeningExistingBill = false
                    splitBillViewModel.clearCurrentBill()
                    navigate(SplitBillRoute.CalculateManual)
                },
                onSeeAllClick = {
                    navigate(SplitBillRoute.History)
                },
                onBillClick = { bill ->
                    isOpeningExistingBill = true
                    splitBillViewModel.openBill(bill)
                    selectedPayer = bill.participants.firstOrNull { it.isPaid }?.name
                        ?: bill.participants.firstOrNull()?.name.orEmpty()
                    navigate(SplitBillRoute.Detail)
                }
            )
        }

        SplitBillRoute.History -> {
            SplitBillHistoryScreen(
                bills = splitBillUiState.splitBills,
                onBackClick = { back() },
                onBillClick = { bill ->
                    isOpeningExistingBill = true
                    splitBillViewModel.openBill(bill)
                    selectedPayer = bill.participants.firstOrNull { it.isPaid }?.name
                        ?: bill.participants.firstOrNull()?.name.orEmpty()
                    navigate(SplitBillRoute.Detail)
                }
            )
        }

        SplitBillRoute.Scan -> {
            ScanReceiptScreen(
                onBackClick = { back() },
                onReceiptScanned = { uri, scannedData ->
                    selectedReceiptUri = uri
                    receiptData = scannedData
                    navigate(SplitBillRoute.Review)
                }
            )
        }

        SplitBillRoute.Review -> {
            val receiptUri = selectedReceiptUri
            if (receiptUri != null) {
                ReceiptReviewScreen(
                    receiptUri = receiptUri,
                    data = receiptData,
                    onBackClick = { back() },
                    onRescanClick = { back() },
                    onEditDetailsClick = { navigate(SplitBillRoute.EditReceipt) },
                    onConfirmClick = { navigate(SplitBillRoute.Participants) }
                )
            } else {
                LaunchedEffect(Unit) {
                    back()
                }
            }
        }

        SplitBillRoute.EditReceipt -> {
            EditReceiptScreen(
                data = receiptData,
                onDataChange = { updatedData ->
                    receiptData = updatedData
                },
                onBackClick = { back() },
                onSaveClick = { back() }
            )
        }

        SplitBillRoute.Participants -> {
            ParticipantsScreen(
                currentUserName = profileName,
                onBackClick = { back() },
                onConfirmClick = { participants, payer ->
                    selectedParticipants = participants
                    selectedPayer = payer
                    paidMembers = setOf(payer)
                    navigate(SplitBillRoute.Allocation)
                }
            )
        }

        SplitBillRoute.Allocation -> {
            ItemAllocationScreen(
                items = receiptData.items,
                participants = selectedParticipants,
                taxPercent = receiptData.taxPercent,
                service = receiptData.service,
                discount = receiptData.discount,
                other = receiptData.other,
                currentUser = profileName,
                onBackClick = { back() },
                onConfirmClick = { results ->
                    splitBillResults = results
                    navigate(SplitBillRoute.Detail)
                }
            )
        }

        SplitBillRoute.CalculateManual -> {
            CalculateManualScreen(
                onBackClick = { back() },
                initialMembers = listOf(profileName),
                initialResult = manualSplitResult,
                onConfirm = { result ->
                    manualSplitResult = result
                    selectedParticipants = result.shares.map { it.name }
                    splitBillResults = result.shares.associate { it.name to it.amount }
                    selectedPayer = result.payer ?: result.shares.firstOrNull()?.name ?: profileName
                    paidMembers = setOf(selectedPayer)
                    isOpeningExistingBill = false
                    navigate(SplitBillRoute.Detail)
                }
            )
        }

        SplitBillRoute.Detail -> {
            val existingBill = if (isOpeningExistingBill) {
                splitBillUiState.currentBill
            } else {
                null
            }

            val detailParticipants = existingBill?.participants?.map { it.name }
                ?: selectedParticipants

            val detailPayer = if (existingBill != null) {
                selectedPayer.ifBlank {
                    existingBill.participants.firstOrNull { it.isPaid }?.name
                        ?: existingBill.participants.firstOrNull()?.name.orEmpty()
                }
            } else {
                selectedPayer
            }

            val detailTotals = existingBill?.participants?.associate {
                it.name to it.amount.toLong()
            } ?: splitBillResults

            val detailPaidMembers = existingBill?.participants
                ?.filter { it.isPaid }
                ?.map { it.name }
                ?.toSet() ?: paidMembers

            SplitBillDetailScreen(
                participants = detailParticipants,
                payer = detailPayer,
                currentUser = profileName,
                memberTotals = detailTotals,
                paidMembers = detailPaidMembers,
                title = existingBill?.title ?: manualSplitResult?.title?.takeIf { it.isNotBlank() } ?: "Split Bill",
                date = existingBill?.date ?: manualSplitResult?.date ?: SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("id-ID")).format(Date()),
                onBackClick = { back() },
                onDeleteClick = {
                    val billId = splitBillUiState.currentBill?.id
                    if (billId != null) {
                        splitBillViewModel.deleteBill(billId)
                    }
                    splitBillViewModel.clearCurrentBill()
                    isOpeningExistingBill = false
                    popToOverview()
                },
                onSettlementClick = {
                    navigate(SplitBillRoute.PaymentStatus)
                },
                onFinishClick = {
                    if (isOpeningExistingBill) {
                        val bill = splitBillUiState.currentBill
                        if (bill != null) {
                            splitBillViewModel.saveSettlement()
                            val personalAmount = bill.participants
                                .firstOrNull { it.name.equals(profileName, ignoreCase = true) }
                                ?.amount?.toLong() ?: 0L

                            dompetKuViewModel.addSplitBillExpense(
                                splitBillId = bill.id,
                                title = bill.title,
                                amount = personalAmount,
                                date = bill.date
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
                        val title = manualSplitResult?.title ?: receiptData.title
                        val date = manualSplitResult?.date ?: receiptData.date
                        val items = if (manualSplitResult != null) {
                            emptyList()
                        } else {
                            receiptData.items.map { receiptItem ->
                                SplitBillItem(
                                    id = receiptItem.id.toString(),
                                    name = receiptItem.name,
                                    price = receiptItem.price.toDouble(),
                                    selectedParticipantIds = emptySet()
                                )
                            }
                        }

                        splitBillViewModel.saveNewSplitBill(
                            title = title,
                            date = date,
                            participants = participants,
                            items = items
                        )

                        val savedBill = splitBillViewModel.uiState.value.currentBill
                        if (savedBill != null) {
                            val personalAmount = savedBill.participants
                                .firstOrNull { it.name.equals(profileName, ignoreCase = true) }
                                ?.amount?.toLong() ?: 0L

                            dompetKuViewModel.addSplitBillExpense(
                                splitBillId = savedBill.id,
                                title = savedBill.title,
                                amount = personalAmount,
                                date = savedBill.date
                            )
                        }
                    }
                    resetAndPopToOverview()
                }
            )
        }

        SplitBillRoute.PaymentStatus -> {
            val existingBill = if (isOpeningExistingBill) {
                splitBillUiState.currentBill
            } else {
                null
            }

            val paymentParticipants = existingBill?.participants?.map { it.name }
                ?: selectedParticipants

            val paymentTotals = existingBill?.participants?.associate {
                it.name to it.amount.toLong()
            } ?: splitBillResults

            val paymentPaidMembers = existingBill?.participants
                ?.filter { it.isPaid }
                ?.map { it.name }
                ?.toSet() ?: paidMembers

            val paymentPayer = if (existingBill != null) {
                selectedPayer.ifBlank {
                    existingBill.participants.firstOrNull { it.isPaid }?.name
                        ?: existingBill.participants.firstOrNull()?.name.orEmpty()
                }
            } else {
                selectedPayer
            }

            PaymentStatusScreen(
                participants = paymentParticipants,
                memberTotals = paymentTotals,
                initialPaidMembers = paymentPaidMembers,
                payer = paymentPayer,
                onBackClick = { back() },
                onDoneClick = { updatedPaidMembers ->
                    paidMembers = updatedPaidMembers + listOfNotNull(paymentPayer)
                    if (isOpeningExistingBill) {
                        val bill = splitBillUiState.currentBill
                        bill?.let {
                            val updatedParticipants = it.participants.map { participant ->
                                participant.copy(
                                    isPaid = participant.name in paidMembers
                                )
                            }
                            splitBillViewModel.updateCurrentBill(
                                it.copy(
                                    participants = updatedParticipants,
                                    isSettled = updatedParticipants.isNotEmpty() &&
                                            updatedParticipants.all { p -> p.isPaid }
                                )
                            )
                        }
                    }
                    back()
                }
            )
        }
    }
}

@Composable
fun SplitBillNavGraph(
    onExit: () -> Unit = {},
    profileName: String = "Elfrida Gyon Widad",
    scanRequest: Int = 0,
    onSubScreenChange: (Boolean) -> Unit = {},
    splitBillViewModel: SplitBillViewModel = viewModel(),
    dompetKuViewModel: DompetKuViewModel = viewModel()
) {
    SplitBillNavHost(
        onExit = onExit,
        profileName = profileName,
        scanRequest = scanRequest,
        onSubScreenChange = onSubScreenChange,
        splitBillViewModel = splitBillViewModel,
        dompetKuViewModel = dompetKuViewModel
    )
}
