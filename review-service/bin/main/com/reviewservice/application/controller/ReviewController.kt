package com.reviewservice.application.controller

import com.reviewservice.application.dto.WeeklySummaryDto
import com.reviewservice.application.dto.CloseWeekResponseDto
import com.reviewservice.application.mapper.ReviewMapper
import com.reviewservice.application.service.ReviewService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Mono

@RestController
@RequestMapping("/api/review")
class ReviewController(
    private val reviewService: ReviewService,
    private val reviewMapper: ReviewMapper
) {

    @GetMapping("/{habitId}/week")
    fun getWeeklyReview(@PathVariable habitId: String): Mono<ResponseEntity<WeeklySummaryDto>> {
        return reviewService.getWeeklyReview(habitId)
            .map { summary ->
                if (summary != null) {
                    val summaryDto = reviewMapper.toDto(summary)
                    ResponseEntity.ok(summaryDto)
                } else {
                    ResponseEntity.notFound().build()
                }
            }
            .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()))
    }

    @PostMapping("/{habitId}/close-week")
    fun closeWeek(@PathVariable habitId: String): Mono<ResponseEntity<CloseWeekResponseDto>> {
        return reviewService.closeWeek(habitId)
            .map { result ->
                val responseDto = reviewMapper.toCloseWeekResponseDto(result)
                ResponseEntity.ok(responseDto)
            }
    }
}