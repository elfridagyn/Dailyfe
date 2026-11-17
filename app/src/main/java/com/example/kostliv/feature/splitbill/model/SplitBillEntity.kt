package com.example.kostliv.feature.splitbill.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SplitBillEntity(
    val id: String,
    @SerialName("user_id")
    val userId: String? = null,
    val title: String,
    @SerialName("total_amount")
    val totalAmount: Double,
    @SerialName("bill_date")
    val billDate: String,
    val notes: String? = null
)

@Serializable
data class SplitBillParticipantEntity(
    val id: String,
    @SerialName("split_bill_id")
    val splitBillId: String,
    @SerialName("user_id")
    val userId: String? = null,
    val name: String,
    val amount: Double,
    @SerialName("is_paid")
    val isPaid: Boolean
)

@Serializable
data class SplitBillItemEntity(
    val id: String,
    @SerialName("split_bill_id")
    val splitBillId: String,
    val name: String,
    val price: Double,
    val quantity: Int = 1
)
