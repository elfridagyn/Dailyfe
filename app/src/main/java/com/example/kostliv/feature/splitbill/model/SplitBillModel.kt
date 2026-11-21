package com.example.kostliv.feature.splitbill.model

import com.example.kostliv.feature.splitbill.ReceiptReviewItem
import kotlinx.serialization.Serializable

@Serializable
data class SplitBillItem(
    val id: String,
    val name: String,
    val price: Double,
    val selectedParticipantIds: Set<String> = emptySet()
)

@Serializable
data class SplitBill(
    val id: String,
    val title: String,
    val date: String,
    val totalAmount: Double,
    val participants: List<SplitBillParticipant> = emptyList(),
    val items: List<SplitBillItem> = emptyList(),
    val isSettled: Boolean = false
)

@Serializable
data class ReceiptReviewData(
    val title: String,
    val date: String,
    val items: List<ReceiptReviewItem>,
    val taxPercent: Int = 10,
    val service: Long = 0,
    val discount: Long = 0,
    val other: Long = 0
) {
    val subtotal: Long
        get() = items.sumOf { it.price * it.quantity }

    val tax: Long
        get() = subtotal * taxPercent / 100

    val total: Long
        get() = subtotal + tax + service - discount + other
}
