package com.habitservice.application.service

import com.habitservice.domain.entity.*
import com.habitservice.domain.repository.GoalRepository
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.*

@Service
class GoalService(
    private val goalRepository: GoalRepository
) {
    fun createGoal(habitId: String, limit: Int, startDate: LocalDate, reward: String? = null, punishment: String? = null): Goal {
        deactivateActiveGoal(habitId)
        
        val endDate = calculateEndDate(startDate)
        val goal = Goal(
            habitId = habitId,
            periodType = PeriodType.WEEK,
            goalLimit = limit,
            startDate = startDate,
            endDate = endDate,
            status = GoalStatus.ACTIVE,
            reward = reward,
            punishment = punishment
        )
        return goalRepository.save(goal)
    }

    fun getActiveGoal(habitId: String): Goal? {
        return goalRepository.findByHabitIdAndStatus(habitId, GoalStatus.ACTIVE)
    }

    fun getGoalsHistory(habitId: String): List<Goal> {
        return goalRepository.findByHabitIdOrderByCreatedAtDesc(habitId)
            .filter { it.status == GoalStatus.COMPLETED || it.status == GoalStatus.FAILED }
    }

    fun closeGoal(habitId: String, endDate: LocalDate, success: Boolean): Goal? {
        val activeGoal = goalRepository.findByHabitIdAndStatus(habitId, GoalStatus.ACTIVE)
        if (activeGoal != null) {
            val status = if (success) GoalStatus.COMPLETED else GoalStatus.FAILED
            val updatedGoal = activeGoal.copy(
                status = status,
                endDate = endDate
            )
            return goalRepository.save(updatedGoal)
        }
        return null
    }

    private fun deactivateActiveGoal(habitId: String) {
        val activeGoal = goalRepository.findByHabitIdAndStatus(habitId, GoalStatus.ACTIVE)
        if (activeGoal != null) {
            val updatedGoal = activeGoal.copy(status = GoalStatus.COMPLETED)
            goalRepository.save(updatedGoal)
        }
    }

    private fun calculateEndDate(startDate: LocalDate): LocalDate {
        return startDate.plusDays(6)
    }
}