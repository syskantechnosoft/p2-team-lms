package com.example.lms.content.repository;

import com.example.lms.content.domain.LearnerProgress;
import com.example.lms.content.domain.ProgressStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LearnerProgressRepository extends JpaRepository<LearnerProgress, Long> {
    Optional<LearnerProgress> findByTeamIdAndLearnerIdAndLessonId(String teamId, Long learnerId, Long lessonId);
    List<LearnerProgress> findByTeamIdAndLearnerId(String teamId, Long learnerId);
    long countByTeamIdAndLearnerIdAndLessonIdInAndStatus(String teamId, Long learnerId, List<Long> lessonIds, ProgressStatus status);
}
