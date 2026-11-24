package com.example.lms.review.dto;

import java.time.Instant;

public class ReviewResponse {

    private Long id;
    private String teamId;
    private Long enrolmentId;
    private Long courseId;
    private Long learnerId;
    private String learnerName;
    private int rating;
    private String comment;
    private String moderationStatus;
    private Instant createdAt;

    public ReviewResponse() {
    }

    public ReviewResponse(Long id, String teamId, Long enrolmentId, Long courseId, Long learnerId,
                          String learnerName, int rating, String comment, String moderationStatus,
                          Instant createdAt) {
        this.id = id;
        this.teamId = teamId;
        this.enrolmentId = enrolmentId;
        this.courseId = courseId;
        this.learnerId = learnerId;
        this.learnerName = learnerName;
        this.rating = rating;
        this.comment = comment;
        this.moderationStatus = moderationStatus;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    public Long getEnrolmentId() {
        return enrolmentId;
    }

    public void setEnrolmentId(Long enrolmentId) {
        this.enrolmentId = enrolmentId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public Long getLearnerId() {
        return learnerId;
    }

    public void setLearnerId(Long learnerId) {
        this.learnerId = learnerId;
    }

    public String getLearnerName() {
        return learnerName;
    }

    public void setLearnerName(String learnerName) {
        this.learnerName = learnerName;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getModerationStatus() {
        return moderationStatus;
    }

    public void setModerationStatus(String moderationStatus) {
        this.moderationStatus = moderationStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
