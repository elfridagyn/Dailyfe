package com.example.kostliv.feature.reminder

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReminderDto(
    val id: String,
    @SerialName("user_id") val userId: String,
    val title: String,
    val description: String? = null,
    @SerialName("remind_at") val remindAt: String,
    @SerialName("is_completed") val isCompleted: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
    val type: String,
    val repeat: String,
    val amount: Double? = null,
    @SerialName("is_active") val isActive: Boolean = true
)

@Serializable
data class UpsertReminderRequest(
    @SerialName("user_id") val userId: String,
    val title: String,
    val description: String? = null,
    @SerialName("remind_at") val remindAt: String,
    val type: String,
    val repeat: String,
    val amount: Double? = null,
    @SerialName("is_active") val isActive: Boolean = true
)