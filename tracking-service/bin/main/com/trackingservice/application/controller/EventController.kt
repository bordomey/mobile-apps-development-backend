package com.trackingservice.application.controller

import com.trackingservice.application.dto.LogEventRequest
import com.trackingservice.application.dto.ConsumptionEventDto
import com.trackingservice.application.mapper.EventMapper
import com.trackingservice.application.service.TrackingService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
@RequestMapping("/api/events")
class EventController(
    private val trackingService: TrackingService,
    private val eventMapper: EventMapper
) {

    @PostMapping
    fun logConsumption(@RequestBody request: LogEventRequest): ResponseEntity<ConsumptionEventDto> {
        val event = trackingService.logEvent(request.habitId, request.amount)
        val eventDto = eventMapper.toDto(event)
        return ResponseEntity.status(HttpStatus.CREATED).body(eventDto)
    }

    @GetMapping
    fun getEvents(
        @RequestParam habitId: String,
        @RequestParam from: LocalDate,
        @RequestParam to: LocalDate
    ): ResponseEntity<List<ConsumptionEventDto>> {
        val events = trackingService.getEvents(habitId, from, to)
        val eventDtos = events.map { eventMapper.toDto(it) }
        return ResponseEntity.ok(eventDtos)
    }
}