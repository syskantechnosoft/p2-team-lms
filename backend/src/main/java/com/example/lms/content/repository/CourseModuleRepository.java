package com.example.lms.content.repository;

import com.example.lms.content.domain.CourseModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {
    List<CourseModule> findByCourseIdOrderByOrderIndexAsc(Long courseId);
    int countByCourseId(Long courseId);
    void deleteByCourseId(Long courseId);
}
