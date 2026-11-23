package com.example.kostliv.feature.dompetku.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kostliv.data.ActionType
import com.example.kostliv.data.ActivityNotificationManager
import com.example.kostliv.data.NotificationCategory
import com.example.kostliv.data.remote.SupabaseClient
import com.example.kostliv.feature.dompetku.model.BudgetEntity
import com.example.kostliv.feature.dompetku.model.CategoryBudgetProgress
import com.example.kostliv.feature.dompetku.model.MonthlyBudget
import com.example.kostliv.feature.dompetku.model.Transaction
import com.example.kostliv.feature.dompetku.model.TransactionCategory
import com.example.kostliv.feature.dompetku.model.TransactionEntity
import com.example.kostliv.feature.dompetku.model.TransactionFilter
import com.example.kostliv.feature.dompetku.model.TransactionType
import com.example.kostliv.feature.dompetku.model.monthNameFull
import com.example.kostliv.feature.dompetku.model.toDomain
import com.example.kostliv.feature.dompetku.model.toEntity
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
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
    val selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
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
    val filteredCategoryExpenseTotal: Long = 0L,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val activeMonthYearLabel: String
        get() = "${monthNameFull(selectedMonth)} $selectedYear"

    val isRootDashboard: Boolean
        get() = currentRoute is DompetKuScreenRoute.Dashboard
}

class DompetKuViewModel @JvmOverloads constructor(
    private val enableRemoteSync: Boolean = true
) : ViewModel() {

    private val supabase by lazy { SupabaseClient.client }

    private val _uiState = MutableStateFlow(DompetKuUiState())
    val uiState: StateFlow<DompetKuUiState> = _uiState.asStateFlow()

    private val navigationBackStack = ArrayDeque<DompetKuScreenRoute>()

    // Menyimpan URI struk lokal selama sesi berjalan agar gambar struk tidak hilang saat refresh dari Supabase
    private val localReceiptCache = mutableMapOf<String, Pair<Uri?, String?>>()
    private var lastLoadedUserId: String? = null

    init {
        if (enableRemoteSync) {
            observeAuthAndLoadData()
        }
    }

    private fun observeAuthAndLoadData() {
        viewModelScope.launch {
            try {
                supabase.auth.sessionStatus.collect { status ->
                    when (status) {
                        is SessionStatus.Authenticated -> {
                            val currentUserId = supabase.auth.currentUserOrNull()?.id
                            if (currentUserId != null && currentUserId != lastLoadedUserId) {
                                lastLoadedUserId = currentUserId
                                fetchDompetKuData()
                            } else if (currentUserId != null) {
                                fetchDompetKuData()
                            }
                        }
                        is SessionStatus.NotAuthenticated -> {
                            lastLoadedUserId = null
                            clearData()
                        }
                        else -> Unit
                    }
                }
            } catch (_: Exception) {
                fetchDompetKuData()
            }
        }
    }

    // ------------------- SUPABASE READ & CLEAR -------------------

    fun fetchDompetKuData() {
        if (!enableRemoteSync) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val userId = supabase.auth.currentUserOrNull()?.id
                if (userId == null) {
                    clearData()
                    return@launch
                }
                lastLoadedUserId = userId

                val txEntities = try {
                    supabase.from("transactions").select {
                        filter {
                            eq("user_id", userId)
                        }
                    }.decodeList<TransactionEntity>()
                } catch (e: Exception) {
                    _uiState.update { it.copy(errorMessage = "Gagal memuat transaksi: ${e.message}") }
                    emptyList()
                }

                val budgetEntities = try {
                    supabase.from("budgets").select {
                        filter {
                            eq("user_id", userId)
                        }
                    }.decodeList<BudgetEntity>()
                } catch (e: Exception) {
                    _uiState.update { it.copy(errorMessage = "Gagal memuat anggaran: ${e.message}") }
                    emptyList()
                }

                val state = _uiState.value
                val mappedTransactions = txEntities.map { entity ->
                    val cachedReceipt = localReceiptCache[entity.id]
                    entity.toDomain(
                        receiptUri = cachedReceipt?.first,
                        receiptFileName = cachedReceipt?.second
                    )
                }.sortedWith(
                    compareByDescending<Transaction> { it.year }
                        .thenByDescending { it.month }
                        .thenByDescending { it.day }
                )

                // Deduplikasi budget berdasarkan bulan, tahun, dan kategori
                val mappedBudgets = budgetEntities
                    .map { it.toDomain(fallbackMonth = state.selectedMonth, fallbackYear = state.selectedYear) }
                    .distinctBy { "${it.year}-${it.month}-${it.budgetTitle.lowercase(Locale.ROOT)}" }

                recalculateState(
                    transactions = mappedTransactions,
                    budgets = mappedBudgets,
                    month = state.selectedMonth,
                    year = state.selectedYear,
                    filter = state.selectedFilter,
                    route = state.currentRoute,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Gagal memuat data DompetKu: ${e.message}"
                    )
                }
            }
        }
    }

    fun clearData() {
        localReceiptCache.clear()
        navigationBackStack.clear()
        val now = Calendar.getInstance()
        _uiState.value = DompetKuUiState(
            selectedMonth = now.get(Calendar.MONTH) + 1,
            selectedYear = now.get(Calendar.YEAR)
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

    fun openDashboard() {
        navigationBackStack.clear()
        _uiState.update { it.copy(currentRoute = DompetKuScreenRoute.Dashboard) }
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

    fun syncCurrentRoute(route: DompetKuScreenRoute) {
        if (_uiState.value.currentRoute != route) {
            _uiState.update { it.copy(currentRoute = route) }
        }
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
                    (it.category == category || it.category.budgetGroupName.equals(targetGroup, ignoreCase = true))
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

    // ------------------- MUTATIONS (CRUD) -------------------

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
        recalculateState(
            transactions = state.allTransactions,
            budgets = state.allBudgets,
            month = month,
            year = year,
            filter = state.selectedFilter,
            route = state.currentRoute
        )
    }

    // CREATE Transaction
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
        val newId = UUID.randomUUID().toString()
        if (receiptUri != null || !receiptFileName.isNullOrBlank()) {
            localReceiptCache[newId] = Pair(receiptUri, receiptFileName)
        }

        val newTx = Transaction(
            id = newId,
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

        ActivityNotificationManager.addNotification(
            title = if (type == TransactionType.EXPENSE) "Pengeluaran Ditambahkan" else "Pemasukan Ditambahkan",
            message = "Menambahkan ${resolvedTitle} (${category.displayName}) Rp $amount",
            category = NotificationCategory.FINANCE,
            actionType = ActionType.ADD
        )

        val state = _uiState.value
        val updatedList = listOf(newTx) + state.allTransactions
        val updatedBudgets = state.allBudgets.map { it.copy(month = month, year = year) }
        navigationBackStack.clear()
        recalculateState(
            transactions = updatedList,
            budgets = updatedBudgets,
            month = month,
            year = year,
            filter = state.selectedFilter,
            route = DompetKuScreenRoute.Dashboard
        )

        if (enableRemoteSync) {
            viewModelScope.launch {
                upsertTransactionToSupabase(newTx)
            }
        }
    }

    // CREATE Transaction from Split Bill
    fun addSplitBillExpense(
        splitBillId: String,
        title: String,
        amount: Long,
        date: String
    ) {
        if (amount <= 0L) return

        val state = _uiState.value
        // Gunakan UUID deterministik agar valid untuk kolom UUID di PostgreSQL dan tidak pernah tercatat dua kali
        val transactionId = UUID.nameUUIDFromBytes("splitbill_$splitBillId".toByteArray()).toString()

        if (state.allTransactions.any { it.id == transactionId }) return

        val parsedDate = try {
            SimpleDateFormat(
                "dd MMMM yyyy",
                Locale.forLanguageTag("id-ID")
            ).parse(date)
        } catch (_: Exception) {
            null
        }

        val calendar = Calendar.getInstance().apply {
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
            day = calendar.get(Calendar.DAY_OF_MONTH),
            month = calendar.get(Calendar.MONTH) + 1,
            year = calendar.get(Calendar.YEAR),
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

        if (enableRemoteSync) {
            viewModelScope.launch {
                upsertTransactionToSupabase(newTransaction)
            }
        }
    }

    // UPDATE Transaction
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
        var updatedTransaction: Transaction? = null

        val updatedList = state.allTransactions.map { existing ->
            if (existing.id == transactionId) {
                val resolvedTitle = title.ifBlank {
                    notes.ifBlank { existing.title }
                }
                ActivityNotificationManager.addNotification(
                    title = "Transaksi Diubah",
                    message = "Mengubah transaksi '${resolvedTitle}' Rp $amount",
                    category = NotificationCategory.FINANCE,
                    actionType = ActionType.EDIT
                )
                val finalUri = receiptUri ?: existing.receiptUri
                val finalFileName = receiptFileName ?: existing.receiptFileName
                if (finalUri != null || !finalFileName.isNullOrBlank()) {
                    localReceiptCache[transactionId] = Pair(finalUri, finalFileName)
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
                    receiptUri = finalUri,
                    receiptFileName = finalFileName,
                    hasSampleReceipt = finalUri != null
                ).also { updatedTransaction = it }
            } else {
                existing
            }
        }

        val targetRoute = if (navigationBackStack.isNotEmpty()) {
            navigationBackStack.removeLast()
        } else {
            DompetKuScreenRoute.Detail(transactionId)
        }

        val updatedBudgets = state.allBudgets.map { it.copy(month = month, year = year) }
        recalculateState(
            transactions = updatedList,
            budgets = updatedBudgets,
            month = month,
            year = year,
            filter = state.selectedFilter,
            route = targetRoute
        )

        val txToSync = updatedTransaction
        if (enableRemoteSync && txToSync != null) {
            viewModelScope.launch {
                upsertTransactionToSupabase(txToSync)
            }
        }
    }

    // DELETE Transaction
    fun deleteTransaction(transactionId: String) {
        val state = _uiState.value
        val deletedTx = state.allTransactions.firstOrNull { it.id == transactionId }
        val txName = deletedTx?.title ?: "Transaksi"
        ActivityNotificationManager.addNotification(
            title = "Transaksi Dihapus",
            message = "Menghapus ${txName}",
            category = NotificationCategory.FINANCE,
            actionType = ActionType.DELETE
        )
        localReceiptCache.remove(transactionId)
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

        if (enableRemoteSync) {
            viewModelScope.launch {
                try {
                    val userId = supabase.auth.currentUserOrNull()?.id
                    supabase.from("transactions").delete {
                        filter {
                            eq("id", transactionId)
                            if (userId != null) {
                                eq("user_id", userId)
                            }
                        }
                    }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(errorMessage = "Gagal menghapus transaksi di Supabase: ${e.message}")
                    }
                }
            }
        }
    }

    // CREATE / UPDATE Category Budget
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
        val savedBudget: MonthlyBudget

        if (existingIndex >= 0) {
            val current = updatedBudgets[existingIndex]
            val validId = ensureValidUuid(current.id)
            savedBudget = current.copy(
                id = validId,
                category = category,
                budgetTitle = targetGroupTitle,
                month = month,
                year = year,
                limit = newLimit
            )
            updatedBudgets[existingIndex] = savedBudget
        } else {
            savedBudget = MonthlyBudget(
                id = UUID.randomUUID().toString(),
                category = category,
                budgetTitle = targetGroupTitle,
                month = month,
                year = year,
                limit = newLimit
            )
            updatedBudgets.add(savedBudget)
        }

        val targetRoute = if (navigationBackStack.isNotEmpty()) {
            navigationBackStack.removeLast()
        } else {
            DompetKuScreenRoute.MonthlyBudgetRoute
        }

        _uiState.update { it.copy(errorMessage = null) }

        recalculateState(
            transactions = state.allTransactions,
            budgets = updatedBudgets,
            month = month,
            year = year,
            filter = state.selectedFilter,
            route = targetRoute
        )

        if (enableRemoteSync) {
            viewModelScope.launch {
                try {
                    val userId = supabase.auth.currentUserOrNull()?.id ?: return@launch
                    val entity = savedBudget.toEntity(userId)
                    if (existingIndex >= 0) {
                        try {
                            supabase.from("budgets").update({
                                set("name", entity.name)
                                set("amount", entity.amount)
                                set("period_start", entity.periodStart)
                                set("period_end", entity.periodEnd)
                            }) {
                                filter {
                                    eq("id", entity.id)
                                    eq("user_id", userId)
                                }
                            }
                        } catch (_: Exception) {
                            supabase.from("budgets").upsert(entity)
                        }
                    } else {
                        try {
                            supabase.from("budgets").insert(entity)
                        } catch (_: Exception) {
                            supabase.from("budgets").upsert(entity)
                        }
                    }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(errorMessage = "Gagal menyimpan anggaran ke Supabase: ${e.message}")
                    }
                }
            }
        }
    }

    // DELETE Category Budget
    fun deleteCategoryBudget(category: TransactionCategory) {
        val state = _uiState.value
        val month = state.selectedMonth
        val year = state.selectedYear
        val targetGroupTitle = category.budgetGroupName.ifBlank { category.shortName }
        val existing = state.allBudgets.find {
            it.month == month &&
                it.year == year &&
                (it.category == category || it.budgetTitle.equals(targetGroupTitle, ignoreCase = true))
        } ?: return

        val updatedBudgets = state.allBudgets.filterNot { it.id == existing.id }
        val targetRoute = if (navigationBackStack.isNotEmpty()) {
            navigationBackStack.removeLast()
        } else {
            DompetKuScreenRoute.MonthlyBudgetRoute
        }

        recalculateState(
            transactions = state.allTransactions,
            budgets = updatedBudgets,
            month = state.selectedMonth,
            year = state.selectedYear,
            filter = state.selectedFilter,
            route = targetRoute
        )

        if (enableRemoteSync) {
            viewModelScope.launch {
                try {
                    val userId = supabase.auth.currentUserOrNull()?.id
                    supabase.from("budgets").delete {
                        filter {
                            eq("id", existing.id)
                            if (userId != null) {
                                eq("user_id", userId)
                            }
                        }
                    }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(errorMessage = "Gagal menghapus anggaran di Supabase: ${e.message}")
                    }
                }
            }
        }
    }

    // ------------------- SUPABASE HELPERS -------------------

    private suspend fun upsertTransactionToSupabase(tx: Transaction) {
        try {
            val userId = supabase.auth.currentUserOrNull()?.id ?: return
            val validTx = tx.copy(id = ensureValidUuid(tx.id))
            val typeCandidates = listOf(
                if (tx.type == TransactionType.EXPENSE) "expense" else "income",
                tx.type.name,
                tx.type.label.lowercase(Locale.ROOT)
            )
            var lastError: Exception? = null
            for (candidateType in typeCandidates) {
                try {
                    val entity = validTx.toEntity(userId = userId, typeValue = candidateType)
                    supabase.from("transactions").upsert(entity)
                    lastError = null
                    break
                } catch (e: Exception) {
                    lastError = e
                    val msg = e.message?.lowercase(Locale.ROOT).orEmpty()
                    if (!msg.contains("check") && !msg.contains("23514")) {
                        break
                    }
                }
            }
            if (lastError != null) {
                _uiState.update {
                    it.copy(errorMessage = "Gagal menyimpan transaksi ke Supabase: ${lastError.message}")
                }
            }
        } catch (e: Exception) {
            _uiState.update {
                it.copy(errorMessage = "Gagal menyimpan transaksi ke Supabase: ${e.message}")
            }
        }
    }

    private fun ensureValidUuid(rawId: String): String {
        return try {
            UUID.fromString(rawId).toString()
        } catch (_: Exception) {
            UUID.nameUUIDFromBytes(rawId.toByteArray()).toString()
        }
    }

    private fun recalculateState(
        transactions: List<Transaction>,
        budgets: List<MonthlyBudget>,
        month: Int,
        year: Int,
        filter: TransactionFilter,
        route: DompetKuScreenRoute,
        isLoading: Boolean = _uiState.value.isLoading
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
        val totalBudgetRemaining = if (totalBudgetLimit > 0L) {
            (totalBudgetLimit - totalExp).coerceAtLeast(0L)
        } else {
            balance.coerceAtLeast(0L)
        }
        val budgetFraction = if (totalBudgetLimit > 0L) {
            (totalExp.toFloat() / totalBudgetLimit.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val budgetPercent = if (totalBudgetLimit > 0L) {
            ((totalExp.toDouble() / totalBudgetLimit.toDouble()) * 100.0).roundToInt()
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
                totalBudgetUsed = totalExp,
                totalBudgetRemaining = totalBudgetRemaining,
                budgetUsedPercent = budgetPercent,
                budgetProgressFraction = budgetFraction,
                categoryBudgetProgressList = categoryProgressList,
                filteredCategoryExpenseTotal = filteredExpenseTotal,
                isLoading = isLoading
            )
        }
    }
}
