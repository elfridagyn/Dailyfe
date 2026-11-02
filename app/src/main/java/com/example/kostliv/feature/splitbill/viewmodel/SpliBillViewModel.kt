package com.example.kostliv.feature.splitbill.viewmodel

import androidx.lifecycle.ViewModel
import com.example.kostliv.feature.splitbill.model.SplitBill
import com.example.kostliv.feature.splitbill.model.SplitBillItem
import com.example.kostliv.feature.splitbill.model.SplitBillParticipant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SplitBillUiState(
    val splitBills: List<SplitBill> = emptyList(),
    val currentBill: SplitBill? = null,
    val selectedMethod: String = "manual"
)

class SplitBillViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        SplitBillUiState(
            splitBills = dummySplitBills()
        )
    )

    val uiState: StateFlow<SplitBillUiState> = _uiState.asStateFlow()

    companion object {
        private fun dummySplitBills(): List<SplitBill> {
            return listOf(
                SplitBill(
                    id = "1",
                    title = "Makan Bersama",
                    date = "02 November 2026",
                    totalAmount = 60000.0,
                    participants = listOf(
                        SplitBillParticipant(
                            id = "p1",
                            name = "Intan",
                            amount = 25000.0,
                            isPaid = true
                        ),
                        SplitBillParticipant(
                            id = "p2",
                            name = "Sarah",
                            amount = 25000.0,
                            isPaid = true
                        ),
                        SplitBillParticipant(
                            id = "p3",
                            name = "Elfrida",
                            amount = 10000.0
                        )
                    )
                )
            )
        }
    }

    // Memilih metode Split Bill
    fun selectMethod(method: String) {
        _uiState.value = _uiState.value.copy(
            selectedMethod = method
        )
    }

    // Membuat transaksi baru
    fun createBill(
        title: String,
        date: String,
        items: List<SplitBillItem>,
        participants: List<SplitBillParticipant>
    ) {
        val total = items.sumOf { it.price }

        val bill = SplitBill(
            id = System.currentTimeMillis().toString(),
            title = title,
            date = date,
            totalAmount = total,
            items = items,
            participants = participants
        )

        _uiState.value = _uiState.value.copy(
            currentBill = bill
        )
    }

    // Menambahkan anggota
    fun addParticipant(participant: SplitBillParticipant) {
        val bill = _uiState.value.currentBill ?: return

        _uiState.value = _uiState.value.copy(
            currentBill = bill.copy(
                participants = bill.participants + participant
            )
        )
    }

    // Menghapus anggota
    fun removeParticipant(participantId: String) {
        val bill = _uiState.value.currentBill ?: return

        val updatedItems = bill.items.map { item ->
            item.copy(
                selectedParticipantIds =
                    item.selectedParticipantIds - participantId
            )
        }

        _uiState.value = _uiState.value.copy(
            currentBill = bill.copy(
                participants = bill.participants.filterNot {
                    it.id == participantId
                },
                items = updatedItems
            )
        )
    }

    // Memilih atau membatalkan anggota pada suatu item
    fun toggleParticipantForItem(
        itemId: String,
        participantId: String
    ) {
        val bill = _uiState.value.currentBill ?: return

        val updatedItems = bill.items.map { item ->
            if (item.id == itemId) {
                val selected = item.selectedParticipantIds

                val updatedSelection = if (participantId in selected) {
                    selected - participantId
                } else {
                    selected + participantId
                }

                item.copy(
                    selectedParticipantIds = updatedSelection
                )
            } else {
                item
            }
        }

        val updatedBill = bill.copy(items = updatedItems)
        _uiState.value = _uiState.value.copy(
            currentBill = recalculateAmounts(updatedBill)
        )
    }

    // Menghitung nominal setiap anggota berdasarkan item
    private fun recalculateAmounts(bill: SplitBill): SplitBill {
        val updatedParticipants = bill.participants.map { participant ->

            val total = bill.items.sumOf { item ->
                if (participant.id in item.selectedParticipantIds &&
                    item.selectedParticipantIds.isNotEmpty()
                ) {
                    item.price / item.selectedParticipantIds.size
                } else {
                    0.0
                }
            }

            participant.copy(amount = total)
        }

        return bill.copy(
            participants = updatedParticipants
        )
    }

    // Mengubah status pelunasan anggota
    fun togglePaid(participantId: String) {
        val bill = _uiState.value.currentBill ?: return

        val updatedParticipants = bill.participants.map { participant ->
            if (participant.id == participantId) {
                participant.copy(isPaid = !participant.isPaid)
            } else {
                participant
            }
        }

        val updatedBill = bill.copy(
            participants = updatedParticipants,
            isSettled = updatedParticipants.isNotEmpty() &&
                    updatedParticipants.all { it.isPaid }
        )

        _uiState.value = _uiState.value.copy(
            currentBill = updatedBill
        )
    }

    // Menyimpan perubahan pelunasan ke riwayat
    fun saveSettlement() {
        val bill = _uiState.value.currentBill ?: return

        val updatedBill = bill.copy(
            isSettled = bill.participants.isNotEmpty() &&
                    bill.participants.all { it.isPaid }
        )

        _uiState.value = _uiState.value.copy(
            currentBill = updatedBill
        )

        updateBillInHistory(updatedBill)
    }

    fun updateCurrentBill(bill: SplitBill) {
        _uiState.value = _uiState.value.copy(
            currentBill = bill
        )
    }
    // Menyimpan transaksi ke riwayat
    fun saveBill() {
        val bill = _uiState.value.currentBill ?: return

        val updatedList = _uiState.value.splitBills
            .filterNot { it.id == bill.id } + bill

        _uiState.value = _uiState.value.copy(
            splitBills = updatedList
        )
    }

    // Menghapus transaksi
    fun deleteBill(billId: String) {
        _uiState.value = _uiState.value.copy(
            splitBills = _uiState.value.splitBills.filterNot {
                it.id == billId
            },
            currentBill = if (_uiState.value.currentBill?.id == billId) {
                null
            } else {
                _uiState.value.currentBill
            }
        )
    }

    // Membuka detail transaksi
    fun openBill(bill: SplitBill) {
        _uiState.value = _uiState.value.copy(
            currentBill = bill
        )
    }

    // Memperbarui data transaksi di riwayat
    private fun updateBillInHistory(bill: SplitBill) {
        _uiState.value = _uiState.value.copy(
            splitBills = _uiState.value.splitBills.map {
                if (it.id == bill.id) bill else it
            }
        )
    }

    // Kembali ke Overview
    fun clearCurrentBill() {
        _uiState.value = _uiState.value.copy(
            currentBill = null
        )
    }
    fun saveNewSplitBill(
        title: String,
        date: String,
        participants: List<SplitBillParticipant>
    ) {
        val total = participants.sumOf { it.amount }

        val bill = SplitBill(
            id = System.currentTimeMillis().toString(),
            title = title,
            date = date,
            totalAmount = total,
            participants = participants,
            isSettled = participants.isNotEmpty() &&
                    participants.all { it.isPaid }
        )

        _uiState.value = _uiState.value.copy(
            currentBill = bill,
            splitBills = listOf(bill) + _uiState.value.splitBills
        )
    }
}
