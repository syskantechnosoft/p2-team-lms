package com.example.lms.content.repository;

import com.example.lms.content.domain.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByModuleIdOrderByOrderIndexAsc(Long moduleId);
    List<Lesson> findByModuleIdIn(List<Long> moduleIds);
    int countByModuleId(Long moduleId);
    int countByModuleIdIn(List<Long> moduleIds);
    int countByModuleIdInAndMandatoryTrue(List<Long> moduleIds);
}
