package com.habitservice.application.dto

import java.time.LocalDateTime

data class HabitDto(
    val id: String? = null,
    val userId: String,
    val name: String,
    val createdAt: LocalDateTime? = null
)

data class CreateHabitRequest(
    val userId: String,
    val name: String
)