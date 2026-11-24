package com.example.lms.enrolment.repository;

import com.example.lms.enrolment.domain.AssessmentAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssessmentAttemptRepository extends JpaRepository<AssessmentAttempt, Long> {
    List<AssessmentAttempt> findByTeamIdAndLearnerId(String teamId, Long learnerId);
    List<AssessmentAttempt> findByAssessmentIdAndLearnerId(Long assessmentId, Long learnerId);
}
