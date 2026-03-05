package com.reviewservice.application.mapper

import com.reviewservice.domain.entity.WeeklySummary
import com.reviewservice.application.dto.WeeklySummaryDto
import com.reviewservice.application.dto.CloseWeekResponseDto
import com.reviewservice.application.service.CloseWeekResult
import org.springframework.stereotype.Component

@Component
class ReviewMapper {
    fun toDto(entity: WeeklySummary): WeeklySummaryDto {
        return WeeklySummaryDto(
            habitId = entity.habitId,
            weekStart = entity.weekStart,
            totalConsumed = entity.totalConsumed,
            limit = entity.weeklyLimit,  
            success = entity.success
        )
    }

    fun toEntity(dto: WeeklySummaryDto): WeeklySummary {
        return WeeklySummary(
            habitId = dto.habitId,
            weekStart = dto.weekStart,
            totalConsumed = dto.totalConsumed,
            weeklyLimit = dto.limit, 
            success = dto.success
        )
    }

    fun toCloseWeekResponseDto(result: CloseWeekResult): CloseWeekResponseDto {
        return CloseWeekResponseDto(
            total = result.total,
            limit = result.limit,
            success = result.success,
            suggestedLimit = result.suggestedLimit
        )
    }
}