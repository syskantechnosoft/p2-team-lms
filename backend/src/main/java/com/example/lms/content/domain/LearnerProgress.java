package com.example.lms.content.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "learner_progress", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"team_id", "learner_id", "lesson_id"})
})
public class LearnerProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "team_id", length = 50, nullable = false)
    private String teamId = "team-1";

    @Column(name = "learner_id", nullable = false)
    private Long learnerId;

    @Column(name = "lesson_id", nullable = false)
    private Long lessonId;

    @Enumerated(EnumType.STRING)
    @Column(length = 50, nullable = false)
    private ProgressStatus status = ProgressStatus.COMPLETED;

    @Column(name = "completed_at", nullable = false)
    private Instant completedAt = Instant.now();

    public LearnerProgress() {
    }

    public LearnerProgress(String teamId, Long learnerId, Long lessonId, ProgressStatus status) {
        this.teamId = teamId != null ? teamId : "team-1";
        this.learnerId = learnerId;
        this.lessonId = lessonId;
        this.status = status;
        this.completedAt = Instant.now();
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

    public Long getLessonId() {
        return lessonId;
    }

    public void setLessonId(Long lessonId) {
        this.lessonId = lessonId;
    }

    public ProgressStatus getStatus() {
        return status;
    }

    public void setStatus(ProgressStatus status) {
        this.status = status;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }
}
