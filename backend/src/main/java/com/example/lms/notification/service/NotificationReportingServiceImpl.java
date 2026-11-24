package com.example.lms.notification.service;

import com.example.lms.common.exception.ForbiddenException;
import com.example.lms.common.exception.ResourceNotFoundException;
import com.example.lms.common.security.SecurityUtils;
import com.example.lms.course.domain.CourseStatus;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.enrolment.domain.EnrolmentStatus;
import com.example.lms.enrolment.repository.EnrolmentRepository;
import com.example.lms.identity.repository.UserRepository;
import com.example.lms.notification.domain.Notification;
import com.example.lms.notification.dto.AdminDashboardSummary;
import com.example.lms.notification.dto.NotificationResponse;
import com.example.lms.notification.repository.NotificationRepository;
import com.example.lms.review.domain.Review;
import com.example.lms.review.domain.ReviewModerationStatus;
import com.example.lms.review.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationReportingServiceImpl implements NotificationReportingService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrolmentRepository enrolmentRepository;
    private final ReviewRepository reviewRepository;

    public NotificationReportingServiceImpl(NotificationRepository notificationRepository,
                                            UserRepository userRepository,
                                            CourseRepository courseRepository,
                                            EnrolmentRepository enrolmentRepository,
                                            ReviewRepository reviewRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrolmentRepository = enrolmentRepository;
        this.reviewRepository = reviewRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        List<Notification> notifications = notificationRepository.findByRecipientIdOrderByCreatedAtDesc(currentUserId);
        return notifications.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public NotificationResponse markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!Objects.equals(notification.getRecipientId(), currentUserId)) {
            throw new ForbiddenException("You cannot access another user's notifications");
        }

        notification.setRead(true);
        Notification updated = notificationRepository.save(notification);
        return mapToResponse(updated);
    }

    @Override
    public void markAllAsRead() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        List<Notification> notifications = notificationRepository.findByRecipientIdOrderByCreatedAtDesc(currentUserId);
        for (Notification n : notifications) {
            n.setRead(true);
        }
        notificationRepository.saveAll(notifications);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        return notificationRepository.countByRecipientIdAndReadFalse(currentUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardSummary getDashboardSummary(String teamId) {
        long totalUsers = userRepository.count();
        long totalCourses = courseRepository.count();
        long publishedCourses = courseRepository.countByStatus(CourseStatus.PUBLISHED);
        long draftCourses = courseRepository.countByStatus(CourseStatus.DRAFT);
        long archivedCourses = courseRepository.countByStatus(CourseStatus.ARCHIVED);

        long totalEnrolments = enrolmentRepository.count();
        long completedEnrolments = enrolmentRepository.countByStatus(EnrolmentStatus.COMPLETED);
        long activeEnrolments = enrolmentRepository.countByStatus(EnrolmentStatus.ACTIVE);

        long totalReviews = reviewRepository.count();
        long pendingReviews = reviewRepository.countByModerationStatus(ReviewModerationStatus.PENDING);

        List<Review> approved = reviewRepository.findByModerationStatus(ReviewModerationStatus.APPROVED);
        double avg = 0.0;
        if (!approved.isEmpty()) {
            double sum = approved.stream().mapToInt(Review::getRating).sum();
            avg = Math.round((sum / approved.size()) * 10.0) / 10.0;
        }

        return new AdminDashboardSummary(
                totalUsers,
                totalCourses,
                publishedCourses,
                draftCourses,
                archivedCourses,
                totalEnrolments,
                completedEnrolments,
                activeEnrolments,
                totalReviews,
                pendingReviews,
                avg,
                teamId != null ? teamId : "all"
        );
    }

    private NotificationResponse mapToResponse(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getRecipientId(),
                n.getTitle(),
                n.getMessage(),
                n.getType().name(),
                n.isRead(),
                n.getCreatedAt()
        );
    }
}
