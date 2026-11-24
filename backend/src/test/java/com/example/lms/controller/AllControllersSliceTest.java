package com.example.lms.controller;

import com.example.lms.common.dto.ApiResponse;
import com.example.lms.content.controller.ContentController;
import com.example.lms.content.dto.*;
import com.example.lms.content.service.ContentService;
import com.example.lms.course.controller.CourseController;
import com.example.lms.course.dto.CourseCreateRequest;
import com.example.lms.course.dto.CourseResponse;
import com.example.lms.course.dto.CourseUpdateRequest;
import com.example.lms.course.service.CourseService;
import com.example.lms.enrolment.controller.AssessmentController;
import com.example.lms.enrolment.controller.EnrolmentController;
import com.example.lms.enrolment.dto.*;
import com.example.lms.enrolment.service.EnrolmentAssessmentService;
import com.example.lms.identity.controller.AuthController;
import com.example.lms.identity.controller.UserController;
import com.example.lms.identity.dto.*;
import com.example.lms.identity.service.IdentityService;
import com.example.lms.notification.controller.AdminReportController;
import com.example.lms.notification.controller.NotificationController;
import com.example.lms.notification.dto.AdminDashboardSummary;
import com.example.lms.notification.dto.NotificationResponse;
import com.example.lms.notification.service.NotificationReportingService;
import com.example.lms.review.controller.AdminReviewController;
import com.example.lms.review.controller.ReviewController;
import com.example.lms.review.dto.CourseRatingSummary;
import com.example.lms.review.dto.ReviewCreateRequest;
import com.example.lms.review.dto.ReviewModerationRequest;
import com.example.lms.review.dto.ReviewResponse;
import com.example.lms.review.service.ReviewService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AllControllersSliceTest {

    @Mock private IdentityService identityService;
    @Mock private CourseService courseService;
    @Mock private ContentService contentService;
    @Mock private EnrolmentAssessmentService enrolmentService;
    @Mock private ReviewService reviewService;
    @Mock private NotificationReportingService notificationService;

    @InjectMocks private AuthController authController;
    @InjectMocks private UserController userController;
    @InjectMocks private CourseController courseController;
    @InjectMocks private ContentController contentController;
    @InjectMocks private EnrolmentController enrolmentController;
    @InjectMocks private AssessmentController assessmentController;
    @InjectMocks private ReviewController reviewController;
    @InjectMocks private AdminReviewController adminReviewController;
    @InjectMocks private NotificationController notificationController;
    @InjectMocks private AdminReportController adminReportController;

    @Test
    @DisplayName("Test AuthController endpoints")
    void testAuthController() {
        AuthResponse auth = new AuthResponse("tok", 1L, "u", "e", "f", "t", Set.of("ROLE_LEARNER"));
        when(identityService.register(any())).thenReturn(auth);
        when(identityService.login(any())).thenReturn(auth);

        ResponseEntity<ApiResponse<AuthResponse>> regResp = authController.register(new RegisterRequest("u", "e", "p", "f", "ROLE_LEARNER", "t"));
        assertEquals(HttpStatus.CREATED, regResp.getStatusCode());

        ResponseEntity<ApiResponse<AuthResponse>> logResp = authController.login(new LoginRequest("u", "p"));
        assertEquals(HttpStatus.OK, logResp.getStatusCode());
    }

    @Test
    @DisplayName("Test UserController endpoints")
    void testUserController() {
        UserProfileResponse prof = new UserProfileResponse(1L, "t", "u", "e", "f", "ACTIVE", Set.of("ROLE_LEARNER"), Instant.now());
        when(identityService.getCurrentUserProfile()).thenReturn(prof);
        when(identityService.getAllUsers("t")).thenReturn(List.of(prof));
        when(identityService.assignRole(eq(1L), any())).thenReturn(prof);
        when(identityService.changeStatus(eq(1L), any())).thenReturn(prof);

        ResponseEntity<ApiResponse<UserProfileResponse>> meResp = userController.getCurrentUser();
        assertEquals(HttpStatus.OK, meResp.getStatusCode());

        ResponseEntity<ApiResponse<List<UserProfileResponse>>> allResp = userController.getAllUsers("t");
        assertEquals(1, allResp.getBody().getData().size());

        ResponseEntity<ApiResponse<UserProfileResponse>> roleResp = userController.assignRole(1L, new AssignRoleRequest("ROLE_ADMIN"));
        assertEquals(HttpStatus.OK, roleResp.getStatusCode());

        ResponseEntity<ApiResponse<UserProfileResponse>> statusResp = userController.changeStatus(1L, new ChangeStatusRequest("SUSPENDED"));
        assertEquals(HttpStatus.OK, statusResp.getStatusCode());
    }

    @Test
    @DisplayName("Test CourseController endpoints")
    void testCourseController() {
        CourseResponse c = new CourseResponse(1L, "t", 2L, "trainer", "title", "desc", "cat", "DRAFT", "pre", "obj", Instant.now(), Instant.now());
        when(courseService.searchCourses(any(), any(), any(), any())).thenReturn(List.of(c));
        when(courseService.getCourseById(1L)).thenReturn(c);
        when(courseService.createCourse(any())).thenReturn(c);
        when(courseService.updateCourse(eq(1L), any())).thenReturn(c);
        when(courseService.publishCourse(1L)).thenReturn(c);
        when(courseService.archiveCourse(1L)).thenReturn(c);

        assertEquals(1, courseController.searchCourses(null, null, null, null).getBody().getData().size());
        assertEquals(HttpStatus.OK, courseController.getCourseById(1L).getStatusCode());
        assertEquals(HttpStatus.CREATED, courseController.createCourse(new CourseCreateRequest()).getStatusCode());
        assertEquals(HttpStatus.OK, courseController.updateCourse(1L, new CourseUpdateRequest()).getStatusCode());
        assertEquals(HttpStatus.OK, courseController.publishCourse(1L).getStatusCode());
        assertEquals(HttpStatus.OK, courseController.archiveCourse(1L).getStatusCode());
    }

    @Test
    @DisplayName("Test ContentController endpoints")
    void testContentController() {
        ModuleResponse m = new ModuleResponse(1L, 10L, "M", "D", 1, Instant.now());
        LessonResponse l = new LessonResponse(2L, 1L, "L", "ART", "url", "body", 10, 1, true, false, Instant.now());
        CourseContentResponse ccr = new CourseContentResponse(10L, "C", 1, 1, 0, List.of(m));
        ProgressResponse pr = new ProgressResponse(2L, 10L, "COMPLETED", 100.0, Instant.now());

        when(contentService.createModule(eq(10L), any())).thenReturn(m);
        when(contentService.addLesson(eq(1L), any())).thenReturn(l);
        when(contentService.getCourseContent(10L)).thenReturn(ccr);
        when(contentService.updateLessonProgress(eq(2L), any())).thenReturn(pr);

        assertEquals(HttpStatus.CREATED, contentController.createModule(10L, new ModuleCreateRequest()).getStatusCode());
        assertEquals(HttpStatus.CREATED, contentController.addLesson(1L, new LessonCreateRequest()).getStatusCode());
        assertEquals(HttpStatus.OK, contentController.getCourseContent(10L).getStatusCode());
        assertEquals(HttpStatus.OK, contentController.updateProgress(2L, new ProgressUpdateRequest()).getStatusCode());
    }

    @Test
    @DisplayName("Test EnrolmentController and AssessmentController endpoints")
    void testEnrolmentAndAssessmentControllers() {
        EnrolmentResponse er = new EnrolmentResponse(1L, "t", 2L, "L", 10L, "C", "ACTIVE", 0, Instant.now(), null);
        when(enrolmentService.enrolLearner(eq(10L), any())).thenReturn(er);
        when(enrolmentService.getMyEnrolments()).thenReturn(List.of(er));
        when(enrolmentService.getCourseEnrolments(10L)).thenReturn(List.of(er));
        when(enrolmentService.getEnrolment(1L)).thenReturn(er);

        assertEquals(HttpStatus.CREATED, enrolmentController.enrolCourse(10L, new EnrolmentRequest()).getStatusCode());
        assertEquals(1, enrolmentController.getMyEnrolments().getBody().getData().size());
        assertEquals(1, enrolmentController.getCourseEnrolments(10L).getBody().getData().size());
        assertEquals(HttpStatus.OK, enrolmentController.getEnrolmentById(1L).getStatusCode());

        AssessmentResponse ar = new AssessmentResponse(1L, 10L, "A", "D", 70, 30, List.of(), Instant.now());
        AttemptResponse att = new AttemptResponse(1L, 1L, 2L, 80, 100, 80.0, true, "PASSED", Instant.now());
        when(enrolmentService.createAssessment(eq(10L), any())).thenReturn(ar);
        when(enrolmentService.getAssessmentByCourseId(10L)).thenReturn(ar);
        when(enrolmentService.submitAttempt(eq(1L), any())).thenReturn(att);
        when(enrolmentService.getMyAttempts(1L)).thenReturn(List.of(att));

        assertEquals(HttpStatus.CREATED, assessmentController.createAssessment(10L, new AssessmentCreateRequest()).getStatusCode());
        assertEquals(HttpStatus.OK, assessmentController.getAssessment(10L).getStatusCode());
        assertEquals(HttpStatus.CREATED, assessmentController.submitAttempt(1L, new AttemptSubmitRequest()).getStatusCode());
        assertEquals(1, assessmentController.getMyAttempts(1L).getBody().getData().size());
    }

    @Test
    @DisplayName("Test Review and Moderation Controller endpoints")
    void testReviewControllers() {
        ReviewResponse rr = new ReviewResponse(1L, "t", 2L, 10L, 3L, "L", 5, "Ex", "APPROVED", Instant.now());
        when(reviewService.createReview(eq(2L), any())).thenReturn(rr);
        when(reviewService.getCourseReviews(10L)).thenReturn(List.of(rr));
        when(reviewService.getCourseRatingSummary(10L)).thenReturn(new CourseRatingSummary(10L, 5.0, 1, Map.of(5, 1L)));
        when(reviewService.getPendingReviews()).thenReturn(List.of(rr));
        when(reviewService.moderateReview(eq(1L), any())).thenReturn(rr);

        assertEquals(HttpStatus.CREATED, reviewController.createReview(2L, new ReviewCreateRequest(5, "c")).getStatusCode());
        assertEquals(1, reviewController.getCourseReviews(10L).getBody().getData().size());
        assertEquals(5.0, reviewController.getRatingSummary(10L).getBody().getData().getAverageRating());

        assertEquals(1, adminReviewController.getPendingReviews().getBody().getData().size());
        assertEquals(HttpStatus.OK, adminReviewController.moderateReview(1L, new ReviewModerationRequest("APPROVED")).getStatusCode());
    }

    @Test
    @DisplayName("Test Notification and AdminReport Controller endpoints")
    void testNotificationAndReportControllers() {
        NotificationResponse nr = new NotificationResponse(1L, 2L, "T", "M", "SYSTEM", false, Instant.now());
        when(notificationService.getMyNotifications()).thenReturn(List.of(nr));
        when(notificationService.markAsRead(1L)).thenReturn(nr);
        when(notificationService.getUnreadCount()).thenReturn(5L);

        assertEquals(1, notificationController.getMyNotifications().getBody().getData().size());
        assertEquals(HttpStatus.OK, notificationController.markAsRead(1L).getStatusCode());
        assertEquals(HttpStatus.OK, notificationController.markAllAsRead().getStatusCode());
        assertEquals(5L, notificationController.getUnreadCount().getBody().getData().get("unreadCount"));

        AdminDashboardSummary summary = new AdminDashboardSummary(10, 5, 4, 1, 0, 20, 10, 10, 8, 2, 4.5, "all");
        when(notificationService.getDashboardSummary(any())).thenReturn(summary);

        assertEquals(HttpStatus.OK, adminReportController.getSummaryMetrics("all").getStatusCode());
        assertEquals(10, adminReportController.getSummaryMetrics("all").getBody().getData().getTotalUsers());
    }
}
