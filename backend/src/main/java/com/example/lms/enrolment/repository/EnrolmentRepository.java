package com.example.lms.enrolment.repository;

import com.example.lms.enrolment.domain.Enrolment;
import com.example.lms.enrolment.domain.EnrolmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrolmentRepository extends JpaRepository<Enrolment, Long> {
    Optional<Enrolment> findByTeamIdAndLearnerIdAndCourseId(String teamId, Long learnerId, Long courseId);
    boolean existsByTeamIdAndLearnerIdAndCourseId(String teamId, Long learnerId, Long courseId);
    List<Enrolment> findByTeamIdAndLearnerId(String teamId, Long learnerId);
    List<Enrolment> findByCourseId(Long courseId);
    long countByTeamId(String teamId);
    long countByStatus(EnrolmentStatus status);
}
