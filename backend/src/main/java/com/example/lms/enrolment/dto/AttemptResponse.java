package com.example.lms.enrolment.dto;

import java.time.Instant;

public class AttemptResponse {

    private Long id;
    private Long assessmentId;
    private Long learnerId;
    private int score;
    private int maxScore;
    private double percentage;
    private boolean passed;
    private String status;
    private Instant attemptedAt;

    public AttemptResponse() {
    }

    public AttemptResponse(Long id, Long assessmentId, Long learnerId, int score, int maxScore,
                           double percentage, boolean passed, String status, Instant attemptedAt) {
        this.id = id;
        this.assessmentId = assessmentId;
        this.learnerId = learnerId;
        this.score = score;
        this.maxScore = maxScore;
        this.percentage = percentage;
        this.passed = passed;
        this.status = status;
        this.attemptedAt = attemptedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
    }

    public Long getLearnerId() {
        return learnerId;
    }

    public void setLearnerId(Long learnerId) {
        this.learnerId = learnerId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(int maxScore) {
        this.maxScore = maxScore;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getAttemptedAt() {
        return attemptedAt;
    }

    public void setAttemptedAt(Instant attemptedAt) {
        this.attemptedAt = attemptedAt;
    }
}
