package com.example.kostliv.feature.dompetku.model

import kotlin.math.roundToInt

data class MonthlyBudget(
    val id: String,
    val category: TransactionCategory,
    val budgetTitle: String,
    val month: Int,
    val year: Int,
    val limit: Long
)

data class CategoryBudgetProgress(
    val budget: MonthlyBudget,
    val usedAmount: Long,
    val remainingAmount: Long,
    val progressFraction: Float,
    val usedPercent: Int
) {
    companion object {
        fun calculate(budget: MonthlyBudget, usedAmount: Long): CategoryBudgetProgress {
            val remaining = (budget.limit - usedAmount).coerceAtLeast(0L)
            val fraction = if (budget.limit > 0L) {
                (usedAmount.toFloat() / budget.limit.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            val percent = if (budget.limit > 0L) {
                ((usedAmount.toDouble() / budget.limit.toDouble()) * 100.0).roundToInt()
            } else {
                0
            }
            return CategoryBudgetProgress(
                budget = budget,
                usedAmount = usedAmount,
                remainingAmount = remaining,
                progressFraction = fraction,
                usedPercent = percent
            )
        }
    }
}
