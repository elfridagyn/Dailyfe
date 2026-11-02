package com.example.kostliv.feature.splitbill

import java.util.UUID

data class SplitBillHistory(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val date: String,
    val payer: String,
    val participants: List<String>,
    val memberTotals: Map<String, Long>,
    val paidMembers: Set<String>,
    val total: Long = memberTotals.values.sum()
)