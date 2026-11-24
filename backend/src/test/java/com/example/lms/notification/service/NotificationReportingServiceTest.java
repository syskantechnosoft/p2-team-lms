package com.example.lms.notification.service;

import com.example.lms.common.exception.ForbiddenException;
import com.example.lms.common.security.UserPrincipal;
import com.example.lms.course.domain.CourseStatus;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.enrolment.domain.EnrolmentStatus;
import com.example.lms.enrolment.repository.EnrolmentRepository;
import com.example.lms.identity.repository.UserRepository;
import com.example.lms.notification.domain.Notification;
import com.example.lms.notification.domain.NotificationType;
import com.example.lms.notification.dto.AdminDashboardSummary;
import com.example.lms.notification.dto.NotificationResponse;
import com.example.lms.notification.repository.NotificationRepository;
import com.example.lms.review.domain.Review;
import com.example.lms.review.domain.ReviewModerationStatus;
import com.example.lms.review.repository.ReviewRepository;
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
class NotificationReportingServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private EnrolmentRepository enrolmentRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private NotificationReportingServiceImpl notificationService;

    private UserPrincipal userPrincipal;
    private Notification sampleNotification;

    @BeforeEach
    void setUp() {
        userPrincipal = UserPrincipal.create(20L, "team-1", "alice", "alice@example.com", "pass", "Alice Learner", true, Set.of("ROLE_LEARNER"));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userPrincipal, null, userPrincipal.getAuthorities())
        );

        sampleNotification = new Notification(20L, "Course Updated", "New lessons added", NotificationType.COURSE_COMPLETION);
        sampleNotification.setId(900L);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Should return user notifications")
    void testGetMyNotifications() {
        when(notificationRepository.findByRecipientIdOrderByCreatedAtDesc(20L))
                .thenReturn(List.of(sampleNotification));

        List<NotificationResponse> list = notificationService.getMyNotifications();

        assertNotNull(list);
        assertEquals(1, list.size());
        assertEquals("Course Updated", list.get(0).getTitle());
    }

    @Test
    @DisplayName("Should mark notification as read")
    void testMarkAsRead_Success() {
        when(notificationRepository.findById(900L)).thenReturn(Optional.of(sampleNotification));
        when(notificationRepository.save(any(Notification.class))).thenReturn(sampleNotification);

        NotificationResponse response = notificationService.markAsRead(900L);

        assertNotNull(response);
        assertTrue(sampleNotification.isRead());
    }

    @Test
    @DisplayName("Should throw ForbiddenException when marking another user's notification as read")
    void testMarkAsRead_Forbidden() {
        sampleNotification.setRecipientId(99L);
        when(notificationRepository.findById(900L)).thenReturn(Optional.of(sampleNotification));

        assertThrows(ForbiddenException.class, () -> notificationService.markAsRead(900L));
    }

    @Test
    @DisplayName("Should mark all notifications as read")
    void testMarkAllAsRead() {
        when(notificationRepository.findByRecipientIdOrderByCreatedAtDesc(20L))
                .thenReturn(List.of(sampleNotification));

        notificationService.markAllAsRead();

        assertTrue(sampleNotification.isRead());
        verify(notificationRepository).saveAll(any());
    }

    @Test
    @DisplayName("Should return count of unread notifications")
    void testGetUnreadCount() {
        when(notificationRepository.countByRecipientIdAndReadFalse(20L)).thenReturn(3L);

        long count = notificationService.getUnreadCount();
        assertEquals(3L, count);
    }

    @Test
    @DisplayName("Should calculate admin dashboard summary metrics correctly")
    void testGetDashboardSummary() {
        when(userRepository.count()).thenReturn(10L);
        when(courseRepository.count()).thenReturn(5L);
        when(courseRepository.countByStatus(CourseStatus.PUBLISHED)).thenReturn(4L);
        when(courseRepository.countByStatus(CourseStatus.DRAFT)).thenReturn(1L);
        when(courseRepository.countByStatus(CourseStatus.ARCHIVED)).thenReturn(0L);

        when(enrolmentRepository.count()).thenReturn(20L);
        when(enrolmentRepository.countByStatus(EnrolmentStatus.COMPLETED)).thenReturn(12L);
        when(enrolmentRepository.countByStatus(EnrolmentStatus.ACTIVE)).thenReturn(8L);

        when(reviewRepository.count()).thenReturn(6L);
        when(reviewRepository.countByModerationStatus(ReviewModerationStatus.PENDING)).thenReturn(1L);

        Review r1 = new Review("team-1", 1L, 1L, 1L, 5, "Great");
        Review r2 = new Review("team-1", 2L, 1L, 2L, 4, "Good");
        when(reviewRepository.findByModerationStatus(ReviewModerationStatus.APPROVED)).thenReturn(List.of(r1, r2));

        AdminDashboardSummary summary = notificationService.getDashboardSummary("team-1");

        assertNotNull(summary);
        assertEquals(10L, summary.getTotalUsers());
        assertEquals(5L, summary.getTotalCourses());
        assertEquals(4L, summary.getPublishedCourses());
        assertEquals(20L, summary.getTotalEnrolments());
        assertEquals(12L, summary.getCompletedEnrolments());
        assertEquals(4.5, summary.getOverallAverageRating());
    }
}
