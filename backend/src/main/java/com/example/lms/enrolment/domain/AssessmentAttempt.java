package com.example.lms.enrolment.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "assessment_attempts")
public class AssessmentAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "team_id", length = 50, nullable = false)
    private String teamId = "team-1";

    @Column(name = "assessment_id", nullable = false)
    private Long assessmentId;

    @Column(name = "learner_id", nullable = false)
    private Long learnerId;

    @Column(nullable = false)
    private int score = 0;

    @Column(name = "max_score", nullable = false)
    private int maxScore = 100;

    @Enumerated(EnumType.STRING)
    @Column(length = 50, nullable = false)
    private AttemptStatus status = AttemptStatus.PASSED;

    @Column(nullable = false)
    private boolean passed = false;

    @Column(name = "attempted_at", nullable = false)
    private Instant attemptedAt = Instant.now();

    public AssessmentAttempt() {
    }

    public AssessmentAttempt(String teamId, Long assessmentId, Long learnerId, int score, int maxScore, boolean passed) {
        this.teamId = teamId != null ? teamId : "team-1";
        this.assessmentId = assessmentId;
        this.learnerId = learnerId;
        this.score = score;
        this.maxScore = maxScore;
        this.passed = passed;
        this.status = passed ? AttemptStatus.PASSED : AttemptStatus.FAILED;
        this.attemptedAt = Instant.now();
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

    public AttemptStatus getStatus() {
        return status;
    }

    public void setStatus(AttemptStatus status) {
        this.status = status;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public Instant getAttemptedAt() {
        return attemptedAt;
    }

    public void setAttemptedAt(Instant attemptedAt) {
        this.attemptedAt = attemptedAt;
    }
}
