package com.trackingservice.application.dto

import java.time.LocalDateTime

data class ConsumptionEventDto(
    val id: String? = null,
    val habitId: String,
    val timestamp: LocalDateTime,
    val amount: Int
)

data class LogEventRequest(
    val habitId: String,
    val amount: Int
)