package com.reviewservice.application.service

import com.reviewservice.client.ExternalServiceClient
import com.reviewservice.domain.entity.WeeklySummary
import com.reviewservice.domain.repository.WeeklySummaryRepository
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter

@Service
class ReviewService(
    private val weeklySummaryRepository: WeeklySummaryRepository,
    private val externalServiceClient: ExternalServiceClient
) {
    fun getWeeklyReview(habitId: String): Mono<WeeklySummary?> {
        val weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(6)

        return calculateWeeklySummary(habitId, weekStart, weekEnd)
    }

    private fun calculateWeeklySummary(habitId: String, weekStart: LocalDate, weekEnd: LocalDate): Mono<WeeklySummary?> {
        val eventsMono = externalServiceClient.getEventsForHabit(habitId, weekStart, weekEnd)

        val goalMono = externalServiceClient.getActiveGoal(habitId)

        return Mono.zip(eventsMono, goalMono) { events, goal ->
            val totalConsumed = events.sumOf { it.amount }
            val limit = goal?.limit ?: 0
            val success = totalConsumed <= limit

            val summary = WeeklySummary(
                habitId = habitId,
                weekStart = weekStart,
                totalConsumed = totalConsumed,
                weeklyLimit = limit,
                success = success
            )

            weeklySummaryRepository.save(summary)
        }
    }

    fun closeWeek(habitId: String): Mono<CloseWeekResult> {
        val weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(6)

        val eventsMono = externalServiceClient.getEventsForHabit(habitId, weekStart, weekEnd)

        val goalMono = externalServiceClient.getActiveGoal(habitId)

        return Mono.zip(eventsMono, goalMono) { events, goal ->
            val totalConsumed = events.sumOf { it.amount }
            val limit = goal?.limit ?: 0
            val success = totalConsumed <= limit

            var suggestedLimit = limit
            if (success && limit > 0) {
                suggestedLimit = (limit - 1).coerceAtLeast(0)
            }

            val summary = WeeklySummary(
                habitId = habitId,
                weekStart = weekStart,
                totalConsumed = totalConsumed,
                weeklyLimit = limit,
                success = success
            )

            weeklySummaryRepository.save(summary)

            CloseWeekResult(
                total = totalConsumed,
                limit = limit,
                success = success,
                suggestedLimit = suggestedLimit
            )
        }.flatMap { result ->
            externalServiceClient.closeGoal(habitId, LocalDate.now(), result.success)
                .thenReturn(result)
        }
    }
}

data class CloseWeekResult(
    val total: Int,
    val limit: Int,
    val success: Boolean,
    val suggestedLimit: Int
)