package com.habitservice.domain.repository

import com.habitservice.domain.entity.Habit
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface HabitRepository : JpaRepository<Habit, String> {
    fun findByUserId(userId: String): List<Habit>
}