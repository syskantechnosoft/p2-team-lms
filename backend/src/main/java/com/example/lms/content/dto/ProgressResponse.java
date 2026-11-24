package com.example.lms.content.dto;

import java.time.Instant;

public class ProgressResponse {

    private Long lessonId;
    private Long courseId;
    private String status;
    private double courseProgressPercent;
    private Instant completedAt;

    public ProgressResponse() {
    }

    public ProgressResponse(Long lessonId, Long courseId, String status, double courseProgressPercent, Instant completedAt) {
        this.lessonId = lessonId;
        this.courseId = courseId;
        this.status = status;
        this.courseProgressPercent = courseProgressPercent;
        this.completedAt = completedAt;
    }

    public Long getLessonId() {
        return lessonId;
    }

    public void setLessonId(Long lessonId) {
        this.lessonId = lessonId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getCourseProgressPercent() {
        return courseProgressPercent;
    }

    public void setCourseProgressPercent(double courseProgressPercent) {
        this.courseProgressPercent = courseProgressPercent;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }
}
