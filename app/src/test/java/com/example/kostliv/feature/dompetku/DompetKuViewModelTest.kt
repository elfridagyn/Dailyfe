package com.example.kostliv.feature.dompetku

import com.example.kostliv.feature.dompetku.model.TransactionCategory
import com.example.kostliv.feature.dompetku.model.TransactionFilter
import com.example.kostliv.feature.dompetku.model.TransactionType
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DompetKuViewModelTest {

    @Test
    fun initialDummyData_isMathematicallyConsistentWithScreenshots() {
        val viewModel = DompetKuViewModel()
        val state = viewModel.uiState.value

        assertEquals(11, state.selectedMonth)
        assertEquals(2026, state.selectedYear)
        assertEquals(1_500_000L, state.totalIncome)
        assertEquals(250_000L, state.totalExpense)
        assertEquals(1_250_000L, state.balance)
        assertEquals(1_200_000L, state.totalBudgetLimit)
        assertEquals(250_000L, state.totalBudgetUsed)
        assertEquals(950_000L, state.totalBudgetRemaining)
        assertEquals(21, state.budgetUsedPercent)
    }

    @Test
    fun filterMakan_returnsOnlyFoodTransactionsTotaling120k() {
        val viewModel = DompetKuViewModel()
        viewModel.selectFilter(TransactionFilter.FOOD)
        val state = viewModel.uiState.value

        assertEquals(TransactionFilter.FOOD, state.selectedFilter)
        assertEquals(3, state.filteredTransactions.size)
        assertEquals(120_000L, state.filteredCategoryExpenseTotal)
    }

    @Test
    fun addEditDeleteTransaction_updatesBalanceAndBudgetCorrectly() {
        val viewModel = DompetKuViewModel()

        // 1. Add Expense Rp50.000 in Makanan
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
        assertEquals(300_000L, state.totalExpense)
        assertEquals(1_200_000L, state.balance)
        assertEquals(170_000L, viewModel.getCategoryUsedAmount(TransactionCategory.MAKANAN))

        // 2. Edit tx_nov_1 from Rp18.000 to Rp28.000
        viewModel.updateTransaction(
            transactionId = "tx_nov_1",
            type = TransactionType.EXPENSE,
            title = "Makan siang warteg",
            amount = 28_000L,
            category = TransactionCategory.MAKANAN,
            day = 1,
            month = 11,
            year = 2026,
            notes = "Nasi ayam + telur",
            receiptUri = null,
            receiptFileName = "kantn_02nov.jpg"
        )

        state = viewModel.uiState.value
        assertEquals(310_000L, state.totalExpense)
        assertEquals(1_190_000L, state.balance)
        assertNotNull(viewModel.getTransactionById("tx_nov_1"))
        assertEquals(28_000L, viewModel.getTransactionById("tx_nov_1")?.amount)

        // 3. Delete tx_nov_1 (Rp28.000)
        viewModel.deleteTransaction("tx_nov_1")
        state = viewModel.uiState.value
        assertNull(viewModel.getTransactionById("tx_nov_1"))
        assertEquals(282_000L, state.totalExpense)
        assertEquals(1_218_000L, state.balance)
    }

    @Test
    fun saveCategoryBudget_updatesLimitWithoutDuplicating() {
        val viewModel = DompetKuViewModel()
        val initialBudgetCount = viewModel.uiState.value.categoryBudgetProgressList.size

        viewModel.saveCategoryBudget(TransactionCategory.MAKANAN, 750_000L)

        val state = viewModel.uiState.value
        assertEquals(initialBudgetCount, state.categoryBudgetProgressList.size)
        assertEquals(750_000L, viewModel.getCategoryBudgetLimit(TransactionCategory.MAKANAN))
        assertEquals(1_350_000L, state.totalBudgetLimit)
    }
}
