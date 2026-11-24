package com.example.lms.content.service;

import com.example.lms.common.exception.ForbiddenException;
import com.example.lms.common.exception.ResourceNotFoundException;
import com.example.lms.common.security.UserPrincipal;
import com.example.lms.content.domain.CourseModule;
import com.example.lms.content.domain.LearnerProgress;
import com.example.lms.content.domain.Lesson;
import com.example.lms.content.domain.ProgressStatus;
import com.example.lms.content.dto.*;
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

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContentServiceTest {

    @Mock
    private CourseModuleRepository moduleRepository;

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private LearnerProgressRepository progressRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private ContentServiceImpl contentService;

    private UserPrincipal trainerPrincipal;
    private Course sampleCourse;
    private CourseModule sampleModule;
    private Lesson sampleLesson;

    @BeforeEach
    void setUp() {
        trainerPrincipal = UserPrincipal.create(5L, "team-1", "trainer_bob", "bob@example.com", "pass", "Bob Trainer", true, Set.of("ROLE_TRAINER"));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(trainerPrincipal, null, trainerPrincipal.getAuthorities())
        );

        sampleCourse = new Course("team-1", 5L, "Course Title", "Desc", "Category", "Prereqs", "Objectives");
        sampleCourse.setId(100L);

        sampleModule = new CourseModule(100L, "Module 1", "Desc", 1);
        sampleModule.setId(200L);

        sampleLesson = new Lesson(200L, "Lesson 1", "ARTICLE", "http://res", "Content body", 15, 1, true);
        sampleLesson.setId(300L);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Should create module successfully")
    void testCreateModule_Success() {
        ModuleCreateRequest request = new ModuleCreateRequest("Module 1", "Desc", 1);

        when(courseRepository.findById(100L)).thenReturn(Optional.of(sampleCourse));
        when(moduleRepository.save(any(CourseModule.class))).thenReturn(sampleModule);

        ModuleResponse response = contentService.createModule(100L, request);

        assertNotNull(response);
        assertEquals("Module 1", response.getTitle());
        verify(moduleRepository).save(any(CourseModule.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when course not found for module creation")
    void testCreateModule_CourseNotFound() {
        ModuleCreateRequest request = new ModuleCreateRequest("Module 1", "Desc", 1);
        when(courseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> contentService.createModule(999L, request));
    }

    @Test
    @DisplayName("Should add lesson to module successfully")
    void testAddLesson_Success() {
        LessonCreateRequest request = new LessonCreateRequest("Lesson 1", "ARTICLE", "http://res", "Body", 15, 1, true);

        when(moduleRepository.findById(200L)).thenReturn(Optional.of(sampleModule));
        when(courseRepository.findById(100L)).thenReturn(Optional.of(sampleCourse));
        when(lessonRepository.save(any(Lesson.class))).thenReturn(sampleLesson);

        LessonResponse response = contentService.addLesson(200L, request);

        assertNotNull(response);
        assertEquals("Lesson 1", response.getTitle());
        verify(lessonRepository).save(any(Lesson.class));
    }

    @Test
    @DisplayName("Should get complete course content tree")
    void testGetCourseContent_Success() {
        when(courseRepository.findById(100L)).thenReturn(Optional.of(sampleCourse));
        when(moduleRepository.findByCourseIdOrderByOrderIndexAsc(100L)).thenReturn(List.of(sampleModule));
        when(lessonRepository.findByModuleIdIn(List.of(200L))).thenReturn(List.of(sampleLesson));

        CourseContentResponse response = contentService.getCourseContent(100L);

        assertNotNull(response);
        assertEquals(100L, response.getCourseId());
        assertEquals(1, response.getTotalModules());
        assertEquals(1, response.getTotalLessons());
        assertEquals(1, response.getModules().size());
    }

    @Test
    @DisplayName("Should update lesson progress to completed")
    void testUpdateLessonProgress_Success() {
        ProgressUpdateRequest request = new ProgressUpdateRequest("COMPLETED");

        when(lessonRepository.findById(300L)).thenReturn(Optional.of(sampleLesson));
        when(moduleRepository.findById(200L)).thenReturn(Optional.of(sampleModule));
        when(progressRepository.findByTeamIdAndLearnerIdAndLessonId("team-1", 5L, 300L)).thenReturn(Optional.empty());
        when(progressRepository.save(any(LearnerProgress.class))).thenAnswer(i -> i.getArgument(0));

        when(moduleRepository.findByCourseIdOrderByOrderIndexAsc(100L)).thenReturn(List.of(sampleModule));
        when(lessonRepository.findByModuleIdIn(List.of(200L))).thenReturn(List.of(sampleLesson));
        when(progressRepository.countByTeamIdAndLearnerIdAndLessonIdInAndStatus("team-1", 5L, List.of(300L), ProgressStatus.COMPLETED)).thenReturn(1L);

        ProgressResponse response = contentService.updateLessonProgress(300L, request);

        assertNotNull(response);
        assertEquals("COMPLETED", response.getStatus());
        assertEquals(100.0, response.getCourseProgressPercent());
    }

    @Test
    @DisplayName("Should calculate course progress accurately")
    void testCalculateCourseProgress() {
        when(moduleRepository.findByCourseIdOrderByOrderIndexAsc(100L)).thenReturn(List.of(sampleModule));
        when(lessonRepository.findByModuleIdIn(List.of(200L))).thenReturn(List.of(sampleLesson));
        when(progressRepository.countByTeamIdAndLearnerIdAndLessonIdInAndStatus("team-1", 5L, List.of(300L), ProgressStatus.COMPLETED)).thenReturn(1L);

        double progress = contentService.calculateCourseProgress(100L, 5L, "team-1");
        assertEquals(100.0, progress);
    }
}
