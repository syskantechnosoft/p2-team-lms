package com.example.lms.enrolment.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class AssessmentResponse {

    private Long id;
    private Long courseId;
    private String title;
    private String description;
    private int passingScore;
    private int durationMinutes;
    private List<QuestionDto> questions = new ArrayList<>();
    private Instant createdAt;

    public AssessmentResponse() {
    }

    public AssessmentResponse(Long id, Long courseId, String title, String description, int passingScore, int durationMinutes, List<QuestionDto> questions, Instant createdAt) {
        this.id = id;
        this.courseId = courseId;
        this.title = title;
        this.description = description;
        this.passingScore = passingScore;
        this.durationMinutes = durationMinutes;
        this.questions = questions;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPassingScore() {
        return passingScore;
    }

    public void setPassingScore(int passingScore) {
        this.passingScore = passingScore;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public List<QuestionDto> getQuestions() {
        return questions;
    }

    public void setQuestions(List<QuestionDto> questions) {
        this.questions = questions;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
