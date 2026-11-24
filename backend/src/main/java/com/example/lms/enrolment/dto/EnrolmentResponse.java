package com.example.lms.enrolment.dto;

import java.time.Instant;

public class EnrolmentResponse {

    private Long id;
    private String teamId;
    private Long learnerId;
    private String learnerName;
    private Long courseId;
    private String courseTitle;
    private String status;
    private double progressPercent;
    private Instant enrolledAt;
    private Instant completedAt;

    public EnrolmentResponse() {
    }

    public EnrolmentResponse(Long id, String teamId, Long learnerId, String learnerName, Long courseId,
                             String courseTitle, String status, double progressPercent,
                             Instant enrolledAt, Instant completedAt) {
        this.id = id;
        this.teamId = teamId;
        this.learnerId = learnerId;
        this.learnerName = learnerName;
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.status = status;
        this.progressPercent = progressPercent;
        this.enrolledAt = enrolledAt;
        this.completedAt = completedAt;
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

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(double progressPercent) {
        this.progressPercent = progressPercent;
    }

    public Instant getEnrolledAt() {
        return enrolledAt;
    }

    public void setEnrolledAt(Instant enrolledAt) {
        this.enrolledAt = enrolledAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }
}
