package com.example.lms.course.repository;

import com.example.lms.course.domain.Course;
import com.example.lms.course.domain.CourseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByStatus(CourseStatus status);
    List<Course> findByTrainerId(Long trainerId);
    List<Course> findByTeamId(String teamId);
    List<Course> findByStatusAndTeamId(CourseStatus status, String teamId);

    @Query("SELECT c FROM Course c WHERE (:status IS NULL OR c.status = :status) " +
           "AND (:category IS NULL OR LOWER(c.category) = LOWER(:category)) " +
           "AND (:teamId IS NULL OR c.teamId = :teamId) " +
           "AND (:query IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "     OR LOWER(c.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Course> searchCourses(@Param("query") String query,
                               @Param("category") String category,
                               @Param("status") CourseStatus status,
                               @Param("teamId") String teamId);

    long countByStatus(CourseStatus status);
    long countByTeamId(String teamId);
}
