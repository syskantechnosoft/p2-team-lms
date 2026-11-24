package com.example.lms.review.service;

import com.example.lms.review.dto.CourseRatingSummary;
import com.example.lms.review.dto.ReviewCreateRequest;
import com.example.lms.review.dto.ReviewModerationRequest;
import com.example.lms.review.dto.ReviewResponse;

import java.util.List;

public interface ReviewService {
    ReviewResponse createReview(Long enrolmentId, ReviewCreateRequest request);
    List<ReviewResponse> getCourseReviews(Long courseId);
    CourseRatingSummary getCourseRatingSummary(Long courseId);
    ReviewResponse moderateReview(Long reviewId, ReviewModerationRequest request);
    List<ReviewResponse> getPendingReviews();
}
