package com.example.lms.review.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "reviews", uniqueConstraints = {
        @UniqueConstraint(name = "uk_review_team_enrolment", columnNames = {"team_id", "enrolment_id"})
})
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "team_id", length = 50, nullable = false)
    private String teamId = "team-1";

    @Column(name = "enrolment_id", nullable = false)
    private Long enrolmentId;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "learner_id", nullable = false)
    private Long learnerId;

    @Column(nullable = false)
    private int rating; // 1 to 5

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Enumerated(EnumType.STRING)
    @Column(name = "moderation_status", length = 50, nullable = false)
    private ReviewModerationStatus moderationStatus = ReviewModerationStatus.APPROVED;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Review() {
    }

    public Review(String teamId, Long enrolmentId, Long courseId, Long learnerId, int rating, String comment) {
        this.teamId = teamId != null ? teamId : "team-1";
        this.enrolmentId = enrolmentId;
        this.courseId = courseId;
        this.learnerId = learnerId;
        this.rating = rating;
        this.comment = comment;
        this.moderationStatus = ReviewModerationStatus.APPROVED;
        this.createdAt = Instant.now();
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

    public ReviewModerationStatus getModerationStatus() {
        return moderationStatus;
    }

    public void setModerationStatus(ReviewModerationStatus moderationStatus) {
        this.moderationStatus = moderationStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
