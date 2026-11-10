package com.example.kostliv.feature.splitbill.model

data class SplitBillParticipant(
    val id: String,
    val name: String,
    val amount: Double = 0.0,
    val isPaid: Boolean = false
)