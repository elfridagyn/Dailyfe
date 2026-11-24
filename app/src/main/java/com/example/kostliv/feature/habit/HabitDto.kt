package com.example.kostliv.feature.habit

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HabitLogDto(
    @SerialName("log_date") val logDate: String,
    @SerialName("is_completed") val isCompleted: Boolean = true
)

@Serializable
data class HabitDto(
    val id: String,
    val name: String,
    val description: String? = null,
    val frequency: String? = null,
    @SerialName("habit_logs") val habitLogs: List<HabitLogDto> = emptyList()
)

@Serializable
data class UpsertHabitRequest(
    @SerialName("user_id") val userId: String,
    val name: String,
    val description: String,
    val frequency: String
)

@Serializable
data class NewHabitLogRequest(
    @SerialName("user_id") val userId: String,
    @SerialName("habit_id") val habitId: String,
    @SerialName("log_date") val logDate: String,
    @SerialName("is_completed") val isCompleted: Boolean = true
)