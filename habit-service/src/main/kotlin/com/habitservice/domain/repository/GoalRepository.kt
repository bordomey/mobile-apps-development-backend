package com.habitservice.domain.repository

import com.habitservice.domain.entity.Goal
import com.habitservice.domain.entity.GoalStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface GoalRepository : JpaRepository<Goal, String> {
    fun findByHabitIdAndStatus(habitId: String, status: GoalStatus): Goal?
    fun findByHabitIdOrderByCreatedAtDesc(habitId: String): List<Goal>
}