package com.reviewservice.application.dto

import java.time.LocalDate

data class WeeklySummaryDto(
    val habitId: String,
    val weekStart: LocalDate,
    val totalConsumed: Int,
    val limit: Int,
    val success: Boolean
)

data class CloseWeekResponseDto(
    val total: Int,
    val limit: Int,
    val success: Boolean,
    val suggestedLimit: Int
)