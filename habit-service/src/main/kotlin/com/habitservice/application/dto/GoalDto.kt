package com.habitservice.application.dto

import java.time.LocalDate

data class GoalDto(
    val id: String? = null,
    val habitId: String,
    val periodType: String,
    val limit: Int,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val status: String,
    val reward: String? = null,
    val punishment: String? = null
)

data class CreateGoalRequest(
    val limit: Int,
    val startDate: LocalDate,
    val reward: String? = null,
    val punishment: String? = null
)