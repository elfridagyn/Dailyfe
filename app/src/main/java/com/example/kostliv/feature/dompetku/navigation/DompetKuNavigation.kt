package com.example.kostliv.feature.dompetku.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.kostliv.feature.dompetku.screens.CategoryBudgetScreen
import com.example.kostliv.feature.dompetku.screens.DompetKuScreen
import com.example.kostliv.feature.dompetku.screens.MonthlyBudgetScreen
import com.example.kostliv.feature.dompetku.screens.TransactionDetailScreen
import com.example.kostliv.feature.dompetku.screens.TransactionFormScreen
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuScreenRoute
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuViewModel

@Composable
fun DompetKuNavigation(
    viewModel: DompetKuViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    BackHandler(enabled = !uiState.isRootDashboard) {
        viewModel.navigateBack()
    }

    when (val route = uiState.currentRoute) {
        is DompetKuScreenRoute.Dashboard -> {
            DompetKuScreen(
                uiState = uiState,
                onSelectFilter = viewModel::selectFilter,
                onSelectMonthYear = viewModel::selectMonthYear,
                onTransactionClick = viewModel::openTransactionDetail,
                onOpenMonthlyBudget = viewModel::openMonthlyBudget,
                onOpenAddExpense = viewModel::openAddExpenseForm,
                onOpenAddIncome = viewModel::openAddIncomeForm,
                modifier = modifier
            )
        }

        is DompetKuScreenRoute.Detail -> {
            val transaction = viewModel.getTransactionById(route.transactionId)
            TransactionDetailScreen(
                transaction = transaction,
                onBackClick = { viewModel.navigateBack() },
                onEditClick = { txId -> viewModel.openEditTransactionForm(txId) },
                onDeleteConfirm = { txId -> viewModel.deleteTransaction(txId) },
                modifier = modifier
            )
        }

        is DompetKuScreenRoute.Form -> {
            val existingTx = route.editTransactionId?.let { viewModel.getTransactionById(it) }
            TransactionFormScreen(
                isEdit = route.isEdit,
                existingTransaction = existingTx,
                initialType = route.initialType,
                defaultMonth = uiState.selectedMonth,
                defaultYear = uiState.selectedYear,
                onBackClick = { viewModel.navigateBack() },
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
                },
                modifier = modifier
            )
        }

        is DompetKuScreenRoute.MonthlyBudgetRoute -> {
            MonthlyBudgetScreen(
                uiState = uiState,
                onBackClick = { viewModel.navigateBack() },
                onSelectMonthYear = viewModel::selectMonthYear,
                onOpenCategoryBudget = { category -> viewModel.openCategoryBudget(category) },
                onSaveBudgetConfirm = { viewModel.openDashboard() },
                modifier = modifier
            )
        }

        is DompetKuScreenRoute.CategoryBudgetRoute -> {
            CategoryBudgetScreen(
                initialCategory = route.initialCategory,
                getCategoryLimit = { category -> viewModel.getCategoryBudgetLimit(category) },
                getCategoryUsed = { category -> viewModel.getCategoryUsedAmount(category) },
                onBackClick = { viewModel.navigateBack() },
                onSaveBudget = { category, limit ->
                    viewModel.saveCategoryBudget(category, limit)
                },
                modifier = modifier
            )
        }
    }
}
