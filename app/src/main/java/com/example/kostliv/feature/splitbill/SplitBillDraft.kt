package com.example.kostliv.feature.splitbill

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuViewModel
import com.example.kostliv.feature.splitbill.model.SplitBillItem
import com.example.kostliv.feature.splitbill.model.SplitBillParticipant
import com.example.kostliv.feature.splitbill.viewmodel.SplitBillViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.ViewModel

internal class SplitBillDraft : ViewModel() {
    // Split bill internal states
    var selectedParticipants by mutableStateOf(listOf<String>())
    var selectedPayer by mutableStateOf("")
    var splitBillResults by mutableStateOf<Map<String, Long>>(emptyMap())
    var paidMembers by mutableStateOf(setOf<String>())
    var isOpeningExistingBill by mutableStateOf(false)
    var manualSplitResult by mutableStateOf<ManualSplitResult?>(null)
    var selectedReceiptUri by mutableStateOf<Uri?>(null)

    var receiptData by mutableStateOf(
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

    @Composable
    fun Overview(
        splitBillViewModel: SplitBillViewModel,
        onOpenScan: () -> Unit,
        onOpenCalculateManual: () -> Unit,
        onOpenHistory: () -> Unit,
        onOpenDetail: () -> Unit,
        onBack: () -> Unit
    ) {
        SplitBillOverviewScreen(
            viewModel = splitBillViewModel,
            onBackClick = { onBack() },
            onScanReceiptClick = {
                isOpeningExistingBill = false
                splitBillViewModel.clearCurrentBill()
                onOpenScan()
            },
            onManualClick = {
                isOpeningExistingBill = false
                splitBillViewModel.clearCurrentBill()
                onOpenCalculateManual()
            },
            onSeeAllClick = {
                onOpenHistory()
            },
            onBillClick = { bill ->
                isOpeningExistingBill = true
                splitBillViewModel.openBill(bill)
                selectedPayer = bill.participants.firstOrNull { it.isPaid }?.name
                    ?: bill.participants.firstOrNull()?.name.orEmpty()
                onOpenDetail()
            }
        )
    }

    @Composable
    fun History(
        splitBillViewModel: SplitBillViewModel,
        onOpenDetail: () -> Unit,
        onBack: () -> Unit
    ) {
        val splitBillUiState by splitBillViewModel.uiState.collectAsState()
        SplitBillHistoryScreen(
            bills = splitBillUiState.splitBills,
            onBackClick = { onBack() },
            onBillClick = { bill ->
                isOpeningExistingBill = true
                splitBillViewModel.openBill(bill)
                selectedPayer = bill.participants.firstOrNull { it.isPaid }?.name
                    ?: bill.participants.firstOrNull()?.name.orEmpty()
                onOpenDetail()
            }
        )
    }

    @Composable
    fun Scan(
        onOpenReview: () -> Unit,
        onBack: () -> Unit
    ) {
        LaunchedEffect(Unit) {
            isOpeningExistingBill = false
        }
        ScanReceiptScreen(
            onBackClick = { onBack() },
            onReceiptScanned = { uri, scannedData ->
                selectedReceiptUri = uri
                receiptData = scannedData
                onOpenReview()
            }
        )
    }

    @Composable
    fun Review(
        onOpenEditReceipt: () -> Unit,
        onOpenParticipants: () -> Unit,
        onBack: () -> Unit
    ) {
        val receiptUri = selectedReceiptUri
        if (receiptUri != null) {
            ReceiptReviewScreen(
                receiptUri = receiptUri,
                data = receiptData,
                onBackClick = { onBack() },
                onRescanClick = { onBack() },
                onEditDetailsClick = { onOpenEditReceipt() },
                onConfirmClick = { onOpenParticipants() }
            )
        } else {
            LaunchedEffect(Unit) {
                onBack()
            }
        }
    }

    @Composable
    fun EditReceipt(
        onBack: () -> Unit
    ) {
        EditReceiptScreen(
            data = receiptData,
            onDataChange = { updatedData ->
                receiptData = updatedData
            },
            onBackClick = { onBack() },
            onSaveClick = { onBack() }
        )
    }

    @Composable
    fun Participants(
        profileName: String,
        onOpenAllocation: () -> Unit,
        onBack: () -> Unit
    ) {
        ParticipantsScreen(
            currentUserName = profileName,
            onBackClick = { onBack() },
            onConfirmClick = { participants, payer ->
                selectedParticipants = participants
                selectedPayer = payer
                paidMembers = setOf(payer)
                onOpenAllocation()
            }
        )
    }

    @Composable
    fun Allocation(
        profileName: String,
        onOpenDetail: () -> Unit,
        onBack: () -> Unit
    ) {
        ItemAllocationScreen(
            items = receiptData.items,
            participants = selectedParticipants,
            taxPercent = receiptData.taxPercent,
            service = receiptData.service,
            discount = receiptData.discount,
            other = receiptData.other,
            currentUser = profileName,
            onBackClick = { onBack() },
            onConfirmClick = { results ->
                splitBillResults = results
                onOpenDetail()
            }
        )
    }

    @Composable
    fun CalculateManual(
        profileName: String,
        onOpenDetail: () -> Unit,
        onBack: () -> Unit
    ) {
        CalculateManualScreen(
            onBackClick = { onBack() },
            initialMembers = listOf(profileName),
            initialResult = manualSplitResult,
            onConfirm = { result ->
                manualSplitResult = result
                selectedParticipants = result.shares.map { it.name }
                splitBillResults = result.shares.associate { it.name to it.amount }
                selectedPayer = result.payer ?: result.shares.firstOrNull()?.name ?: profileName
                paidMembers = setOf(selectedPayer)
                isOpeningExistingBill = false
                onOpenDetail()
            }
        )
    }

    @Composable
    fun Detail(
        profileName: String,
        splitBillViewModel: SplitBillViewModel,
        dompetKuViewModel: DompetKuViewModel,
        onOpenPaymentStatus: () -> Unit,
        onBack: () -> Unit,
        onOverview: () -> Unit
    ) {
        val splitBillUiState by splitBillViewModel.uiState.collectAsState()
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
            onBackClick = { onBack() },
            onDeleteClick = {
                val billId = splitBillUiState.currentBill?.id
                if (billId != null) {
                    splitBillViewModel.deleteBill(billId)
                }
                splitBillViewModel.clearCurrentBill()
                isOpeningExistingBill = false
                onOverview()
            },
            onSettlementClick = {
                onOpenPaymentStatus()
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
                reset()
                onOverview()
            }
        )
    }

    @Composable
    fun PaymentStatus(
        splitBillViewModel: SplitBillViewModel,
        onBack: () -> Unit
    ) {
        val splitBillUiState by splitBillViewModel.uiState.collectAsState()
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
            onBackClick = { onBack() },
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
                onBack()
            }
        )
    }

    private fun reset() {
        isOpeningExistingBill = false
        manualSplitResult = null
        selectedParticipants = emptyList()
        selectedPayer = ""
        splitBillResults = emptyMap()
        paidMembers = emptySet()
    }
}
