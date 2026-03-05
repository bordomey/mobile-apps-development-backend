package com.trackingservice.application.service

import com.trackingservice.domain.entity.ConsumptionEvent
import com.trackingservice.domain.repository.ConsumptionEventRepository
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

@Service
class TrackingService(
    private val consumptionEventRepository: ConsumptionEventRepository
) {
    fun logEvent(habitId: String, amount: Int): ConsumptionEvent {
        val event = ConsumptionEvent(
            habitId = habitId,
            amount = amount
        )
        return consumptionEventRepository.save(event)
    }

    fun getEvents(habitId: String, from: LocalDate, to: LocalDate): List<ConsumptionEvent> {
        val fromDateTime = from.atStartOfDay()
        val toDateTime = to.atTime(LocalTime.MAX)
        
        return consumptionEventRepository.findByHabitIdAndTimestampBetween(habitId, fromDateTime, toDateTime)
    }
}