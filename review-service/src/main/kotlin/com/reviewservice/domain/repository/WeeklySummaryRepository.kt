package com.reviewservice.domain.repository

import com.reviewservice.domain.entity.WeeklySummary
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.*

@Repository
interface WeeklySummaryRepository : JpaRepository<WeeklySummary, String> {
    fun findByHabitIdAndWeekStart(habitId: String, weekStart: LocalDate): WeeklySummary?
    fun findByHabitIdOrderByWeekStartDesc(habitId: String): List<WeeklySummary>
}