
package com.example.kostliv.feature.todo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScheduleDto(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val title: String,
    val description: String? = null,
    @SerialName("start_at")
    val startAt: String,
    @SerialName("end_at")
    val endAt: String? = null,
    val location: String? = null,
    val day: String? = null,
    val lecturer: String? = null
)

@Serializable
data class UpsertScheduleRequest(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val title: String,
    val description: String? = null,
    @SerialName("start_at")
    val startAt: String,
    @SerialName("end_at")
    val endAt: String? = null,
    val location: String? = null,
    val day: String,
    val lecturer: String
)
