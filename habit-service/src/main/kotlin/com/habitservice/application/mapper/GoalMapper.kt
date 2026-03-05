package com.habitservice.application.mapper

import com.habitservice.domain.entity.Goal
import com.habitservice.application.dto.GoalDto
import org.springframework.stereotype.Component

@Component
class GoalMapper {
    fun toDto(entity: Goal): GoalDto {
        return GoalDto(
            id = entity.id,
            habitId = entity.habitId,
            periodType = entity.periodType.name,
            limit = entity.goalLimit,
            startDate = entity.startDate,
            endDate = entity.endDate,
            status = entity.status.name,
            reward = entity.reward,
            punishment = entity.punishment
        )
    }

    fun toEntity(dto: GoalDto): Goal {
        return Goal(
            id = dto.id,
            habitId = dto.habitId,
            periodType = com.habitservice.domain.entity.PeriodType.valueOf(dto.periodType),
            goalLimit = dto.limit,
            startDate = dto.startDate,
            endDate = dto.endDate,
            status = com.habitservice.domain.entity.GoalStatus.valueOf(dto.status),
            reward = dto.reward,
            punishment = dto.punishment
        )
    }
}