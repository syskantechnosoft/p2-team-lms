package com.example.lms.enrolment.service;

import com.example.lms.common.exception.BadRequestException;
import com.example.lms.common.exception.ConflictException;
import com.example.lms.common.exception.ForbiddenException;
import com.example.lms.common.exception.ResourceNotFoundException;
import com.example.lms.common.security.UserPrincipal;
import com.example.lms.course.domain.Course;
import com.example.lms.course.domain.CourseStatus;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.enrolment.domain.*;
import com.example.lms.enrolment.dto.*;
import com.example.lms.enrolment.repository.AssessmentAttemptRepository;
import com.example.lms.enrolment.repository.AssessmentRepository;
import com.example.lms.enrolment.repository.EnrolmentRepository;
import com.example.lms.identity.domain.User;
import com.example.lms.identity.repository.UserRepository;
import com.example.lms.notification.domain.Notification;
import com.example.lms.notification.repository.NotificationRepository;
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
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrolmentAssessmentServiceTest {

    @Mock
    private EnrolmentRepository enrolmentRepository;

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private AssessmentAttemptRepository attemptRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private EnrolmentAssessmentServiceImpl enrolmentService;

    private UserPrincipal learnerPrincipal;
    private Course publishedCourse;
    private Enrolment sampleEnrolment;
    private Assessment sampleAssessment;

    @BeforeEach
    void setUp() {
        learnerPrincipal = UserPrincipal.create(20L, "team-1", "alice", "alice@example.com", "pass", "Alice Learner", true, Set.of("ROLE_LEARNER"));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(learnerPrincipal, null, learnerPrincipal.getAuthorities())
        );

        publishedCourse = new Course("team-1", 5L, "Published Course", "Desc", "Category", "Prereqs", "Objectives");
        publishedCourse.setId(100L);
        publishedCourse.setStatus(CourseStatus.PUBLISHED);

        sampleEnrolment = new Enrolment("team-1", 20L, 100L);
        sampleEnrolment.setId(500L);

        sampleAssessment = new Assessment(100L, "Course Final Quiz", "Test knowledge", 70, 30);
        sampleAssessment.setId(600L);
        Question q1 = new Question(sampleAssessment, "What is 2+2?", "1", "2", "3", "4", "D", 10);
        q1.setId(1L);
        sampleAssessment.getQuestions().add(q1);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Should successfully enrol learner in a published course")
    void testEnrolLearner_Success() {
        EnrolmentRequest request = new EnrolmentRequest("team-1");

        when(courseRepository.findById(100L)).thenReturn(Optional.of(publishedCourse));
        when(enrolmentRepository.existsByTeamIdAndLearnerIdAndCourseId("team-1", 20L, 100L)).thenReturn(false);
        when(enrolmentRepository.save(any(Enrolment.class))).thenReturn(sampleEnrolment);
        when(userRepository.findById(20L)).thenReturn(Optional.of(new User("team-1", "alice", "alice@example.com", "pass", "Alice Learner")));

        EnrolmentResponse response = enrolmentService.enrolLearner(100L, request);

        assertNotNull(response);
        assertEquals(500L, response.getId());
        assertEquals("ACTIVE", response.getStatus());
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    @DisplayName("Should throw BadRequestException when enrolling in an unreleased draft course")
    void testEnrolLearner_NotPublished() {
        publishedCourse.setStatus(CourseStatus.DRAFT);
        when(courseRepository.findById(100L)).thenReturn(Optional.of(publishedCourse));

        assertThrows(BadRequestException.class, () -> enrolmentService.enrolLearner(100L, new EnrolmentRequest()));
    }

    @Test
    @DisplayName("Should throw ConflictException on duplicate enrolment")
    void testEnrolLearner_Duplicate() {
        when(courseRepository.findById(100L)).thenReturn(Optional.of(publishedCourse));
        when(enrolmentRepository.existsByTeamIdAndLearnerIdAndCourseId("team-1", 20L, 100L)).thenReturn(true);

        assertThrows(ConflictException.class, () -> enrolmentService.enrolLearner(100L, new EnrolmentRequest()));
    }

    @Test
    @DisplayName("Should return learner's enrolments")
    void testGetMyEnrolments() {
        when(enrolmentRepository.findByTeamIdAndLearnerId("team-1", 20L)).thenReturn(List.of(sampleEnrolment));
        when(courseRepository.findById(100L)).thenReturn(Optional.of(publishedCourse));
        when(userRepository.findById(20L)).thenReturn(Optional.of(new User("team-1", "alice", "alice@example.com", "pass", "Alice Learner")));

        List<EnrolmentResponse> enrolments = enrolmentService.getMyEnrolments();

        assertNotNull(enrolments);
        assertEquals(1, enrolments.size());
    }

    @Test
    @DisplayName("Should create assessment for course by trainer")
    void testCreateAssessment_Success() {
        UserPrincipal trainerUser = UserPrincipal.create(5L, "team-1", "trainer_bob", "bob@example.com", "pass", "Bob Trainer", true, Set.of("ROLE_TRAINER"));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(trainerUser, null, trainerUser.getAuthorities())
        );

        QuestionDto qDto = new QuestionDto(null, "Question?", "A", "B", "C", "D", "A", 10);
        AssessmentCreateRequest request = new AssessmentCreateRequest("Quiz", "Desc", 70, 30, List.of(qDto));

        when(courseRepository.findById(100L)).thenReturn(Optional.of(publishedCourse));
        when(assessmentRepository.save(any(Assessment.class))).thenReturn(sampleAssessment);

        AssessmentResponse response = enrolmentService.createAssessment(100L, request);

        assertNotNull(response);
        assertEquals(600L, response.getId());
    }

    @Test
    @DisplayName("Should evaluate attempt and mark passed when score >= passing score")
    void testSubmitAttempt_Pass() {
        AttemptSubmitRequest request = new AttemptSubmitRequest(Map.of(1L, "D"));

        when(assessmentRepository.findById(600L)).thenReturn(Optional.of(sampleAssessment));
        when(enrolmentRepository.findByTeamIdAndLearnerIdAndCourseId("team-1", 20L, 100L)).thenReturn(Optional.of(sampleEnrolment));
        when(attemptRepository.save(any(AssessmentAttempt.class))).thenAnswer(i -> {
            AssessmentAttempt att = i.getArgument(0);
            att.setId(700L);
            return att;
        });

        AttemptResponse response = enrolmentService.submitAttempt(600L, request);

        assertNotNull(response);
        assertTrue(response.isPassed());
        assertEquals("PASSED", response.getStatus());
        assertEquals(10, response.getScore());
        assertEquals(100.0, response.getPercentage());
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    @DisplayName("Should throw ForbiddenException when learner is not enrolled in course")
    void testSubmitAttempt_NotEnrolled() {
        when(assessmentRepository.findById(600L)).thenReturn(Optional.of(sampleAssessment));
        when(enrolmentRepository.findByTeamIdAndLearnerIdAndCourseId("team-1", 20L, 100L)).thenReturn(Optional.empty());

        assertThrows(ForbiddenException.class, () -> enrolmentService.submitAttempt(600L, new AttemptSubmitRequest()));
    }
}
