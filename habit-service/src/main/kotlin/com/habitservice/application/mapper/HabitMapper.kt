package com.habitservice.application.mapper

import com.habitservice.domain.entity.Habit
import com.habitservice.application.dto.HabitDto
import org.springframework.stereotype.Component

@Component
class HabitMapper {
    fun toDto(entity: Habit): HabitDto {
        return HabitDto(
            id = entity.id,
            userId = entity.userId,
            name = entity.name,
            createdAt = entity.createdAt
        )
    }

    fun toEntity(dto: HabitDto): Habit {
        return Habit(
            id = dto.id,
            userId = dto.userId,
            name = dto.name,
            createdAt = dto.createdAt ?: java.time.LocalDateTime.now()
        )
    }
}