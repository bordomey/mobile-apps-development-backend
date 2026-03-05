package com.habitservice

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class HabitServiceApplication

fun main(args: Array<String>) {
    runApplication<HabitServiceApplication>(*args)
}