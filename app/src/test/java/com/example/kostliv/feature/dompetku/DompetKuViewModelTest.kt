package com.example.kostliv.feature.dompetku

import com.example.kostliv.feature.dompetku.model.TransactionCategory
import com.example.kostliv.feature.dompetku.model.TransactionFilter
import com.example.kostliv.feature.dompetku.model.TransactionType
import com.example.kostliv.feature.dompetku.model.toDomain
import com.example.kostliv.feature.dompetku.model.toEntity
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DompetKuViewModelTest {

    @Test
    fun initialState_hasNoDummyData() {
        val viewModel = DompetKuViewModel(enableRemoteSync = false)
        val state = viewModel.uiState.value

        assertTrue(state.allTransactions.isEmpty())
        assertTrue(state.allBudgets.isEmpty())
        assertEquals(0L, state.totalIncome)
        assertEquals(0L, state.totalExpense)
        assertEquals(0L, state.balance)
        assertEquals(0L, state.totalBudgetLimit)
    }

    @Test
    fun crudTransaction_createReadUpdateDelete_updatesBalanceAndBudgetCorrectly() {
        val viewModel = DompetKuViewModel(enableRemoteSync = false)
        viewModel.selectMonthYear(11, 2026)
        viewModel.saveCategoryBudget(TransactionCategory.MAKANAN, 600_000L)

        // 1. Create Income Rp1.500.000
        viewModel.addTransaction(
            type = TransactionType.INCOME,
            title = "Kiriman orang tua",
            amount = 1_500_000L,
            category = TransactionCategory.UANG_BULANAN,
            day = 1,
            month = 11,
            year = 2026,
            notes = "Uang bulanan",
            receiptUri = null,
            receiptFileName = null
        )

        // 2. Create Expense Rp50.000 in Makanan
        viewModel.addTransaction(
            type = TransactionType.EXPENSE,
            title = "Makan malam ayam bakar",
            amount = 50_000L,
            category = TransactionCategory.MAKANAN,
            day = 4,
            month = 11,
            year = 2026,
            notes = "Ayam bakar kampus",
            receiptUri = null,
            receiptFileName = null
        )

        var state = viewModel.uiState.value
        assertEquals(2, state.allTransactions.size)
        assertEquals(1_500_000L, state.totalIncome)
        assertEquals(50_000L, state.totalExpense)
        assertEquals(1_450_000L, state.balance)
        assertEquals(50_000L, viewModel.getCategoryUsedAmount(TransactionCategory.MAKANAN))
        assertEquals(550_000L, state.totalBudgetRemaining)

        val expenseTx = state.allTransactions.first { it.type == TransactionType.EXPENSE }

        // 3. Update Expense from Rp50.000 to Rp80.000
        viewModel.updateTransaction(
            transactionId = expenseTx.id,
            type = TransactionType.EXPENSE,
            title = "Makan malam ayam bakar",
            amount = 80_000L,
            category = TransactionCategory.MAKANAN,
            day = 4,
            month = 11,
            year = 2026,
            notes = "Ayam bakar + minuman",
            receiptUri = null,
            receiptFileName = null
        )

        state = viewModel.uiState.value
        assertEquals(80_000L, state.totalExpense)
        assertEquals(1_420_000L, state.balance)
        assertNotNull(viewModel.getTransactionById(expenseTx.id))
        assertEquals(80_000L, viewModel.getTransactionById(expenseTx.id)?.amount)

        // 4. Delete Expense
        viewModel.deleteTransaction(expenseTx.id)
        state = viewModel.uiState.value
        assertNull(viewModel.getTransactionById(expenseTx.id))
        assertEquals(0L, state.totalExpense)
        assertEquals(1_500_000L, state.balance)
    }

    @Test
    fun crudCategoryBudget_createUpdateDelete_worksWithoutDuplicating() {
        val viewModel = DompetKuViewModel(enableRemoteSync = false)

        // Create budget
        viewModel.saveCategoryBudget(TransactionCategory.MAKANAN, 600_000L)
        assertEquals(1, viewModel.uiState.value.categoryBudgetProgressList.size)
        assertEquals(600_000L, viewModel.getCategoryBudgetLimit(TransactionCategory.MAKANAN))

        // Update budget (should not duplicate)
        viewModel.saveCategoryBudget(TransactionCategory.MAKANAN, 750_000L)
        assertEquals(1, viewModel.uiState.value.categoryBudgetProgressList.size)
        assertEquals(750_000L, viewModel.getCategoryBudgetLimit(TransactionCategory.MAKANAN))
        assertEquals(750_000L, viewModel.uiState.value.totalBudgetLimit)

        // Delete budget
        viewModel.deleteCategoryBudget(TransactionCategory.MAKANAN)
        assertEquals(0, viewModel.uiState.value.categoryBudgetProgressList.size)
        assertEquals(0L, viewModel.getCategoryBudgetLimit(TransactionCategory.MAKANAN))
    }

    @Test
    fun supabaseEntityMapping_roundTripsTransactionAndBudget() {
        val viewModel = DompetKuViewModel(enableRemoteSync = false)
        viewModel.addTransaction(
            type = TransactionType.EXPENSE,
            title = "Ojek kampus",
            amount = 15_000L,
            category = TransactionCategory.TRANSPORTASI,
            day = 21,
            month = 11,
            year = 2026,
            notes = "Ke gedung kuliah",
            receiptUri = null,
            receiptFileName = null
        )
        val domainTx = viewModel.uiState.value.allTransactions.first()
        val entity = domainTx.toEntity(userId = "user-123")
        assertEquals("2026-11-21", entity.transactionDate)
        assertEquals("expense", entity.type)

        val mappedBack = entity.toDomain()
        assertEquals(domainTx.id, mappedBack.id)
        assertEquals(domainTx.amount, mappedBack.amount)
        assertEquals(TransactionCategory.TRANSPORTASI, mappedBack.category)
        assertEquals(21, mappedBack.day)
        assertEquals(11, mappedBack.month)
        assertEquals(2026, mappedBack.year)
    }
}
