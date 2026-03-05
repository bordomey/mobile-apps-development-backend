package com.habitservice.application.service

import com.habitservice.domain.entity.Habit
import com.habitservice.domain.repository.HabitRepository
import org.springframework.stereotype.Service
import java.util.*

@Service
class HabitService(
    private val habitRepository: HabitRepository
) {
    fun createHabit(userId: String, name: String): Habit {
        val habit = Habit(
            userId = userId,
            name = name
        )
        return habitRepository.save(habit)
    }

    fun getHabitsByUserId(userId: String): List<Habit> {
        return habitRepository.findByUserId(userId)
    }

    fun getHabitById(id: String): Habit? {
        return habitRepository.findById(id).orElse(null)
    }
}