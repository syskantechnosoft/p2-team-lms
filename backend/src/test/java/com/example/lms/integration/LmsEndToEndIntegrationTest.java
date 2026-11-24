package com.example.lms.integration;

import com.example.lms.common.dto.ApiResponse;
import com.example.lms.content.dto.*;
import com.example.lms.course.dto.CourseCreateRequest;
import com.example.lms.course.dto.CourseResponse;
import com.example.lms.enrolment.dto.*;
import com.example.lms.identity.dto.AuthResponse;
import com.example.lms.identity.dto.LoginRequest;
import com.example.lms.identity.dto.RegisterRequest;
import com.example.lms.notification.dto.AdminDashboardSummary;
import com.example.lms.notification.dto.NotificationResponse;
import com.example.lms.review.dto.CourseRatingSummary;
import com.example.lms.review.dto.ReviewCreateRequest;
import com.example.lms.review.dto.ReviewResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LmsEndToEndIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private static String trainerToken;
    private static String learnerToken;
    private static String adminToken;

    private static Long courseId;
    private static Long moduleId;
    private static Long lessonId;
    private static Long assessmentId;
    private static Long enrolmentId;

    private String getBaseUrl() {
        return "http://localhost:" + port + "/api/v1";
    }

    private HttpHeaders createHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (token != null) {
            headers.setBearerAuth(token);
        }
        return headers;
    }

    @Test
    @Order(1)
    @DisplayName("1. User Registration: Register Admin, Trainer, and Learner")
    void testRegisterUsers() {
        // Register Admin
        RegisterRequest adminReq = new RegisterRequest("admin_it", "admin_it@lms.com", "AdminPass123!", "Admin User", "ROLE_ADMIN", "team-1");
        ResponseEntity<ApiResponse<AuthResponse>> adminResp = restTemplate.exchange(
                getBaseUrl() + "/auth/register",
                HttpMethod.POST,
                new HttpEntity<>(adminReq),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, adminResp.getStatusCode());
        assertNotNull(adminResp.getBody().getData().getToken());
        adminToken = adminResp.getBody().getData().getToken();

        // Register Trainer
        RegisterRequest trainerReq = new RegisterRequest("trainer_it", "trainer_it@lms.com", "TrainerPass123!", "Trainer Jane", "ROLE_TRAINER", "team-1");
        ResponseEntity<ApiResponse<AuthResponse>> trainerResp = restTemplate.exchange(
                getBaseUrl() + "/auth/register",
                HttpMethod.POST,
                new HttpEntity<>(trainerReq),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, trainerResp.getStatusCode());
        trainerToken = trainerResp.getBody().getData().getToken();

        // Register Learner
        RegisterRequest learnerReq = new RegisterRequest("learner_it", "learner_it@lms.com", "LearnerPass123!", "Learner Bob", "ROLE_LEARNER", "team-1");
        ResponseEntity<ApiResponse<AuthResponse>> learnerResp = restTemplate.exchange(
                getBaseUrl() + "/auth/register",
                HttpMethod.POST,
                new HttpEntity<>(learnerReq),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, learnerResp.getStatusCode());
        learnerToken = learnerResp.getBody().getData().getToken();
    }

    @Test
    @Order(2)
    @DisplayName("2. User Authentication: Login and issue JWT")
    void testLogin() {
        LoginRequest loginReq = new LoginRequest("learner_it", "LearnerPass123!");
        ResponseEntity<ApiResponse<AuthResponse>> loginResp = restTemplate.exchange(
                getBaseUrl() + "/auth/login",
                HttpMethod.POST,
                new HttpEntity<>(loginReq),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, loginResp.getStatusCode());
        assertNotNull(loginResp.getBody().getData().getToken());
    }

    @Test
    @Order(3)
    @DisplayName("3. Course Authoring: Trainer creates and publishes course")
    void testCreateAndPublishCourse() {
        CourseCreateRequest courseReq = new CourseCreateRequest(
                "Full Stack Next.js & Spring Boot",
                "Learn enterprise monolithic architecture",
                "Web Development",
                "Java & JS Basics",
                "Build scalable applications",
                "team-1"
        );

        // Create Course
        HttpEntity<CourseCreateRequest> createEntity = new HttpEntity<>(courseReq, createHeaders(trainerToken));
        ResponseEntity<ApiResponse<CourseResponse>> createResp = restTemplate.exchange(
                getBaseUrl() + "/courses",
                HttpMethod.POST,
                createEntity,
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, createResp.getStatusCode());
        courseId = createResp.getBody().getData().getId();
        assertEquals("DRAFT", createResp.getBody().getData().getStatus());

        // Publish Course
        HttpEntity<Void> publishEntity = new HttpEntity<>(createHeaders(trainerToken));
        ResponseEntity<ApiResponse<CourseResponse>> publishResp = restTemplate.exchange(
                getBaseUrl() + "/courses/" + courseId + "/publish",
                HttpMethod.PATCH,
                publishEntity,
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, publishResp.getStatusCode());
        assertEquals("PUBLISHED", publishResp.getBody().getData().getStatus());
    }

    @Test
    @Order(4)
    @DisplayName("4. Curriculum Creation: Trainer adds Module, Lessons and Assessment")
    void testCurriculumAndAssessment() {
        // Add Module
        ModuleCreateRequest modReq = new ModuleCreateRequest("Architecture Module", "Core concepts", 1);
        ResponseEntity<ApiResponse<ModuleResponse>> modResp = restTemplate.exchange(
                getBaseUrl() + "/courses/" + courseId + "/modules",
                HttpMethod.POST,
                new HttpEntity<>(modReq, createHeaders(trainerToken)),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, modResp.getStatusCode());
        moduleId = modResp.getBody().getData().getId();

        // Add Lesson
        LessonCreateRequest lessonReq = new LessonCreateRequest("Architecture Overview", "ARTICLE", "https://spring.io", "Overview body", 20, 1, true);
        ResponseEntity<ApiResponse<LessonResponse>> lessonResp = restTemplate.exchange(
                getBaseUrl() + "/modules/" + moduleId + "/lessons",
                HttpMethod.POST,
                new HttpEntity<>(lessonReq, createHeaders(trainerToken)),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, lessonResp.getStatusCode());
        lessonId = lessonResp.getBody().getData().getId();

        // Add Assessment
        QuestionDto q1 = new QuestionDto(null, "What is Spring Boot?", "Framework", "OS", "DB", "Hardware", "A", 10);
        AssessmentCreateRequest assessReq = new AssessmentCreateRequest("Course Quiz", "Final test", 70, 20, List.of(q1));
        ResponseEntity<ApiResponse<AssessmentResponse>> assessResp = restTemplate.exchange(
                getBaseUrl() + "/courses/" + courseId + "/assessments",
                HttpMethod.POST,
                new HttpEntity<>(assessReq, createHeaders(trainerToken)),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, assessResp.getStatusCode());
        assessmentId = assessResp.getBody().getData().getId();
    }

    @Test
    @Order(5)
    @DisplayName("5. Learner Workflow: Browse Catalogue, Enrol and Check Duplicate Conflict")
    void testCatalogueAndEnrolment() {
        // Browse Catalogue
        ResponseEntity<ApiResponse<List<CourseResponse>>> catalogueResp = restTemplate.exchange(
                getBaseUrl() + "/courses",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, catalogueResp.getStatusCode());
        assertTrue(catalogueResp.getBody().getData().size() >= 1);

        // Enrol in Course
        EnrolmentRequest enrolReq = new EnrolmentRequest("team-1");
        ResponseEntity<ApiResponse<EnrolmentResponse>> enrolResp = restTemplate.exchange(
                getBaseUrl() + "/courses/" + courseId + "/enrolments",
                HttpMethod.POST,
                new HttpEntity<>(enrolReq, createHeaders(learnerToken)),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, enrolResp.getStatusCode());
        enrolmentId = enrolResp.getBody().getData().getId();

        // Duplicate enrolment should return HTTP 409 CONFLICT
        ResponseEntity<String> dupResp = restTemplate.exchange(
                getBaseUrl() + "/courses/" + courseId + "/enrolments",
                HttpMethod.POST,
                new HttpEntity<>(enrolReq, createHeaders(learnerToken)),
                String.class
        );
        assertEquals(HttpStatus.CONFLICT, dupResp.getStatusCode());
    }

    @Test
    @Order(6)
    @DisplayName("6. Study & Assessment: Mark Progress, Submit Assessment and Review Course")
    void testStudyAssessmentAndReview() {
        // Mark lesson completed
        ProgressUpdateRequest progressReq = new ProgressUpdateRequest("COMPLETED");
        ResponseEntity<ApiResponse<ProgressResponse>> progressResp = restTemplate.exchange(
                getBaseUrl() + "/lessons/" + lessonId + "/progress",
                HttpMethod.POST,
                new HttpEntity<>(progressReq, createHeaders(learnerToken)),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, progressResp.getStatusCode());

        // Submit quiz attempt
        // We know question 1 answer is "A"
        ResponseEntity<ApiResponse<AssessmentResponse>> assessResp = restTemplate.exchange(
                getBaseUrl() + "/courses/" + courseId + "/assessments",
                HttpMethod.GET,
                new HttpEntity<>(createHeaders(learnerToken)),
                new ParameterizedTypeReference<>() {}
        );
        Long qId = assessResp.getBody().getData().getQuestions().get(0).getId();

        AttemptSubmitRequest attemptReq = new AttemptSubmitRequest(Map.of(qId, "A"));
        ResponseEntity<ApiResponse<AttemptResponse>> attemptResp = restTemplate.exchange(
                getBaseUrl() + "/assessments/" + assessmentId + "/attempts",
                HttpMethod.POST,
                new HttpEntity<>(attemptReq, createHeaders(learnerToken)),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, attemptResp.getStatusCode());
        assertTrue(attemptResp.getBody().getData().isPassed());

        // Submit Course Review
        ReviewCreateRequest reviewReq = new ReviewCreateRequest(5, "Incredible comprehensive learning experience!");
        ResponseEntity<ApiResponse<ReviewResponse>> reviewResp = restTemplate.exchange(
                getBaseUrl() + "/enrolments/" + enrolmentId + "/reviews",
                HttpMethod.POST,
                new HttpEntity<>(reviewReq, createHeaders(learnerToken)),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, reviewResp.getStatusCode());
        assertEquals(5, reviewResp.getBody().getData().getRating());

        // Duplicate review should return HTTP 409 CONFLICT
        ResponseEntity<String> dupReviewResp = restTemplate.exchange(
                getBaseUrl() + "/enrolments/" + enrolmentId + "/reviews",
                HttpMethod.POST,
                new HttpEntity<>(reviewReq, createHeaders(learnerToken)),
                String.class
        );
        assertEquals(HttpStatus.CONFLICT, dupReviewResp.getStatusCode());
    }

    @Test
    @Order(7)
    @DisplayName("7. In-App Notifications: Verify Event Alerts Received")
    void testNotifications() {
        ResponseEntity<ApiResponse<List<NotificationResponse>>> notifResp = restTemplate.exchange(
                getBaseUrl() + "/notifications",
                HttpMethod.GET,
                new HttpEntity<>(createHeaders(learnerToken)),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, notifResp.getStatusCode());
        assertFalse(notifResp.getBody().getData().isEmpty());
    }

    @Test
    @Order(8)
    @DisplayName("8. Admin Reporting: Verify Metrics Dashboard Summary")
    void testAdminReporting() {
        ResponseEntity<ApiResponse<AdminDashboardSummary>> reportResp = restTemplate.exchange(
                getBaseUrl() + "/admin/reports/summary",
                HttpMethod.GET,
                new HttpEntity<>(createHeaders(adminToken)),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, reportResp.getStatusCode());
        AdminDashboardSummary summary = reportResp.getBody().getData();
        assertNotNull(summary);
        assertTrue(summary.getTotalUsers() >= 3);
        assertTrue(summary.getTotalCourses() >= 1);
        assertTrue(summary.getTotalEnrolments() >= 1);
    }
}
