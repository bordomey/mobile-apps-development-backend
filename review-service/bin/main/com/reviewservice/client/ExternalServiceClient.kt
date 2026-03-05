package com.reviewservice.client

import com.reviewservice.client.dto.ConsumptionEventDto
import com.reviewservice.client.dto.GoalDto
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToFlux
import org.springframework.web.reactive.function.client.bodyToMono
import reactor.core.publisher.Mono
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
class ExternalServiceClient(
    @Value("\${tracking.service.url}") private val trackingServiceUrl: String,
    @Value("\${habit.service.url}") private val habitServiceUrl: String
) {
    private val trackingWebClient = WebClient.builder().baseUrl(trackingServiceUrl).build()
    private val habitWebClient = WebClient.builder().baseUrl(habitServiceUrl).build()

    fun getEventsForHabit(habitId: String, from: LocalDate, to: LocalDate): Mono<List<ConsumptionEventDto>> {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        return trackingWebClient.get()
            .uri("/api/events?habitId={habitId}&from={from}&to={to}", 
                mapOf("habitId" to habitId, "from" to from.format(formatter), "to" to to.format(formatter)))
            .retrieve()
            .bodyToFlux<ConsumptionEventDto>()
            .collectList()
    }

    fun getActiveGoal(habitId: String): Mono<GoalDto?> {
        return habitWebClient.get()
            .uri("/api/habits/{habitId}/goals/active", habitId)
            .retrieve()
            .bodyToMono<GoalDto>()
            .onErrorResume { Mono.empty() }
    }

    fun closeGoal(habitId: String, endDate: LocalDate, success: Boolean): Mono<GoalDto?> {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val request = mapOf(
            "endDate" to endDate.format(formatter),
            "success" to success
        )
        return habitWebClient.post()
            .uri("/api/habits/{habitId}/goals/close", habitId)
            .bodyValue(request)
            .retrieve()
            .bodyToMono<GoalDto>()
            .onErrorResume { Mono.empty() }
    }
}