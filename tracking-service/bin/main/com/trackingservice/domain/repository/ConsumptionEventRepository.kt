package com.trackingservice.domain.repository

import com.trackingservice.domain.entity.ConsumptionEvent
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.*

@Repository
interface ConsumptionEventRepository : JpaRepository<ConsumptionEvent, String> {
    fun findByHabitIdAndTimestampBetween(habitId: String, from: LocalDateTime, to: LocalDateTime): List<ConsumptionEvent>
    fun findByHabitIdOrderByTimestampDesc(habitId: String): List<ConsumptionEvent>
}