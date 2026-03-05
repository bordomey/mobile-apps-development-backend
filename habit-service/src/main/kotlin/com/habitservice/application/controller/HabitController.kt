package com.habitservice.application.controller

import com.habitservice.application.dto.CreateHabitRequest
import com.habitservice.application.dto.HabitDto
import com.habitservice.application.mapper.HabitMapper
import com.habitservice.application.service.HabitService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/api/habits")
class HabitController(
    private val habitService: HabitService,
    private val habitMapper: HabitMapper
) {

    @PostMapping
    fun createHabit(@RequestBody request: CreateHabitRequest): ResponseEntity<HabitDto> {
        val habit = habitService.createHabit(request.userId, request.name)
        val habitDto = habitMapper.toDto(habit)
        return ResponseEntity.status(HttpStatus.CREATED).body(habitDto)
    }

    @GetMapping
    fun getHabits(@RequestParam userId: String): ResponseEntity<List<HabitDto>> {
        val habits = habitService.getHabitsByUserId(userId)
        val habitDtos = habits.map { habitMapper.toDto(it) }
        return ResponseEntity.ok(habitDtos)
    }
}