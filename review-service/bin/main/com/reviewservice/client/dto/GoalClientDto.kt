package com.reviewservice.client.dto

import java.time.LocalDate

data class GoalDto(
    val id: String? = null,
    val habitId: String,
    val periodType: String,
    val limit: Int,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val status: String
)

data class CreateGoalRequest(
    val limit: Int,
    val startDate: LocalDate
)