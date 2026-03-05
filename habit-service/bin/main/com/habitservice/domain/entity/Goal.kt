package com.habitservice.domain.entity

import jakarta.persistence.*
import org.hibernate.annotations.GenericGenerator
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "goals")
data class Goal(
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    val id: String? = null,

    @Column(name = "habit_id", nullable = false)
    val habitId: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "period_type", nullable = false)
    val periodType: PeriodType,

    @Column(name = "goal_limit", nullable = false)
    val goalLimit: Int,

    @Column(name = "start_date", nullable = false)
    val startDate: LocalDate,

    @Column(name = "end_date", nullable = false)
    val endDate: LocalDate,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: GoalStatus,

    @Column(name = "reward", nullable = true)
    val reward: String? = null,

    @Column(name = "punishment", nullable = true)
    val punishment: String? = null,

    @Column(name = "created_at", nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class PeriodType {
    WEEK
}

enum class GoalStatus {
    ACTIVE, COMPLETED, FAILED
}