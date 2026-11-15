package com.example.kostliv.feature.splitbill.model

import kotlinx.serialization.Serializable

@Serializable
data class SplitBillParticipant(
    val id: String,
    val name: String,
    val amount: Double = 0.0,
    val isPaid: Boolean = false
)
