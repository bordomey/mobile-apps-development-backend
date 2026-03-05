package com.reviewservice.domain.entity

import jakarta.persistence.*
import org.hibernate.annotations.GenericGenerator
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "weekly_summaries")
data class WeeklySummary(
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    val id: String? = null,

    @Column(name = "habit_id", nullable = false)
    val habitId: String,

    @Column(name = "week_start", nullable = false)
    val weekStart: LocalDate,

    @Column(name = "total_consumed", nullable = false)
    val totalConsumed: Int,

    @Column(name = "weekly_limit", nullable = false)
    val weeklyLimit: Int,

    @Column(nullable = false)
    val success: Boolean,

    @Column(name = "created_at", nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)