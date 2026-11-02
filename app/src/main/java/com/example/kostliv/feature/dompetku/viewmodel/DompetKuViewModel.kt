package com.example.kostliv.feature.dompetku.viewmodel

import android.net.Uri
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Calendar
import androidx.lifecycle.ViewModel
import com.example.kostliv.feature.dompetku.model.CategoryBudgetProgress
import com.example.kostliv.feature.dompetku.model.MonthlyBudget
import com.example.kostliv.feature.dompetku.model.Transaction
import com.example.kostliv.feature.dompetku.model.TransactionCategory
import com.example.kostliv.feature.dompetku.model.TransactionFilter
import com.example.kostliv.feature.dompetku.model.TransactionType
import com.example.kostliv.feature.dompetku.model.monthNameFull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

sealed class DompetKuScreenRoute {
    data object Dashboard : DompetKuScreenRoute()
    data class Detail(val transactionId: String) : DompetKuScreenRoute()
    data class Form(
        val isEdit: Boolean = false,
        val editTransactionId: String? = null,
        val initialType: TransactionType = TransactionType.EXPENSE
    ) : DompetKuScreenRoute()
    data object MonthlyBudgetRoute : DompetKuScreenRoute()
    data class CategoryBudgetRoute(
        val initialCategory: TransactionCategory = TransactionCategory.MAKANAN
    ) : DompetKuScreenRoute()
}

data class DompetKuUiState(
    val currentRoute: DompetKuScreenRoute = DompetKuScreenRoute.Dashboard,
    val selectedMonth: Int = 11,
    val selectedYear: Int = 2026,
    val selectedFilter: TransactionFilter = TransactionFilter.ALL,
    val allTransactions: List<Transaction> = emptyList(),
    val allBudgets: List<MonthlyBudget> = emptyList(),
    // Derived state for active month
    val monthTransactions: List<Transaction> = emptyList(),
    val filteredTransactions: List<Transaction> = emptyList(),
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val balance: Long = 0L,
    val totalBudgetLimit: Long = 0L,
    val totalBudgetUsed: Long = 0L,
    val totalBudgetRemaining: Long = 0L,
    val budgetUsedPercent: Int = 0,
    val budgetProgressFraction: Float = 0f,
    val categoryBudgetProgressList: List<CategoryBudgetProgress> = emptyList(),
    val filteredCategoryExpenseTotal: Long = 0L
) {
    val activeMonthYearLabel: String
        get() = "${monthNameFull(selectedMonth)} $selectedYear"

    val isRootDashboard: Boolean
        get() = currentRoute is DompetKuScreenRoute.Dashboard
}

class DompetKuViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DompetKuUiState())
    val uiState: StateFlow<DompetKuUiState> = _uiState.asStateFlow()

    private val navigationBackStack = ArrayDeque<DompetKuScreenRoute>()

    init {
        loadInitialDummyData()
    }

    private fun loadInitialDummyData() {
        val dummyTransactions = listOf(
            // November 2026 (matches the 8 reference screenshots)
            Transaction(
                id = "tx_nov_1",
                type = TransactionType.EXPENSE,
                title = "Makan siang warteg",
                amount = 18_000L,
                category = TransactionCategory.MAKANAN,
                day = 1,
                month = 11,
                year = 2026,
                notes = "Nasi ayam di kantin",
                receiptFileName = "kantn_02nov.jpg",
                hasSampleReceipt = true
            ),
            Transaction(
                id = "tx_nov_2",
                type = TransactionType.INCOME,
                title = "Kiriman orang tua",
                amount = 1_500_000L,
                category = TransactionCategory.UANG_BULANAN,
                day = 1,
                month = 11,
                year = 2026,
                notes = "Dari orang tua"
            ),
            Transaction(
                id = "tx_nov_3",
                type = TransactionType.EXPENSE,
                title = "Laundry kiloan",
                amount = 22_000L,
                category = TransactionCategory.LAUNDRY,
                day = 2,
                month = 11,
                year = 2026,
                notes = "Cuci setrika pakaian 4 kg",
                receiptFileName = "laundry_02nov.jpg",
                hasSampleReceipt = true
            ),
            Transaction(
                id = "tx_nov_4",
                type = TransactionType.EXPENSE,
                title = "Transportasi",
                amount = 12_000L,
                category = TransactionCategory.TRANSPORTASI,
                day = 3,
                month = 11,
                year = 2026,
                notes = "Ojek online ke kampus"
            ),
            Transaction(
                id = "tx_nov_5",
                type = TransactionType.EXPENSE,
                title = "Belanja sayur",
                amount = 32_000L,
                category = TransactionCategory.MAKANAN,
                day = 1,
                month = 11,
                year = 2026,
                notes = "Belanja sayur dan lauk masak",
                hasSampleReceipt = true
            ),
            Transaction(
                id = "tx_nov_6",
                type = TransactionType.EXPENSE,
                title = "Makan & camilan",
                amount = 70_000L,
                category = TransactionCategory.MAKANAN,
                day = 1,
                month = 11,
                year = 2026,
                notes = "Makan malam dan camilan belajar"
            ),
            Transaction(
                id = "tx_nov_7",
                type = TransactionType.EXPENSE,
                title = "Kebutuhan kamar kos",
                amount = 78_000L,
                category = TransactionCategory.KEBUTUHAN_KOS,
                day = 2,
                month = 11,
                year = 2026,
                notes = "Sabun, deterjen, dan listrik token"
            ),
            Transaction(
                id = "tx_nov_8",
                type = TransactionType.EXPENSE,
                title = "Ojek pulang kuliah",
                amount = 18_000L,
                category = TransactionCategory.TRANSPORTASI,
                day = 3,
                month = 11,
                year = 2026,
                notes = "Transportasi pulang sore"
            ),

            // Oktober 2026 (for testing month selector)
            Transaction(
                id = "tx_oct_1",
                type = TransactionType.INCOME,
                title = "Kiriman orang tua",
                amount = 1_400_000L,
                category = TransactionCategory.UANG_BULANAN,
                day = 1,
                month = 10,
                year = 2026,
                notes = "Uang saku Oktober"
            ),
            Transaction(
                id = "tx_oct_2",
                type = TransactionType.EXPENSE,
                title = "Makan siang prasmanan",
                amount = 145_000L,
                category = TransactionCategory.MAKANAN,
                day = 5,
                month = 10,
                year = 2026,
                notes = "Makan minggu pertama",
                hasSampleReceipt = true
            ),
            Transaction(
                id = "tx_oct_3",
                type = TransactionType.EXPENSE,
                title = "Bensin & ojek",
                amount = 65_000L,
                category = TransactionCategory.TRANSPORTASI,
                day = 10,
                month = 10,
                year = 2026,
                notes = "Transportasi kuliah"
            ),
            Transaction(
                id = "tx_oct_4",
                type = TransactionType.EXPENSE,
                title = "Nonton bioskop",
                amount = 50_000L,
                category = TransactionCategory.HIBURAN,
                day = 18,
                month = 10,
                year = 2026,
                notes = "Refreshing akhir pekan"
            )
        )

        val dummyBudgets = listOf(
            // November 2026 Budgets (Total = Rp1.200.000)
            MonthlyBudget(
                id = "b_nov_makanan",
                category = TransactionCategory.MAKANAN,
                budgetTitle = "Makanan",
                month = 11,
                year = 2026,
                limit = 600_000L
            ),
            MonthlyBudget(
                id = "b_nov_transport",
                category = TransactionCategory.TRANSPORTASI,
                budgetTitle = "Transportasi",
                month = 11,
                year = 2026,
                limit = 150_000L
            ),
            MonthlyBudget(
                id = "b_nov_kos",
                category = TransactionCategory.KEBUTUHAN_KOS,
                budgetTitle = "Kebutuhan kos",
                month = 11,
                year = 2026,
                limit = 300_000L
            ),
            MonthlyBudget(
                id = "b_nov_hiburan",
                category = TransactionCategory.HIBURAN,
                budgetTitle = "Hiburan",
                month = 11,
                year = 2026,
                limit = 150_000L
            ),

            // Oktober 2026 Budgets
            MonthlyBudget(
                id = "b_oct_makanan",
                category = TransactionCategory.MAKANAN,
                budgetTitle = "Makanan",
                month = 10,
                year = 2026,
                limit = 550_000L
            ),
            MonthlyBudget(
                id = "b_oct_transport",
                category = TransactionCategory.TRANSPORTASI,
                budgetTitle = "Transportasi",
                month = 10,
                year = 2026,
                limit = 150_000L
            ),
            MonthlyBudget(
                id = "b_oct_kos",
                category = TransactionCategory.KEBUTUHAN_KOS,
                budgetTitle = "Kebutuhan kos",
                month = 10,
                year = 2026,
                limit = 250_000L
            ),
            MonthlyBudget(
                id = "b_oct_hiburan",
                category = TransactionCategory.HIBURAN,
                budgetTitle = "Hiburan",
                month = 10,
                year = 2026,
                limit = 150_000L
            )
        )

        recalculateState(
            transactions = dummyTransactions,
            budgets = dummyBudgets,
            month = 11,
            year = 2026,
            filter = TransactionFilter.ALL,
            route = DompetKuScreenRoute.Dashboard
        )
    }

    // ------------------- NAVIGATION -------------------

    fun navigateTo(route: DompetKuScreenRoute) {
        val current = _uiState.value.currentRoute
        if (current != route) {
            navigationBackStack.addLast(current)
            _uiState.update { it.copy(currentRoute = route) }
        }
    }

    fun navigateBack(): Boolean {
        return if (navigationBackStack.isNotEmpty()) {
            val previous = navigationBackStack.removeLast()
            _uiState.update { it.copy(currentRoute = previous) }
            true
        } else if (_uiState.value.currentRoute !is DompetKuScreenRoute.Dashboard) {
            _uiState.update { it.copy(currentRoute = DompetKuScreenRoute.Dashboard) }
            true
        } else {
            false
        }
    }

    fun openDashboard() {
        navigationBackStack.clear()
        _uiState.update { it.copy(currentRoute = DompetKuScreenRoute.Dashboard) }
    }

    fun openTransactionDetail(transactionId: String) {
        navigateTo(DompetKuScreenRoute.Detail(transactionId))
    }

    fun openAddExpenseForm() {
        navigateTo(
            DompetKuScreenRoute.Form(
                isEdit = false,
                editTransactionId = null,
                initialType = TransactionType.EXPENSE
            )
        )
    }

    fun openAddIncomeForm() {
        navigateTo(
            DompetKuScreenRoute.Form(
                isEdit = false,
                editTransactionId = null,
                initialType = TransactionType.INCOME
            )
        )
    }

    fun openEditTransactionForm(transactionId: String) {
        val tx = getTransactionById(transactionId) ?: return
        navigateTo(
            DompetKuScreenRoute.Form(
                isEdit = true,
                editTransactionId = tx.id,
                initialType = tx.type
            )
        )
    }

    fun openMonthlyBudget() {
        navigateTo(DompetKuScreenRoute.MonthlyBudgetRoute)
    }

    fun openCategoryBudget(category: TransactionCategory = TransactionCategory.MAKANAN) {
        navigateTo(DompetKuScreenRoute.CategoryBudgetRoute(category))
    }

    // ------------------- QUERIES -------------------

    fun getTransactionById(id: String): Transaction? {
        return _uiState.value.allTransactions.find { it.id == id }
    }

    fun getCategoryUsedAmount(
        category: TransactionCategory,
        month: Int = _uiState.value.selectedMonth,
        year: Int = _uiState.value.selectedYear
    ): Long {
        val targetGroup = category.budgetGroupName.ifBlank { category.shortName }
        return _uiState.value.allTransactions
            .filter {
                it.month == month &&
                    it.year == year &&
                    it.type == TransactionType.EXPENSE &&
                    (it.category == category || it.category.budgetGroupName == targetGroup)
            }
            .sumOf { it.amount }
    }

    fun getCategoryBudgetLimit(
        category: TransactionCategory,
        month: Int = _uiState.value.selectedMonth,
        year: Int = _uiState.value.selectedYear
    ): Long {
        val targetGroup = category.budgetGroupName.ifBlank { category.shortName }
        val existing = _uiState.value.allBudgets.find {
            it.month == month &&
                it.year == year &&
                (it.category == category || it.budgetTitle.equals(targetGroup, ignoreCase = true))
        }
        return existing?.limit ?: 0L
    }

    // ------------------- MUTATIONS -------------------

    fun selectFilter(filter: TransactionFilter) {
        val state = _uiState.value
        recalculateState(
            transactions = state.allTransactions,
            budgets = state.allBudgets,
            month = state.selectedMonth,
            year = state.selectedYear,
            filter = filter,
            route = state.currentRoute
        )
    }

    fun selectMonthYear(month: Int, year: Int) {
        val state = _uiState.value
        // Ensure default budgets exist for the selected month if none exist yet
        val hasBudgetsForMonth = state.allBudgets.any { it.month == month && it.year == year }
        val updatedBudgets = if (hasBudgetsForMonth) {
            state.allBudgets
        } else {
            state.allBudgets + listOf(
                MonthlyBudget("b_${month}_${year}_makanan", TransactionCategory.MAKANAN, "Makanan", month, year, 600_000L),
                MonthlyBudget("b_${month}_${year}_transport", TransactionCategory.TRANSPORTASI, "Transportasi", month, year, 150_000L),
                MonthlyBudget("b_${month}_${year}_kos", TransactionCategory.KEBUTUHAN_KOS, "Kebutuhan kos", month, year, 300_000L),
                MonthlyBudget("b_${month}_${year}_hiburan", TransactionCategory.HIBURAN, "Hiburan", month, year, 150_000L)
            )
        }
        recalculateState(
            transactions = state.allTransactions,
            budgets = updatedBudgets,
            month = month,
            year = year,
            filter = state.selectedFilter,
            route = state.currentRoute
        )
    }

    fun addTransaction(
        type: TransactionType,
        title: String,
        amount: Long,
        category: TransactionCategory,
        day: Int,
        month: Int,
        year: Int,
        notes: String,
        receiptUri: Uri?,
        receiptFileName: String?
    ) {
        val resolvedTitle = title.ifBlank {
            notes.ifBlank { category.displayName }
        }
        val newTx = Transaction(
            id = "tx_${System.currentTimeMillis()}",
            type = type,
            title = resolvedTitle,
            amount = amount,
            category = category,
            day = day,
            month = month,
            year = year,
            notes = notes.ifBlank { resolvedTitle },
            receiptUri = receiptUri,
            receiptFileName = receiptFileName,
            hasSampleReceipt = receiptUri != null
        )
        val state = _uiState.value
        val updatedList = listOf(newTx) + state.allTransactions
        navigationBackStack.clear()
        recalculateState(
            transactions = updatedList,
            budgets = state.allBudgets,
            month = month,
            year = year,
            filter = state.selectedFilter,
            route = DompetKuScreenRoute.Dashboard
        )
    }

    fun addSplitBillExpense(
        splitBillId: String,
        title: String,
        amount: Long,
        date: String
    ) {
        if (amount <= 0L) return

        val state = _uiState.value
        val transactionId = "splitbill_$splitBillId"

        // Cegah transaksi Split Bill tercatat dua kali
        if (state.allTransactions.any { it.id == transactionId }) return

        val parsedDate = try {
            SimpleDateFormat(
                "dd MMMM yyyy",
                Locale("id", "ID")
            ).parse(date)
        } catch (e: Exception) {
            null
        }

        val calendar = java.util.Calendar.getInstance().apply {
            if (parsedDate != null) {
                time = parsedDate
            }
        }

        val newTransaction = Transaction(
            id = transactionId,
            type = TransactionType.EXPENSE,
            title = title,
            amount = amount,
            category = TransactionCategory.LAINNYA_EXPENSE,
            day = calendar.get(java.util.Calendar.DAY_OF_MONTH),
            month = calendar.get(java.util.Calendar.MONTH) + 1,
            year = calendar.get(java.util.Calendar.YEAR),
            notes = "Pengeluaran dari Split Bill"
        )

        recalculateState(
            transactions = listOf(newTransaction) + state.allTransactions,
            budgets = state.allBudgets,
            month = state.selectedMonth,
            year = state.selectedYear,
            filter = state.selectedFilter,
            route = state.currentRoute
        )
    }

    fun updateTransaction(
        transactionId: String,
        type: TransactionType,
        title: String,
        amount: Long,
        category: TransactionCategory,
        day: Int,
        month: Int,
        year: Int,
        notes: String,
        receiptUri: Uri?,
        receiptFileName: String?
    ) {
        val state = _uiState.value
        val updatedList = state.allTransactions.map { existing ->
            if (existing.id == transactionId) {
                val resolvedTitle = title.ifBlank {
                    notes.ifBlank { existing.title }
                }
                existing.copy(
                    type = type,
                    title = resolvedTitle,
                    amount = amount,
                    category = category,
                    day = day,
                    month = month,
                    year = year,
                    notes = notes.ifBlank { resolvedTitle },
                    receiptUri = receiptUri ?: existing.receiptUri,
                    receiptFileName = receiptFileName ?: existing.receiptFileName
                )
            } else {
                existing
            }
        }
        // Return to previous screen (Detail or Dashboard)
        val targetRoute = if (navigationBackStack.isNotEmpty()) {
            navigationBackStack.removeLast()
        } else {
            DompetKuScreenRoute.Detail(transactionId)
        }
        recalculateState(
            transactions = updatedList,
            budgets = state.allBudgets,
            month = month,
            year = year,
            filter = state.selectedFilter,
            route = targetRoute
        )
    }

    fun deleteTransaction(transactionId: String) {
        val state = _uiState.value
        val updatedList = state.allTransactions.filterNot { it.id == transactionId }
        navigationBackStack.clear()
        recalculateState(
            transactions = updatedList,
            budgets = state.allBudgets,
            month = state.selectedMonth,
            year = state.selectedYear,
            filter = state.selectedFilter,
            route = DompetKuScreenRoute.Dashboard
        )
    }

    fun saveCategoryBudget(category: TransactionCategory, newLimit: Long) {
        val state = _uiState.value
        val month = state.selectedMonth
        val year = state.selectedYear
        val targetGroupTitle = category.budgetGroupName.ifBlank { category.shortName }

        val existingIndex = state.allBudgets.indexOfFirst {
            it.month == month &&
                it.year == year &&
                (it.category == category || it.budgetTitle.equals(targetGroupTitle, ignoreCase = true))
        }

        val updatedBudgets = state.allBudgets.toMutableList()
        if (existingIndex >= 0) {
            val current = updatedBudgets[existingIndex]
            updatedBudgets[existingIndex] = current.copy(limit = newLimit)
        } else {
            updatedBudgets.add(
                MonthlyBudget(
                    id = "b_${month}_${year}_${category.name.lowercase()}",
                    category = category,
                    budgetTitle = targetGroupTitle,
                    month = month,
                    year = year,
                    limit = newLimit
                )
            )
        }

        val targetRoute = if (navigationBackStack.isNotEmpty()) {
            navigationBackStack.removeLast()
        } else {
            DompetKuScreenRoute.MonthlyBudgetRoute
        }

        recalculateState(
            transactions = state.allTransactions,
            budgets = updatedBudgets,
            month = month,
            year = year,
            filter = state.selectedFilter,
            route = targetRoute
        )
    }

    private fun recalculateState(
        transactions: List<Transaction>,
        budgets: List<MonthlyBudget>,
        month: Int,
        year: Int,
        filter: TransactionFilter,
        route: DompetKuScreenRoute
    ) {
        val monthTx = transactions.filter { it.month == month && it.year == year }

        val filteredTx = when (filter) {
            TransactionFilter.ALL -> monthTx
            TransactionFilter.FOOD -> monthTx.filter { it.category == TransactionCategory.MAKANAN }
            TransactionFilter.TRANSPORT -> monthTx.filter { it.category == TransactionCategory.TRANSPORTASI }
            TransactionFilter.OTHER -> monthTx.filter {
                it.category != TransactionCategory.MAKANAN &&
                    it.category != TransactionCategory.TRANSPORTASI
            }
        }

        val totalInc = monthTx
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }

        val totalExp = monthTx
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }

        val balance = totalInc - totalExp

        val monthBudgets = budgets.filter { it.month == month && it.year == year }
        val categoryProgressList = monthBudgets.map { b ->
            val used = monthTx
                .filter { tx ->
                    tx.type == TransactionType.EXPENSE &&
                        (tx.category == b.category ||
                            tx.category.budgetGroupName.equals(b.budgetTitle, ignoreCase = true))
                }
                .sumOf { it.amount }
            CategoryBudgetProgress.calculate(b, used)
        }

        val totalBudgetLimit = monthBudgets.sumOf { it.limit }
        val totalBudgetUsed = totalExp
        val totalBudgetRemaining = (totalBudgetLimit - totalBudgetUsed).coerceAtLeast(0L)
        val budgetFraction = if (totalBudgetLimit > 0L) {
            (totalBudgetUsed.toFloat() / totalBudgetLimit.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val budgetPercent = if (totalBudgetLimit > 0L) {
            ((totalBudgetUsed.toDouble() / totalBudgetLimit.toDouble()) * 100.0).roundToInt()
        } else {
            0
        }

        val filteredExpenseTotal = filteredTx
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }

        _uiState.update {
            it.copy(
                currentRoute = route,
                selectedMonth = month,
                selectedYear = year,
                selectedFilter = filter,
                allTransactions = transactions,
                allBudgets = budgets,
                monthTransactions = monthTx,
                filteredTransactions = filteredTx,
                totalIncome = totalInc,
                totalExpense = totalExp,
                balance = balance,
                totalBudgetLimit = totalBudgetLimit,
                totalBudgetUsed = totalBudgetUsed,
                totalBudgetRemaining = totalBudgetRemaining,
                budgetUsedPercent = budgetPercent,
                budgetProgressFraction = budgetFraction,
                categoryBudgetProgressList = categoryProgressList,
                filteredCategoryExpenseTotal = filteredExpenseTotal
            )
        }
    }
}
