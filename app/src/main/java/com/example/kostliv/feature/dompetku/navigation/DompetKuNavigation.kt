package com.example.kostliv.feature.dompetku.navigation

import android.net.Uri
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kostliv.feature.dompetku.model.TransactionCategory
import com.example.kostliv.feature.dompetku.model.TransactionType
import com.example.kostliv.feature.dompetku.screens.CategoryBudgetScreen
import com.example.kostliv.feature.dompetku.screens.DompetKuScreen
import com.example.kostliv.feature.dompetku.screens.MonthlyBudgetScreen
import com.example.kostliv.feature.dompetku.screens.TransactionDetailScreen
import com.example.kostliv.feature.dompetku.screens.TransactionFormScreen
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuScreenRoute
import com.example.kostliv.feature.dompetku.viewmodel.DompetKuViewModel

private object DompetKuNavRoutes {
    const val DASHBOARD = "dompetku_dashboard"
    const val DETAIL = "dompetku_detail/{transactionId}"
    const val FORM = "dompetku_form?isEdit={isEdit}&transactionId={transactionId}&type={type}"
    const val MONTHLY_BUDGET = "dompetku_monthly_budget"
    const val CATEGORY_BUDGET = "dompetku_category_budget/{categoryName}"

    fun detail(transactionId: String): String = "dompetku_detail/${Uri.encode(transactionId)}"

    fun form(
        isEdit: Boolean = false,
        transactionId: String? = null,
        type: TransactionType = TransactionType.EXPENSE
    ): String {
        val txPart = if (transactionId != null) Uri.encode(transactionId) else ""
        return "dompetku_form?isEdit=$isEdit&transactionId=$txPart&type=${type.name}"
    }

    fun categoryBudget(category: TransactionCategory): String =
        "dompetku_category_budget/${category.name}"
}

@Composable
fun DompetKuNavigation(
    viewModel: DompetKuViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()

    val initialDestination = remember {
        when (val initial = uiState.currentRoute) {
            is DompetKuScreenRoute.Form -> DompetKuNavRoutes.form(
                isEdit = initial.isEdit,
                transactionId = initial.editTransactionId,
                type = initial.initialType
            )
            else -> DompetKuNavRoutes.DASHBOARD
        }
    }

    val navigateToDashboard: () -> Unit = {
        viewModel.openDashboard()
        val popped = navController.popBackStack(DompetKuNavRoutes.DASHBOARD, inclusive = false)
        if (!popped) {
            navController.navigate(DompetKuNavRoutes.DASHBOARD) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    // Sinkronkan route aktif NavController ke ViewModel (agar isRootDashboard di AppNavigation akurat)
    LaunchedEffect(currentBackStackEntry) {
        val destinationRoute = currentBackStackEntry?.destination?.route ?: return@LaunchedEffect
        val args = currentBackStackEntry?.arguments
        val mappedRoute = when {
            destinationRoute == DompetKuNavRoutes.DASHBOARD -> DompetKuScreenRoute.Dashboard
            destinationRoute.startsWith("dompetku_detail/") -> {
                val txId = args?.getString("transactionId").orEmpty()
                DompetKuScreenRoute.Detail(txId)
            }
            destinationRoute.startsWith("dompetku_form") -> {
                val isEdit = args?.getBoolean("isEdit") ?: false
                val txId = args?.getString("transactionId")?.takeIf { it.isNotBlank() }
                val typeName = args?.getString("type") ?: TransactionType.EXPENSE.name
                val type = runCatching { TransactionType.valueOf(typeName) }
                    .getOrDefault(TransactionType.EXPENSE)
                DompetKuScreenRoute.Form(isEdit = isEdit, editTransactionId = txId, initialType = type)
            }
            destinationRoute == DompetKuNavRoutes.MONTHLY_BUDGET -> DompetKuScreenRoute.MonthlyBudgetRoute
            destinationRoute.startsWith("dompetku_category_budget/") -> {
                val catName = args?.getString("categoryName") ?: TransactionCategory.MAKANAN.name
                val category = runCatching { TransactionCategory.valueOf(catName) }
                    .getOrDefault(TransactionCategory.MAKANAN)
                DompetKuScreenRoute.CategoryBudgetRoute(category)
            }
            else -> DompetKuScreenRoute.Dashboard
        }
        viewModel.syncCurrentRoute(mappedRoute)
    }

    // Tangani navigasi yang dipicu dari luar (misal tombol '+' di DynamicBottomBar / tab finance)
    LaunchedEffect(uiState.currentRoute) {
        val currentNavRoute = navController.currentBackStackEntry?.destination?.route
        when (val target = uiState.currentRoute) {
            is DompetKuScreenRoute.Dashboard -> {
                if (currentNavRoute != null && currentNavRoute != DompetKuNavRoutes.DASHBOARD) {
                    val popped = navController.popBackStack(DompetKuNavRoutes.DASHBOARD, inclusive = false)
                    if (!popped) {
                        navController.navigate(DompetKuNavRoutes.DASHBOARD) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            }
            is DompetKuScreenRoute.Form -> {
                if (currentNavRoute == null || !currentNavRoute.startsWith("dompetku_form")) {
                    navController.navigate(
                        DompetKuNavRoutes.form(
                            isEdit = target.isEdit,
                            transactionId = target.editTransactionId,
                            type = target.initialType
                        )
                    ) {
                        launchSingleTop = true
                    }
                }
            }
            else -> Unit
        }
    }

    NavHost(
        navController = navController,
        startDestination = initialDestination,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
        modifier = modifier
    ) {
        composable(DompetKuNavRoutes.DASHBOARD) {
            DompetKuScreen(
                uiState = uiState,
                onSelectFilter = viewModel::selectFilter,
                onSelectMonthYear = viewModel::selectMonthYear,
                onTransactionClick = { txId ->
                    navController.navigate(DompetKuNavRoutes.detail(txId))
                },
                onOpenMonthlyBudget = {
                    navController.navigate(DompetKuNavRoutes.MONTHLY_BUDGET)
                },
                onOpenAddExpense = {
                    navController.navigate(
                        DompetKuNavRoutes.form(isEdit = false, type = TransactionType.EXPENSE)
                    )
                },
                onOpenAddIncome = {
                    navController.navigate(
                        DompetKuNavRoutes.form(isEdit = false, type = TransactionType.INCOME)
                    )
                }
            )
        }

        composable(
            route = DompetKuNavRoutes.DETAIL,
            arguments = listOf(
                navArgument("transactionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val txId = backStackEntry.arguments?.getString("transactionId").orEmpty()
            val transaction = viewModel.getTransactionById(txId)
            TransactionDetailScreen(
                transaction = transaction,
                onBackClick = { navController.popBackStack() },
                onEditClick = { id ->
                    val txType = viewModel.getTransactionById(id)?.type ?: TransactionType.EXPENSE
                    navController.navigate(
                        DompetKuNavRoutes.form(isEdit = true, transactionId = id, type = txType)
                    )
                },
                onDeleteConfirm = { id ->
                    viewModel.deleteTransaction(id)
                    navController.popBackStack(DompetKuNavRoutes.DASHBOARD, inclusive = false)
                }
            )
        }

        composable(
            route = DompetKuNavRoutes.FORM,
            arguments = listOf(
                navArgument("isEdit") {
                    type = NavType.BoolType
                    defaultValue = false
                },
                navArgument("transactionId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("type") {
                    type = NavType.StringType
                    defaultValue = TransactionType.EXPENSE.name
                }
            )
        ) { backStackEntry ->
            val args = backStackEntry.arguments
            val isEdit = args?.getBoolean("isEdit") ?: false
            val editTxId = args?.getString("transactionId")?.takeIf { it.isNotBlank() }
            val typeName = args?.getString("type") ?: TransactionType.EXPENSE.name
            val initialType = runCatching { TransactionType.valueOf(typeName) }
                .getOrDefault(TransactionType.EXPENSE)
            val existingTx = editTxId?.let { viewModel.getTransactionById(it) }

            TransactionFormScreen(
                isEdit = isEdit,
                existingTransaction = existingTx,
                initialType = initialType,
                defaultMonth = uiState.selectedMonth,
                defaultYear = uiState.selectedYear,
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navigateToDashboard()
                    }
                },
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
                    navigateToDashboard()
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
                    navController.popBackStack()
                }
            )
        }

        composable(DompetKuNavRoutes.MONTHLY_BUDGET) {
            MonthlyBudgetScreen(
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onSelectMonthYear = viewModel::selectMonthYear,
                onOpenCategoryBudget = { category ->
                    navController.navigate(DompetKuNavRoutes.categoryBudget(category))
                },
                onSaveBudgetConfirm = {
                    navController.popBackStack(DompetKuNavRoutes.DASHBOARD, inclusive = false)
                }
            )
        }

        composable(
            route = DompetKuNavRoutes.CATEGORY_BUDGET,
            arguments = listOf(
                navArgument("categoryName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val catName = backStackEntry.arguments?.getString("categoryName")
                ?: TransactionCategory.MAKANAN.name
            val initialCategory = runCatching { TransactionCategory.valueOf(catName) }
                .getOrDefault(TransactionCategory.MAKANAN)

            CategoryBudgetScreen(
                initialCategory = initialCategory,
                getCategoryLimit = { category -> viewModel.getCategoryBudgetLimit(category) },
                getCategoryUsed = { category -> viewModel.getCategoryUsedAmount(category) },
                onBackClick = { navController.popBackStack() },
                onSaveBudget = { category, limit ->
                    viewModel.saveCategoryBudget(category, limit)
                    navController.popBackStack()
                },
                onDeleteBudget = { category ->
                    viewModel.deleteCategoryBudget(category)
                    navController.popBackStack()
                }
            )
        }
    }
}
