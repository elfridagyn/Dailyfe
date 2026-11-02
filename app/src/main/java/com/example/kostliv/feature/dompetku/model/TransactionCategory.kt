package com.example.kostliv.feature.dompetku.model

enum class TransactionType(val label: String) {
    EXPENSE("Pengeluaran"),
    INCOME("Pemasukan")
}

enum class TransactionFilter(val label: String) {
    ALL("Semua"),
    FOOD("Makan"),
    TRANSPORT("Transport"),
    OTHER("Lainnya")
}

enum class TransactionCategory(
    val displayName: String,
    val shortName: String,
    val budgetGroupName: String,
    val type: TransactionType,
    val filterGroup: TransactionFilter
) {
    // Expense Categories
    MAKANAN(
        displayName = "Makanan & minuman",
        shortName = "Makanan",
        budgetGroupName = "Makanan",
        type = TransactionType.EXPENSE,
        filterGroup = TransactionFilter.FOOD
    ),
    TRANSPORTASI(
        displayName = "Transportasi",
        shortName = "Transport",
        budgetGroupName = "Transportasi",
        type = TransactionType.EXPENSE,
        filterGroup = TransactionFilter.TRANSPORT
    ),
    KEBUTUHAN_KOS(
        displayName = "Kebutuhan kos",
        shortName = "Kebutuhan kos",
        budgetGroupName = "Kebutuhan kos",
        type = TransactionType.EXPENSE,
        filterGroup = TransactionFilter.OTHER
    ),
    LAUNDRY(
        displayName = "Laundry",
        shortName = "Laundry",
        budgetGroupName = "Kebutuhan kos",
        type = TransactionType.EXPENSE,
        filterGroup = TransactionFilter.OTHER
    ),
    HIBURAN(
        displayName = "Hiburan",
        shortName = "Hiburan",
        budgetGroupName = "Hiburan",
        type = TransactionType.EXPENSE,
        filterGroup = TransactionFilter.OTHER
    ),
    LAINNYA_EXPENSE(
        displayName = "Lainnya",
        shortName = "Lainnya",
        budgetGroupName = "Lainnya",
        type = TransactionType.EXPENSE,
        filterGroup = TransactionFilter.OTHER
    ),

    // Income Categories
    UANG_BULANAN(
        displayName = "Uang bulanan",
        shortName = "Pemasukan",
        budgetGroupName = "",
        type = TransactionType.INCOME,
        filterGroup = TransactionFilter.OTHER
    ),
    GAJI_PART_TIME(
        displayName = "Gaji part-time",
        shortName = "Pemasukan",
        budgetGroupName = "",
        type = TransactionType.INCOME,
        filterGroup = TransactionFilter.OTHER
    ),
    BEASISWA(
        displayName = "Beasiswa",
        shortName = "Pemasukan",
        budgetGroupName = "",
        type = TransactionType.INCOME,
        filterGroup = TransactionFilter.OTHER
    ),
    HADIAH(
        displayName = "Hadiah",
        shortName = "Pemasukan",
        budgetGroupName = "",
        type = TransactionType.INCOME,
        filterGroup = TransactionFilter.OTHER
    ),
    LAINNYA_INCOME(
        displayName = "Lainnya",
        shortName = "Pemasukan",
        budgetGroupName = "",
        type = TransactionType.INCOME,
        filterGroup = TransactionFilter.OTHER
    );

    companion object {
        fun expenseCategories(): List<TransactionCategory> =
            entries.filter { it.type == TransactionType.EXPENSE }

        fun incomeCategories(): List<TransactionCategory> =
            entries.filter { it.type == TransactionType.INCOME }

        fun budgetableCategories(): List<TransactionCategory> = listOf(
            MAKANAN,
            TRANSPORTASI,
            KEBUTUHAN_KOS,
            HIBURAN,
            LAUNDRY,
            LAINNYA_EXPENSE
        )
    }
}
