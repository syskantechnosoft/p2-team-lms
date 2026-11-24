package com.example.lms.review.controller;

import com.example.lms.common.dto.ApiResponse;
import com.example.lms.review.dto.CourseRatingSummary;
import com.example.lms.review.dto.ReviewCreateRequest;
import com.example.lms.review.dto.ReviewResponse;
import com.example.lms.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "M5 - Reviews & Ratings", description = "Course ratings, learner reviews, and feedback")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/enrolments/{enrolmentId}/reviews")
    @PreAuthorize("hasRole('LEARNER') or hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Submit a course review for a completed enrolment")
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @PathVariable Long enrolmentId,
            @Valid @RequestBody ReviewCreateRequest request) {
        ReviewResponse response = reviewService.createReview(enrolmentId, request);
        return new ResponseEntity<>(ApiResponse.success("Review submitted successfully", response), HttpStatus.CREATED);
    }

    @GetMapping("/courses/{courseId}/reviews")
    @Operation(summary = "Get approved reviews for a course")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getCourseReviews(@PathVariable Long courseId) {
        List<ReviewResponse> reviews = reviewService.getCourseReviews(courseId);
        return ResponseEntity.ok(ApiResponse.success(reviews));
    }

    @GetMapping("/courses/{courseId}/rating-summary")
    @Operation(summary = "Get average rating and rating breakdown for a course")
    public ResponseEntity<ApiResponse<CourseRatingSummary>> getRatingSummary(@PathVariable Long courseId) {
        CourseRatingSummary summary = reviewService.getCourseRatingSummary(courseId);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }
}
