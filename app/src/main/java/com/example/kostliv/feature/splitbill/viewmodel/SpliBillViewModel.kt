package com.example.kostliv.feature.splitbill.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kostliv.data.ActionType
import com.example.kostliv.data.ActivityNotificationManager
import com.example.kostliv.data.NotificationCategory
import com.example.kostliv.data.remote.SupabaseClient
import com.example.kostliv.feature.splitbill.model.SplitBill
import com.example.kostliv.feature.splitbill.model.SplitBillEntity
import com.example.kostliv.feature.splitbill.model.SplitBillItem
import com.example.kostliv.feature.splitbill.model.SplitBillParticipant
import com.example.kostliv.feature.splitbill.model.SplitBillParticipantEntity
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SplitBillUiState(
    val splitBills: List<SplitBill> = emptyList(),
    val currentBill: SplitBill? = null,
    val selectedMethod: String = "manual",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class SplitBillViewModel : ViewModel() {

    private val supabase = SupabaseClient.client

    private val _uiState = MutableStateFlow(SplitBillUiState())
    val uiState: StateFlow<SplitBillUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            kotlinx.coroutines.delay(500) // Tunggu sesi auth Supabase pulih
            fetchSplitBills()
        }
    }

    private fun sortBillsNewestFirst(bills: List<SplitBill>): List<SplitBill> {
        return bills.sortedWith(
            compareByDescending<SplitBill> { it.id.toLongOrNull() ?: 0L }
                .thenByDescending { it.date }
                .thenByDescending { it.id }
        )
    }

    fun fetchSplitBills() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val userId = supabase.auth.currentUserOrNull()?.id
                val billEntities = if (userId != null) {
                    supabase.from("split_bills").select {
                        filter {
                            eq("user_id", userId)
                        }
                    }.decodeList<SplitBillEntity>()
                } else {
                    emptyList<SplitBillEntity>()
                }

                val billIds = billEntities.map { it.id }

                val participantEntities = try {
                    supabase.from("split_bill_participants").select().decodeList<SplitBillParticipantEntity>()
                } catch (_: Exception) {
                    emptyList<SplitBillParticipantEntity>()
                }.filter { it.splitBillId in billIds }

                val itemEntities = try {
                    supabase.from("split_bill_items").select().decodeList<com.example.kostliv.feature.splitbill.model.SplitBillItemEntity>()
                } catch (_: Exception) {
                    emptyList<com.example.kostliv.feature.splitbill.model.SplitBillItemEntity>()
                }.filter { it.splitBillId in billIds }

                val participantsMap = participantEntities.groupBy { it.splitBillId }
                val itemsMap = itemEntities.groupBy { it.splitBillId }

                val bills = billEntities.map { billEntity ->
                    val participantsForBill = participantsMap[billEntity.id]?.map { p ->
                        SplitBillParticipant(
                            id = p.id,
                            name = p.name,
                            amount = p.amount,
                            isPaid = p.isPaid
                        )
                    } ?: emptyList()

                    val itemsForBill = itemsMap[billEntity.id]?.map { i ->
                        SplitBillItem(
                            id = i.id,
                            name = i.name,
                            price = i.price
                        )
                    } ?: emptyList()

                    SplitBill(
                        id = billEntity.id,
                        title = billEntity.title,
                        date = billEntity.billDate,
                        totalAmount = billEntity.totalAmount,
                        participants = participantsForBill,
                        items = itemsForBill,
                        isSettled = participantsForBill.isNotEmpty() && participantsForBill.all { it.isPaid }
                    )
                }

                _uiState.value = _uiState.value.copy(
                    splitBills = sortBillsNewestFirst(bills),
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal memuat: ${e.message}"
                )
            }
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

        ActivityNotificationManager.addNotification(
            title = "Status Split Bill Diperbarui",
            message = "Memperbarui pelunasan Split Bill '${bill.title}'",
            category = NotificationCategory.SPLITBILL,
            actionType = ActionType.UPDATE
        )

        _uiState.value = _uiState.value.copy(
            currentBill = updatedBill
        )

        updateBillInHistory(updatedBill)

        saveBillToSupabase(updatedBill)
    }

    fun updateCurrentBill(bill: SplitBill) {
        _uiState.value = _uiState.value.copy(
            currentBill = bill
        )
    }

    // Menyimpan transaksi ke riwayat & Supabase
    fun saveBill() {
        val bill = _uiState.value.currentBill ?: return

        val updatedList = sortBillsNewestFirst(
            _uiState.value.splitBills.filterNot { it.id == bill.id } + bill
        )

        _uiState.value = _uiState.value.copy(
            splitBills = updatedList
        )

        saveBillToSupabase(bill)
    }

    private fun saveBillToSupabase(bill: SplitBill) {
        viewModelScope.launch {
            try {
                val userId = supabase.auth.currentUserOrNull()?.id

                val billEntity = SplitBillEntity(
                    id = bill.id,
                    userId = userId,
                    title = bill.title,
                    totalAmount = bill.totalAmount,
                    billDate = bill.date,
                    notes = ""
                )

                supabase.from("split_bills").upsert(billEntity)

                for (participant in bill.participants) {
                    val participantEntity = SplitBillParticipantEntity(
                        id = participant.id.ifBlank { System.currentTimeMillis().toString() + "_" + participant.name },
                        splitBillId = bill.id,
                        userId = userId,
                        name = participant.name,
                        amount = participant.amount,
                        isPaid = participant.isPaid
                    )
                    supabase.from("split_bill_participants").upsert(participantEntity)
                }

                for (item in bill.items) {
                    val itemEntity = com.example.kostliv.feature.splitbill.model.SplitBillItemEntity(
                        id = item.id.ifBlank { System.currentTimeMillis().toString() + "_" + item.name },
                        splitBillId = bill.id,
                        name = item.name,
                        price = item.price,
                        quantity = 1
                    )
                    supabase.from("split_bill_items").upsert(itemEntity)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = "Gagal simpan ke Supabase: ${e.message}")
            }
        }
    }

    // Menghapus transaksi
    fun deleteBill(billId: String) {
        val deletedTitle = _uiState.value.splitBills.firstOrNull { it.id == billId }?.title ?: "Split Bill"
        ActivityNotificationManager.addNotification(
            title = "Split Bill Dihapus",
            message = "Menghapus '$deletedTitle'",
            category = NotificationCategory.SPLITBILL,
            actionType = ActionType.DELETE
        )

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

        viewModelScope.launch {
            try {
                supabase.from("split_bill_items").delete {
                    filter {
                        eq("split_bill_id", billId)
                    }
                }
                supabase.from("split_bill_participants").delete {
                    filter {
                        eq("split_bill_id", billId)
                    }
                }
                supabase.from("split_bills").delete {
                    filter {
                        eq("id", billId)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = "Gagal hapus: ${e.message}")
            }
        }
    }

    // Membuka detail transaksi
    fun openBill(bill: SplitBill) {
        _uiState.value = _uiState.value.copy(
            currentBill = bill
        )
    }

    // Memperbarui data transaksi di riwayat
    private fun updateBillInHistory(bill: SplitBill) {
        val updatedList = sortBillsNewestFirst(
            _uiState.value.splitBills.map {
                if (it.id == bill.id) bill else it
            }
        )
        _uiState.value = _uiState.value.copy(
            splitBills = updatedList
        )
    }

    // Kembali ke Overview
    fun clearCurrentBill() {
        _uiState.value = _uiState.value.copy(
            currentBill = null
        )
    }

    fun clearBills() {
        _uiState.value = SplitBillUiState()
    }

    fun saveNewSplitBill(
        title: String,
        date: String,
        participants: List<SplitBillParticipant>,
        items: List<SplitBillItem> = emptyList()
    ) {
        val total = if (items.isNotEmpty()) {
            items.sumOf { it.price }
        } else {
            participants.sumOf { it.amount }
        }

        val bill = SplitBill(
            id = System.currentTimeMillis().toString(),
            title = title,
            date = date,
            totalAmount = total,
            participants = participants,
            items = items,
            isSettled = participants.isNotEmpty() &&
                    participants.all { it.isPaid }
        )

        _uiState.value = _uiState.value.copy(
            currentBill = bill,
            splitBills = sortBillsNewestFirst((listOf(bill) + _uiState.value.splitBills).distinctBy { it.id })
        )

        ActivityNotificationManager.addNotification(
            title = "Split Bill Dibuat",
            message = "Membuat Split Bill '$title' dengan total Rp ${total.toLong()}",
            category = NotificationCategory.SPLITBILL,
            actionType = ActionType.ADD
        )

        saveBillToSupabase(bill)
    }
}
