package com.example.lms;

import com.example.lms.common.exception.FieldErrorItem;
import com.example.lms.content.domain.CourseModule;
import com.example.lms.content.domain.LearnerProgress;
import com.example.lms.content.domain.Lesson;
import com.example.lms.content.domain.ProgressStatus;
import com.example.lms.content.dto.*;
import com.example.lms.course.domain.Course;
import com.example.lms.course.domain.CourseStatus;
import com.example.lms.course.dto.CourseCreateRequest;
import com.example.lms.course.dto.CourseResponse;
import com.example.lms.course.dto.CourseUpdateRequest;
import com.example.lms.enrolment.domain.*;
import com.example.lms.enrolment.dto.*;
import com.example.lms.identity.domain.AccountStatus;
import com.example.lms.identity.domain.Role;
import com.example.lms.identity.domain.RoleName;
import com.example.lms.identity.domain.User;
import com.example.lms.identity.dto.*;
import com.example.lms.notification.domain.Notification;
import com.example.lms.notification.domain.NotificationType;
import com.example.lms.notification.dto.AdminDashboardSummary;
import com.example.lms.notification.dto.NotificationResponse;
import com.example.lms.review.domain.Review;
import com.example.lms.review.domain.ReviewModerationStatus;
import com.example.lms.review.dto.CourseRatingSummary;
import com.example.lms.review.dto.ReviewCreateRequest;
import com.example.lms.review.dto.ReviewModerationRequest;
import com.example.lms.review.dto.ReviewResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DomainAndDtoTest {

    @Test
    @DisplayName("Test User, Role, and Identity DTOs")
    void testIdentityDomainAndDtos() {
        Role r = new Role();
        r.setId(1L);
        r.setName(RoleName.ROLE_ADMIN);
        r.setDescription("Desc");
        assertEquals(1L, r.getId());
        assertEquals(RoleName.ROLE_ADMIN, r.getName());
        assertEquals("Desc", r.getDescription());

        User u = new User();
        u.setId(2L);
        u.setTeamId("team-2");
        u.setUsername("user2");
        u.setEmail("u2@lms.com");
        u.setPasswordHash("hash");
        u.setFullName("User Two");
        u.setStatus(AccountStatus.ACTIVE);
        u.setRoles(Set.of(r));
        u.setCreatedAt(Instant.now());
        u.setUpdatedAt(Instant.now());
        u.preUpdate();

        assertEquals(2L, u.getId());
        assertEquals("team-2", u.getTeamId());
        assertEquals("user2", u.getUsername());
        assertEquals("u2@lms.com", u.getEmail());
        assertEquals("hash", u.getPasswordHash());
        assertEquals("User Two", u.getFullName());
        assertEquals(AccountStatus.ACTIVE, u.getStatus());
        assertEquals(1, u.getRoles().size());
        assertNotNull(u.getCreatedAt());
        assertNotNull(u.getUpdatedAt());

        UserProfileResponse up = new UserProfileResponse();
        up.setId(2L);
        up.setTeamId("team-2");
        up.setUsername("u2");
        up.setEmail("e2");
        up.setFullName("f2");
        up.setStatus("ACTIVE");
        up.setRoles(Set.of("ROLE_ADMIN"));
        up.setCreatedAt(Instant.now());
        assertEquals(2L, up.getId());
        assertEquals("team-2", up.getTeamId());
        assertEquals("u2", up.getUsername());
        assertEquals("e2", up.getEmail());
        assertEquals("f2", up.getFullName());
        assertEquals("ACTIVE", up.getStatus());

        AssignRoleRequest arr = new AssignRoleRequest();
        arr.setRole("ROLE_ADMIN");
        assertEquals("ROLE_ADMIN", arr.getRole());

        ChangeStatusRequest csr = new ChangeStatusRequest();
        csr.setStatus("INACTIVE");
        assertEquals("INACTIVE", csr.getStatus());

        UpdateProfileRequest upr = new UpdateProfileRequest();
        upr.setFullName("New Name");
        assertEquals("New Name", upr.getFullName());

        LoginRequest lr = new LoginRequest();
        lr.setUsernameOrEmail("user");
        lr.setPassword("pass");
        assertEquals("user", lr.getUsernameOrEmail());
        assertEquals("pass", lr.getPassword());

        AuthResponse ar = new AuthResponse();
        ar.setId(1L);
        ar.setUsername("u");
        ar.setEmail("e");
        ar.setFullName("f");
        ar.setTeamId("t");
        ar.setRoles(Set.of("ROLE_ADMIN"));
        ar.setToken("tok");
        ar.setType("Bearer");
        assertEquals("tok", ar.getToken());
        assertEquals("Bearer", ar.getType());
        assertEquals("t", ar.getTeamId());
        assertEquals("f", ar.getFullName());
    }

    @Test
    @DisplayName("Test Course and Curriculum Domain and DTOs")
    void testCourseDomainAndDtos() {
        Course c = new Course();
        c.setId(10L);
        c.setTeamId("team-3");
        c.setTrainerId(5L);
        c.setTitle("Title");
        c.setDescription("Desc");
        c.setCategory("Cat");
        c.setStatus(CourseStatus.DRAFT);
        c.setPrerequisites("Pre");
        c.setObjectives("Obj");
        c.setCreatedAt(Instant.now());
        c.setUpdatedAt(Instant.now());
        c.preUpdate();

        assertEquals(10L, c.getId());
        assertEquals("team-3", c.getTeamId());
        assertEquals(5L, c.getTrainerId());
        assertEquals("Title", c.getTitle());
        assertEquals("Desc", c.getDescription());
        assertEquals("Cat", c.getCategory());
        assertEquals(CourseStatus.DRAFT, c.getStatus());
        assertEquals("Pre", c.getPrerequisites());
        assertEquals("Obj", c.getObjectives());

        CourseResponse cr = new CourseResponse();
        cr.setId(10L);
        cr.setTeamId("team-3");
        cr.setTrainerId(5L);
        cr.setTrainerName("Bob");
        cr.setTitle("Title");
        cr.setDescription("Desc");
        cr.setCategory("Cat");
        cr.setStatus("DRAFT");
        cr.setPrerequisites("Pre");
        cr.setObjectives("Obj");
        cr.setTotalModules(2);
        cr.setTotalLessons(4);
        cr.setAverageRating(4.5);
        cr.setReviewCount(10);
        cr.setCreatedAt(Instant.now());
        cr.setUpdatedAt(Instant.now());

        assertEquals(10L, cr.getId());
        assertEquals("Bob", cr.getTrainerName());
        assertEquals(2, cr.getTotalModules());
        assertEquals(4, cr.getTotalLessons());
        assertEquals(4.5, cr.getAverageRating());
        assertEquals(10, cr.getReviewCount());

        CourseCreateRequest ccr = new CourseCreateRequest();
        ccr.setTitle("T");
        ccr.setDescription("D");
        ccr.setCategory("C");
        ccr.setPrerequisites("P");
        ccr.setObjectives("O");
        ccr.setTeamId("t");
        assertEquals("T", ccr.getTitle());
        assertEquals("D", ccr.getDescription());
        assertEquals("C", ccr.getCategory());
        assertEquals("P", ccr.getPrerequisites());
        assertEquals("O", ccr.getObjectives());
        assertEquals("t", ccr.getTeamId());

        CourseUpdateRequest cur = new CourseUpdateRequest();
        cur.setTitle("T2");
        cur.setDescription("D2");
        cur.setCategory("C2");
        cur.setPrerequisites("P2");
        cur.setObjectives("O2");
        assertEquals("T2", cur.getTitle());
        assertEquals("D2", cur.getDescription());
    }

    @Test
    @DisplayName("Test Content Domain and DTOs")
    void testContentDomainAndDtos() {
        CourseModule cm = new CourseModule();
        cm.setId(1L);
        cm.setCourseId(10L);
        cm.setTitle("Mod");
        cm.setDescription("Desc");
        cm.setOrderIndex(1);
        cm.setCreatedAt(Instant.now());

        assertEquals(1L, cm.getId());
        assertEquals(10L, cm.getCourseId());
        assertEquals("Mod", cm.getTitle());
        assertEquals("Desc", cm.getDescription());
        assertEquals(1, cm.getOrderIndex());

        Lesson l = new Lesson();
        l.setId(2L);
        l.setModuleId(1L);
        l.setTitle("Les");
        l.setContentType("VIDEO");
        l.setResourceUrl("http");
        l.setContentBody("Body");
        l.setDurationMinutes(20);
        l.setOrderIndex(2);
        l.setMandatory(true);
        l.setCreatedAt(Instant.now());

        assertEquals(2L, l.getId());
        assertEquals(1L, l.getModuleId());
        assertEquals("Les", l.getTitle());
        assertEquals("VIDEO", l.getContentType());
        assertEquals("http", l.getResourceUrl());
        assertEquals("Body", l.getContentBody());
        assertEquals(20, l.getDurationMinutes());
        assertEquals(2, l.getOrderIndex());
        assertTrue(l.isMandatory());

        LearnerProgress lp = new LearnerProgress();
        lp.setId(3L);
        lp.setTeamId("team-1");
        lp.setLearnerId(20L);
        lp.setLessonId(2L);
        lp.setStatus(ProgressStatus.COMPLETED);
        lp.setCompletedAt(Instant.now());

        assertEquals(3L, lp.getId());
        assertEquals("team-1", lp.getTeamId());
        assertEquals(20L, lp.getLearnerId());
        assertEquals(2L, lp.getLessonId());
        assertEquals(ProgressStatus.COMPLETED, lp.getStatus());

        LessonResponse lr = new LessonResponse();
        lr.setId(2L);
        lr.setModuleId(1L);
        lr.setTitle("L");
        lr.setContentType("C");
        lr.setResourceUrl("U");
        lr.setContentBody("B");
        lr.setDurationMinutes(10);
        lr.setOrderIndex(1);
        lr.setMandatory(true);
        lr.setCompleted(true);
        lr.setCreatedAt(Instant.now());

        assertEquals(2L, lr.getId());
        assertTrue(lr.isCompleted());
        assertTrue(lr.isMandatory());
        assertEquals("L", lr.getTitle());

        ModuleResponse mr = new ModuleResponse();
        mr.setId(1L);
        mr.setCourseId(10L);
        mr.setTitle("M");
        mr.setDescription("D");
        mr.setOrderIndex(1);
        mr.setLessons(List.of(lr));
        mr.setCreatedAt(Instant.now());

        assertEquals(1L, mr.getId());
        assertEquals(1, mr.getLessons().size());

        CourseContentResponse ccr = new CourseContentResponse();
        ccr.setCourseId(10L);
        ccr.setCourseTitle("Title");
        ccr.setTotalModules(1);
        ccr.setTotalLessons(1);
        ccr.setUserProgressPercent(100.0);
        ccr.setModules(List.of(mr));

        assertEquals(10L, ccr.getCourseId());
        assertEquals(100.0, ccr.getUserProgressPercent());

        ProgressResponse pr = new ProgressResponse();
        pr.setLessonId(2L);
        pr.setCourseId(10L);
        pr.setStatus("COMPLETED");
        pr.setCourseProgressPercent(100.0);
        pr.setCompletedAt(Instant.now());

        assertEquals(2L, pr.getLessonId());
        assertEquals(10L, pr.getCourseId());
        assertEquals("COMPLETED", pr.getStatus());
        assertEquals(100.0, pr.getCourseProgressPercent());
    }

    @Test
    @DisplayName("Test Enrolment, Assessment, Review and Notification DTOs")
    void testRemainingDomainsAndDtos() {
        Enrolment e = new Enrolment();
        e.setId(1L);
        e.setTeamId("t");
        e.setLearnerId(2L);
        e.setCourseId(3L);
        e.setStatus(EnrolmentStatus.COMPLETED);
        e.setProgressPercent(100.0);
        e.setEnrolledAt(Instant.now());
        e.setCompletedAt(Instant.now());

        assertEquals(1L, e.getId());
        assertEquals("t", e.getTeamId());
        assertEquals(EnrolmentStatus.COMPLETED, e.getStatus());

        EnrolmentResponse er = new EnrolmentResponse();
        er.setId(1L);
        er.setTeamId("t");
        er.setLearnerId(2L);
        er.setLearnerName("L");
        er.setCourseId(3L);
        er.setCourseTitle("C");
        er.setStatus("COMPLETED");
        er.setProgressPercent(100.0);
        er.setEnrolledAt(Instant.now());
        er.setCompletedAt(Instant.now());

        assertEquals("L", er.getLearnerName());
        assertEquals("C", er.getCourseTitle());

        Question q = new Question();
        q.setId(5L);
        q.setQuestionText("Q?");
        q.setOptionA("A");
        q.setOptionB("B");
        q.setOptionC("C");
        q.setOptionD("D");
        q.setCorrectOption("A");
        q.setPoints(10);
        assertEquals("Q?", q.getQuestionText());
        assertEquals("A", q.getOptionA());
        assertEquals(10, q.getPoints());

        Assessment a = new Assessment();
        a.setId(6L);
        a.setCourseId(3L);
        a.setTitle("Test");
        a.setDescription("Desc");
        a.setPassingScore(80);
        a.setDurationMinutes(45);
        a.setQuestions(List.of(q));
        a.setCreatedAt(Instant.now());

        assertEquals(6L, a.getId());
        assertEquals(80, a.getPassingScore());
        assertEquals(45, a.getDurationMinutes());
        assertEquals(1, a.getQuestions().size());

        AssessmentAttempt att = new AssessmentAttempt();
        att.setId(7L);
        att.setTeamId("t");
        att.setAssessmentId(6L);
        att.setLearnerId(2L);
        att.setScore(80);
        att.setMaxScore(100);
        att.setStatus(AttemptStatus.PASSED);
        att.setPassed(true);
        att.setAttemptedAt(Instant.now());

        assertEquals(7L, att.getId());
        assertTrue(att.isPassed());
        assertEquals(80, att.getScore());

        QuestionDto qd = new QuestionDto();
        qd.setId(1L);
        qd.setQuestionText("Q");
        qd.setOptionA("A");
        qd.setOptionB("B");
        qd.setOptionC("C");
        qd.setOptionD("D");
        qd.setCorrectOption("B");
        qd.setPoints(10);

        assertEquals("B", qd.getCorrectOption());

        AssessmentResponse ar = new AssessmentResponse();
        ar.setId(1L);
        ar.setCourseId(2L);
        ar.setTitle("T");
        ar.setDescription("D");
        ar.setPassingScore(75);
        ar.setDurationMinutes(30);
        ar.setQuestions(List.of(qd));
        ar.setCreatedAt(Instant.now());

        assertEquals("T", ar.getTitle());
        assertEquals(75, ar.getPassingScore());

        Review r = new Review();
        r.setId(8L);
        r.setTeamId("t");
        r.setEnrolmentId(1L);
        r.setCourseId(3L);
        r.setLearnerId(2L);
        r.setRating(5);
        r.setComment("Excellent");
        r.setModerationStatus(ReviewModerationStatus.APPROVED);
        r.setCreatedAt(Instant.now());

        assertEquals(8L, r.getId());
        assertEquals(5, r.getRating());
        assertEquals("Excellent", r.getComment());
        assertEquals(ReviewModerationStatus.APPROVED, r.getModerationStatus());

        ReviewResponse rr = new ReviewResponse();
        rr.setId(8L);
        rr.setTeamId("t");
        rr.setEnrolmentId(1L);
        rr.setCourseId(3L);
        rr.setLearnerId(2L);
        rr.setLearnerName("Learner");
        rr.setRating(5);
        rr.setComment("Ex");
        rr.setModerationStatus("APPROVED");
        rr.setCreatedAt(Instant.now());

        assertEquals(5, rr.getRating());
        assertEquals("Learner", rr.getLearnerName());

        Notification n = new Notification();
        n.setId(9L);
        n.setRecipientId(2L);
        n.setTitle("Title");
        n.setMessage("Msg");
        n.setType(NotificationType.SYSTEM);
        n.setRead(true);
        n.setCreatedAt(Instant.now());

        assertEquals(9L, n.getId());
        assertTrue(n.isRead());
        assertEquals("Title", n.getTitle());

        NotificationResponse nr = new NotificationResponse();
        nr.setId(9L);
        nr.setRecipientId(2L);
        nr.setTitle("T");
        nr.setMessage("M");
        nr.setType("SYSTEM");
        nr.setRead(false);
        nr.setCreatedAt(Instant.now());

        assertEquals("T", nr.getTitle());
        assertFalse(nr.isRead());

        AdminDashboardSummary ads = new AdminDashboardSummary();
        ads.setTotalUsers(10L);
        ads.setTotalCourses(5L);
        ads.setPublishedCourses(4L);
        ads.setDraftCourses(1L);
        ads.setArchivedCourses(0L);
        ads.setTotalEnrolments(15L);
        ads.setCompletedEnrolments(10L);
        ads.setActiveEnrolments(5L);
        ads.setTotalReviews(8L);
        ads.setPendingReviews(2L);
        ads.setOverallAverageRating(4.8);
        ads.setTeamId("all");
        ads.setGeneratedAt(Instant.now());

        assertEquals(10L, ads.getTotalUsers());
        assertEquals(4.8, ads.getOverallAverageRating());
        assertEquals("all", ads.getTeamId());

        FieldErrorItem fei = new FieldErrorItem();
        fei.setField("f");
        fei.setMessage("m");
        fei.setRejectedValue("v");
        assertEquals("f", fei.getField());
        assertEquals("m", fei.getMessage());
        assertEquals("v", fei.getRejectedValue());
    }
}
