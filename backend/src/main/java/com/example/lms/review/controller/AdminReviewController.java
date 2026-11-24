package com.example.lms.review.controller;

import com.example.lms.common.dto.ApiResponse;
import com.example.lms.review.dto.ReviewModerationRequest;
import com.example.lms.review.dto.ReviewResponse;
import com.example.lms.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/reviews")
@Tag(name = "M5 - Admin Review Moderation", description = "Review moderation and approval by administrators")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminReviewController {

    private final ReviewService reviewService;

    public AdminReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/pending")
    @Operation(summary = "List all pending reviews awaiting moderation (Admin only)")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getPendingReviews() {
        List<ReviewResponse> pending = reviewService.getPendingReviews();
        return ResponseEntity.ok(ApiResponse.success(pending));
    }

    @PatchMapping("/{id}/moderate")
    @Operation(summary = "Moderate a review (approve or reject) (Admin only)")
    public ResponseEntity<ApiResponse<ReviewResponse>> moderateReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewModerationRequest request) {
        ReviewResponse response = reviewService.moderateReview(id, request);
        return ResponseEntity.ok(ApiResponse.success("Review moderation updated", response));
    }
}
