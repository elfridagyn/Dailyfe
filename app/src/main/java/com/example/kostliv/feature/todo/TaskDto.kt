package com.example.kostliv.feature.todo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TaskDto(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val title: String,
    val description: String? = null,
    @SerialName("is_completed")
    val isCompleted: Boolean = false,
    val priority: String? = null,
    @SerialName("due_date")
    val dueDate: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
)

@Serializable
data class UpsertTaskRequest(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val title: String,
    val description: String? = null,
    @SerialName("is_completed")
    val isCompleted: Boolean = false,
    val priority: String,
    @SerialName("due_date")
    val dueDate: String? = null
)
