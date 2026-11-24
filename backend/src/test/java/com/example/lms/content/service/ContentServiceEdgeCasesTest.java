package com.example.lms.content.service;

import com.example.lms.common.exception.ForbiddenException;
import com.example.lms.common.security.UserPrincipal;
import com.example.lms.content.domain.CourseModule;
import com.example.lms.content.domain.LearnerProgress;
import com.example.lms.content.domain.Lesson;
import com.example.lms.content.domain.ProgressStatus;
import com.example.lms.content.dto.LessonCreateRequest;
import com.example.lms.content.dto.ModuleCreateRequest;
import com.example.lms.content.dto.ProgressUpdateRequest;
import com.example.lms.content.repository.CourseModuleRepository;
import com.example.lms.content.repository.LearnerProgressRepository;
import com.example.lms.content.repository.LessonRepository;
import com.example.lms.course.domain.Course;
import com.example.lms.course.repository.CourseRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContentServiceEdgeCasesTest {

    @Mock private CourseModuleRepository moduleRepository;
    @Mock private LessonRepository lessonRepository;
    @Mock private LearnerProgressRepository progressRepository;
    @Mock private CourseRepository courseRepository;

    @InjectMocks private ContentServiceImpl contentService;

    private UserPrincipal trainerPrincipal;
    private Course course;

    @BeforeEach
    void setUp() {
        trainerPrincipal = UserPrincipal.create(1L, "team-1", "trainer", "t@lms.com", "pass", "Trainer", true, Set.of("ROLE_TRAINER"));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(trainerPrincipal, null, trainerPrincipal.getAuthorities())
        );

        course = new Course("team-1", 1L, "C", "D", "Cat", "P", "O");
        course.setId(10L);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Should return 0 progress when no modules or no lessons exist")
    void testCalculateProgressEmpty() {
        when(moduleRepository.findByCourseIdOrderByOrderIndexAsc(10L)).thenReturn(Collections.emptyList());
        assertEquals(0.0, contentService.calculateCourseProgress(10L, 1L, "team-1"));

        CourseModule mod = new CourseModule(10L, "M", "D", 1);
        mod.setId(100L);
        when(moduleRepository.findByCourseIdOrderByOrderIndexAsc(10L)).thenReturn(List.of(mod));
        when(lessonRepository.findByModuleIdIn(List.of(100L))).thenReturn(Collections.emptyList());
        assertEquals(0.0, contentService.calculateCourseProgress(10L, 1L, "team-1"));
    }

    @Test
    @DisplayName("Should throw ForbiddenException when updating curriculum of course owned by another")
    void testForbiddenCurriculumModification() {
        course.setTrainerId(99L);
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));

        assertThrows(ForbiddenException.class, () -> contentService.createModule(10L, new ModuleCreateRequest("M", "D", 0)));
    }

    @Test
    @DisplayName("Should update existing progress record")
    void testUpdateExistingProgress() {
        Lesson lesson = new Lesson(100L, "L", "ART", "url", "body", 10, 1, true);
        lesson.setId(500L);
        CourseModule mod = new CourseModule(10L, "M", "D", 1);
        mod.setId(100L);

        when(lessonRepository.findById(500L)).thenReturn(Optional.of(lesson));
        when(moduleRepository.findById(100L)).thenReturn(Optional.of(mod));

        LearnerProgress existing = new LearnerProgress("team-1", 1L, 500L, ProgressStatus.IN_PROGRESS);
        when(progressRepository.findByTeamIdAndLearnerIdAndLessonId("team-1", 1L, 500L)).thenReturn(Optional.of(existing));

        when(moduleRepository.findByCourseIdOrderByOrderIndexAsc(10L)).thenReturn(List.of(mod));
        when(lessonRepository.findByModuleIdIn(List.of(100L))).thenReturn(List.of(lesson));
        when(progressRepository.countByTeamIdAndLearnerIdAndLessonIdInAndStatus("team-1", 1L, List.of(500L), ProgressStatus.COMPLETED)).thenReturn(1L);

        contentService.updateLessonProgress(500L, new ProgressUpdateRequest("INVALID_STATUS")); // defaults to COMPLETED

        assertEquals(ProgressStatus.COMPLETED, existing.getStatus());
    }
}
