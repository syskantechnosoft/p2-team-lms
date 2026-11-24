package com.example.lms.review.dto;

import java.util.HashMap;
import java.util.Map;

public class CourseRatingSummary {

    private Long courseId;
    private double averageRating;
    private long totalReviews;
    private Map<Integer, Long> distribution = new HashMap<>();

    public CourseRatingSummary() {
    }

    public CourseRatingSummary(Long courseId, double averageRating, long totalReviews, Map<Integer, Long> distribution) {
        this.courseId = courseId;
        this.averageRating = averageRating;
        this.totalReviews = totalReviews;
        this.distribution = distribution;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public long getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(long totalReviews) {
        this.totalReviews = totalReviews;
    }

    public Map<Integer, Long> getDistribution() {
        return distribution;
    }

    public void setDistribution(Map<Integer, Long> distribution) {
        this.distribution = distribution;
    }
}
