package com.example.lms.course.service;

import com.example.lms.common.exception.BadRequestException;
import com.example.lms.common.exception.ForbiddenException;
import com.example.lms.common.exception.ResourceNotFoundException;
import com.example.lms.common.security.UserPrincipal;
import com.example.lms.course.domain.Course;
import com.example.lms.course.domain.CourseStatus;
import com.example.lms.course.dto.CourseCreateRequest;
import com.example.lms.course.dto.CourseResponse;
import com.example.lms.course.dto.CourseUpdateRequest;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.identity.domain.User;
import com.example.lms.identity.repository.UserRepository;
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
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CourseServiceImpl courseService;

    private UserPrincipal trainerPrincipal;
    private Course sampleCourse;

    @BeforeEach
    void setUp() {
        trainerPrincipal = UserPrincipal.create(5L, "team-1", "trainer_bob", "bob@example.com", "pass", "Bob Trainer", true, Set.of("ROLE_TRAINER"));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(trainerPrincipal, null, trainerPrincipal.getAuthorities())
        );

        sampleCourse = new Course("team-1", 5L, "Java & Spring Boot", "Comprehensive Guide", "Tech", "Java Basics", "Build APIs");
        sampleCourse.setId(100L);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Should create course successfully")
    void testCreateCourse_Success() {
        CourseCreateRequest request = new CourseCreateRequest("Java & Spring Boot", "Comprehensive Guide", "Tech", "Java Basics", "Build APIs", "team-1");

        when(courseRepository.save(any(Course.class))).thenReturn(sampleCourse);
        when(userRepository.findById(5L)).thenReturn(Optional.of(new User("team-1", "trainer_bob", "bob@example.com", "pass", "Bob Trainer")));

        CourseResponse response = courseService.createCourse(request);

        assertNotNull(response);
        assertEquals("Java & Spring Boot", response.getTitle());
        assertEquals("DRAFT", response.getStatus());
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    @DisplayName("Should update course when caller is the owning trainer")
    void testUpdateCourse_Success() {
        CourseUpdateRequest request = new CourseUpdateRequest("Updated Title", "Updated Desc", "Tech", "Prereqs", "Objectives");

        when(courseRepository.findById(100L)).thenReturn(Optional.of(sampleCourse));
        when(courseRepository.save(any(Course.class))).thenReturn(sampleCourse);
        when(userRepository.findById(5L)).thenReturn(Optional.of(new User("team-1", "trainer_bob", "bob@example.com", "pass", "Bob Trainer")));

        CourseResponse response = courseService.updateCourse(100L, request);

        assertNotNull(response);
        assertEquals("Updated Title", sampleCourse.getTitle());
    }

    @Test
    @DisplayName("Should throw ForbiddenException when updating another trainer's course")
    void testUpdateCourse_NotOwner() {
        sampleCourse.setTrainerId(99L); // owned by someone else
        CourseUpdateRequest request = new CourseUpdateRequest("Updated Title", "Updated Desc", "Tech", "Prereqs", "Objectives");

        when(courseRepository.findById(100L)).thenReturn(Optional.of(sampleCourse));

        assertThrows(ForbiddenException.class, () -> courseService.updateCourse(100L, request));
    }

    @Test
    @DisplayName("Should publish draft course successfully")
    void testPublishCourse_Success() {
        when(courseRepository.findById(100L)).thenReturn(Optional.of(sampleCourse));
        when(courseRepository.save(any(Course.class))).thenReturn(sampleCourse);

        CourseResponse response = courseService.publishCourse(100L);

        assertNotNull(response);
        assertEquals(CourseStatus.PUBLISHED, sampleCourse.getStatus());
    }

    @Test
    @DisplayName("Should throw BadRequestException when attempting to publish archived course")
    void testPublishCourse_Archived() {
        sampleCourse.setStatus(CourseStatus.ARCHIVED);
        when(courseRepository.findById(100L)).thenReturn(Optional.of(sampleCourse));

        assertThrows(BadRequestException.class, () -> courseService.publishCourse(100L));
    }

    @Test
    @DisplayName("Should archive course successfully")
    void testArchiveCourse_Success() {
        when(courseRepository.findById(100L)).thenReturn(Optional.of(sampleCourse));
        when(courseRepository.save(any(Course.class))).thenReturn(sampleCourse);

        CourseResponse response = courseService.archiveCourse(100L);

        assertNotNull(response);
        assertEquals(CourseStatus.ARCHIVED, sampleCourse.getStatus());
    }

    @Test
    @DisplayName("Should get course by ID")
    void testGetCourseById_Success() {
        when(courseRepository.findById(100L)).thenReturn(Optional.of(sampleCourse));

        CourseResponse response = courseService.getCourseById(100L);

        assertNotNull(response);
        assertEquals(100L, response.getId());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when course not found")
    void testGetCourseById_NotFound() {
        when(courseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> courseService.getCourseById(999L));
    }

    @Test
    @DisplayName("Should search courses")
    void testSearchCourses() {
        when(courseRepository.searchCourses("Java", "Tech", CourseStatus.PUBLISHED, "team-1"))
                .thenReturn(List.of(sampleCourse));

        List<CourseResponse> results = courseService.searchCourses("Java", "Tech", "PUBLISHED", "team-1");

        assertNotNull(results);
        assertEquals(1, results.size());
    }

    @Test
    @DisplayName("Should get trainer's courses")
    void testGetTrainerCourses() {
        when(courseRepository.findByTrainerId(5L)).thenReturn(List.of(sampleCourse));

        List<CourseResponse> results = courseService.getTrainerCourses(5L);

        assertNotNull(results);
        assertEquals(1, results.size());
    }
}
