package com.trackingservice.application.mapper

import com.trackingservice.domain.entity.ConsumptionEvent
import com.trackingservice.application.dto.ConsumptionEventDto
import org.springframework.stereotype.Component

@Component
class EventMapper {
    fun toDto(entity: ConsumptionEvent): ConsumptionEventDto {
        return ConsumptionEventDto(
            id = entity.id,
            habitId = entity.habitId,
            timestamp = entity.timestamp,
            amount = entity.amount
        )
    }

    fun toEntity(dto: ConsumptionEventDto): ConsumptionEvent {
        return ConsumptionEvent(
            id = dto.id,
            habitId = dto.habitId,
            timestamp = dto.timestamp,
            amount = dto.amount
        )
    }
}