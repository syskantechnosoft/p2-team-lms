package com.example.lms.review.repository;

import com.example.lms.review.domain.Review;
import com.example.lms.review.domain.ReviewModerationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByCourseIdAndModerationStatus(Long courseId, ReviewModerationStatus moderationStatus);
    Optional<Review> findByTeamIdAndEnrolmentId(String teamId, Long enrolmentId);
    boolean existsByTeamIdAndEnrolmentId(String teamId, Long enrolmentId);
    List<Review> findByModerationStatus(ReviewModerationStatus status);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.courseId = :courseId AND r.moderationStatus = 'APPROVED'")
    Double getAverageRatingForCourse(@Param("courseId") Long courseId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.courseId = :courseId AND r.moderationStatus = 'APPROVED'")
    long countApprovedReviews(@Param("courseId") Long courseId);

    long countByModerationStatus(ReviewModerationStatus status);
}
