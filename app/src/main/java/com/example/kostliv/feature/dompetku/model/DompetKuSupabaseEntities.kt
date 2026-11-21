package com.example.kostliv.feature.dompetku.model

import android.net.Uri
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.Calendar
import java.util.Locale

@Serializable
data class TransactionEntity(
    val id: String,
    @SerialName("user_id")
    val userId: String? = null,
    val title: String,
    val amount: Double,
    val type: String,
    val category: String,
    @SerialName("transaction_date")
    val transactionDate: String,
    val description: String? = null
)

@Serializable
data class BudgetEntity(
    val id: String,
    @SerialName("user_id")
    val userId: String? = null,
    val name: String,
    val amount: Double,
    @SerialName("period_start")
    val periodStart: String = "",
    @SerialName("period_end")
    val periodEnd: String? = null
)

fun Transaction.toEntity(userId: String?, typeValue: String? = null): TransactionEntity {
    val formattedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    val resolvedType = typeValue ?: when (type) {
        TransactionType.EXPENSE -> "expense"
        TransactionType.INCOME -> "income"
    }
    return TransactionEntity(
        id = id,
        userId = userId,
        title = title,
        amount = amount.toDouble(),
        type = resolvedType,
        category = category.displayName,
        transactionDate = formattedDate,
        description = notes
    )
}

fun TransactionEntity.toDomain(
    receiptUri: Uri? = null,
    receiptFileName: String? = null
): Transaction {
    val parsedType = when (type.trim().lowercase()) {
        "income", "pemasukan" -> TransactionType.INCOME
        else -> TransactionType.EXPENSE
    }

    val parsedCategory = parseTransactionCategory(category, parsedType)

    val cal = Calendar.getInstance()
    val datePart = transactionDate.trim().substringBefore("T")
    val parts = datePart.split("-")
    val parsedYear = parts.getOrNull(0)?.toIntOrNull() ?: cal.get(Calendar.YEAR)
    val parsedMonth = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12) ?: (cal.get(Calendar.MONTH) + 1)
    val parsedDay = parts.getOrNull(2)?.take(2)?.toIntOrNull()?.coerceIn(1, 31) ?: cal.get(Calendar.DAY_OF_MONTH)

    return Transaction(
        id = id,
        type = parsedType,
        title = title,
        amount = amount.toLong(),
        category = parsedCategory,
        day = parsedDay,
        month = parsedMonth,
        year = parsedYear,
        notes = description.orEmpty(),
        receiptUri = receiptUri,
        receiptFileName = receiptFileName,
        hasSampleReceipt = receiptUri != null
    )
}

fun MonthlyBudget.toEntity(userId: String?): BudgetEntity {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val startStr = String.format(Locale.US, "%04d-%02d-01", year, month)
    val endStr = String.format(Locale.US, "%04d-%02d-%02d", year, month, maxDay)
    return BudgetEntity(
        id = id,
        userId = userId,
        name = budgetTitle.ifBlank { category.budgetGroupName.ifBlank { category.shortName } },
        amount = limit.toDouble(),
        periodStart = startStr,
        periodEnd = endStr
    )
}

fun BudgetEntity.toDomain(fallbackMonth: Int, fallbackYear: Int): MonthlyBudget {
    val category = parseBudgetCategory(name)
    val groupTitle = category.budgetGroupName.ifBlank { category.shortName }
    val parts = periodStart.trim().substringBefore("T").split("-")
    val parsedYear = parts.getOrNull(0)?.toIntOrNull() ?: fallbackYear
    val parsedMonth = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12) ?: fallbackMonth
    return MonthlyBudget(
        id = id,
        category = category,
        budgetTitle = groupTitle,
        month = parsedMonth,
        year = parsedYear,
        limit = amount.toLong()
    )
}

fun parseTransactionCategory(raw: String, type: TransactionType): TransactionCategory {
    val cleaned = raw.trim()
    val candidates = if (type == TransactionType.INCOME) {
        TransactionCategory.incomeCategories()
    } else {
        TransactionCategory.expenseCategories()
    }

    return candidates.firstOrNull {
        it.name.equals(cleaned, ignoreCase = true) ||
            it.displayName.equals(cleaned, ignoreCase = true) ||
            it.shortName.equals(cleaned, ignoreCase = true) ||
            (it.budgetGroupName.isNotBlank() && it.budgetGroupName.equals(cleaned, ignoreCase = true))
    } ?: TransactionCategory.entries.firstOrNull {
        it.name.equals(cleaned, ignoreCase = true) ||
            it.displayName.equals(cleaned, ignoreCase = true) ||
            it.shortName.equals(cleaned, ignoreCase = true)
    } ?: if (type == TransactionType.INCOME) {
        TransactionCategory.LAINNYA_INCOME
    } else {
        TransactionCategory.LAINNYA_EXPENSE
    }
}

fun parseBudgetCategory(raw: String): TransactionCategory {
    val cleaned = raw.trim()
    return TransactionCategory.budgetableCategories().firstOrNull {
        it.name.equals(cleaned, ignoreCase = true) ||
            it.displayName.equals(cleaned, ignoreCase = true) ||
            it.shortName.equals(cleaned, ignoreCase = true) ||
            it.budgetGroupName.equals(cleaned, ignoreCase = true)
    } ?: TransactionCategory.LAINNYA_EXPENSE
}
