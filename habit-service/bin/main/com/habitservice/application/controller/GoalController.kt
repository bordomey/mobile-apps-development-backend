package com.habitservice.application.controller

import com.habitservice.application.dto.CreateGoalRequest
import com.habitservice.application.dto.GoalDto
import com.habitservice.application.mapper.GoalMapper
import com.habitservice.application.service.GoalService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.util.*

@RestController
@RequestMapping("/api/habits/{habitId}")
class GoalController(
    private val goalService: GoalService,
    private val goalMapper: GoalMapper
) {

    @PostMapping("/goals")
    fun createGoal(
        @PathVariable habitId: String,
        @RequestBody request: CreateGoalRequest
    ): ResponseEntity<GoalDto> {
        val goal = goalService.createGoal(habitId, request.limit, request.startDate, request.reward, request.punishment)
        val goalDto = goalMapper.toDto(goal)
        return ResponseEntity.status(HttpStatus.CREATED).body(goalDto)
    }

    @GetMapping("/goals/active")
    fun getActiveGoal(@PathVariable habitId: String): ResponseEntity<GoalDto> {
        val goal = goalService.getActiveGoal(habitId)
        return if (goal != null) {
            val goalDto = goalMapper.toDto(goal)
            ResponseEntity.ok(goalDto)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @GetMapping("/goals/history")
    fun getGoalsHistory(@PathVariable habitId: String): ResponseEntity<List<GoalDto>> {
        val goals = goalService.getGoalsHistory(habitId)
        val goalDtos = goals.map { goalMapper.toDto(it) }
        return ResponseEntity.ok(goalDtos)
    }

    @PostMapping("/goals/close")
    fun closeGoal(
        @PathVariable habitId: String,
        @RequestBody request: CloseGoalRequest
    ): ResponseEntity<GoalDto?> {
        val goal = goalService.closeGoal(habitId, request.endDate, request.success)
        return if (goal != null) {
            val goalDto = goalMapper.toDto(goal)
            ResponseEntity.ok(goalDto)
        } else {
            ResponseEntity.notFound().build()
        }
    }
}

data class CloseGoalRequest(
    val endDate: LocalDate,
    val success: Boolean
)