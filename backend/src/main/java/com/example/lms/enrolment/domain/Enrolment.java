package com.example.lms.enrolment.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "enrolments", uniqueConstraints = {
        @UniqueConstraint(name = "uk_enrolment_team_learner_course", columnNames = {"team_id", "learner_id", "course_id"})
})
public class Enrolment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "team_id", length = 50, nullable = false)
    private String teamId = "team-1";

    @Column(name = "learner_id", nullable = false)
    private Long learnerId;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Enumerated(EnumType.STRING)
    @Column(length = 50, nullable = false)
    private EnrolmentStatus status = EnrolmentStatus.ACTIVE;

    @Column(name = "progress_percent", nullable = false)
    private double progressPercent = 0.0;

    @Column(name = "enrolled_at", nullable = false, updatable = false)
    private Instant enrolledAt = Instant.now();

    @Column(name = "completed_at")
    private Instant completedAt;

    public Enrolment() {
    }

    public Enrolment(String teamId, Long learnerId, Long courseId) {
        this.teamId = teamId != null ? teamId : "team-1";
        this.learnerId = learnerId;
        this.courseId = courseId;
        this.status = EnrolmentStatus.ACTIVE;
        this.progressPercent = 0.0;
        this.enrolledAt = Instant.now();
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

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public EnrolmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrolmentStatus status) {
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
