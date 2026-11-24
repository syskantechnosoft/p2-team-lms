package com.example.lms.review.service;

import com.example.lms.common.exception.BadRequestException;
import com.example.lms.common.exception.ConflictException;
import com.example.lms.common.exception.ForbiddenException;
import com.example.lms.common.exception.ResourceNotFoundException;
import com.example.lms.common.security.SecurityUtils;
import com.example.lms.enrolment.domain.Enrolment;
import com.example.lms.enrolment.domain.EnrolmentStatus;
import com.example.lms.enrolment.repository.EnrolmentRepository;
import com.example.lms.identity.domain.User;
import com.example.lms.identity.repository.UserRepository;
import com.example.lms.review.domain.Review;
import com.example.lms.review.domain.ReviewModerationStatus;
import com.example.lms.review.dto.CourseRatingSummary;
import com.example.lms.review.dto.ReviewCreateRequest;
import com.example.lms.review.dto.ReviewModerationRequest;
import com.example.lms.review.dto.ReviewResponse;
import com.example.lms.review.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final EnrolmentRepository enrolmentRepository;
    private final UserRepository userRepository;

    public ReviewServiceImpl(ReviewRepository reviewRepository,
                             EnrolmentRepository enrolmentRepository,
                             UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.enrolmentRepository = enrolmentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ReviewResponse createReview(Long enrolmentId, ReviewCreateRequest request) {
        Enrolment enrolment = enrolmentRepository.findById(enrolmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrolment not found with id: " + enrolmentId));

        Long currentUserId = SecurityUtils.getCurrentUserId();
        String currentTeamId = SecurityUtils.getCurrentTeamId();

        // Check ownership
        if (!Objects.equals(enrolment.getLearnerId(), currentUserId)) {
            throw new ForbiddenException("You can only review courses you are personally enrolled in");
        }

        // Eligibility check: must have completed enrolment or completed all lessons
        if (enrolment.getStatus() != EnrolmentStatus.COMPLETED && enrolment.getProgressPercent() < 80.0) {
            throw new BadRequestException("You must complete the course or achieve at least 80% progress before reviewing");
        }

        // Uniqueness check: 1 review per enrolment/team
        if (reviewRepository.existsByTeamIdAndEnrolmentId(currentTeamId, enrolmentId)) {
            throw new ConflictException("You have already submitted a review for this course enrolment");
        }

        Review review = new Review(
                currentTeamId,
                enrolmentId,
                enrolment.getCourseId(),
                currentUserId,
                request.getRating(),
                request.getComment()
        );

        Review saved = reviewRepository.save(review);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getCourseReviews(Long courseId) {
        List<Review> reviews = reviewRepository.findByCourseIdAndModerationStatus(courseId, ReviewModerationStatus.APPROVED);
        return reviews.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CourseRatingSummary getCourseRatingSummary(Long courseId) {
        List<Review> approvedReviews = reviewRepository.findByCourseIdAndModerationStatus(courseId, ReviewModerationStatus.APPROVED);

        if (approvedReviews.isEmpty()) {
            return new CourseRatingSummary(courseId, 0.0, 0, new HashMap<>());
        }

        double total = 0.0;
        Map<Integer, Long> distribution = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            distribution.put(i, 0L);
        }

        for (Review r : approvedReviews) {
            total += r.getRating();
            distribution.put(r.getRating(), distribution.getOrDefault(r.getRating(), 0L) + 1);
        }

        double avg = Math.round((total / approvedReviews.size()) * 10.0) / 10.0;
        return new CourseRatingSummary(courseId, avg, approvedReviews.size(), distribution);
    }

    @Override
    public ReviewResponse moderateReview(Long reviewId, ReviewModerationRequest request) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + reviewId));

        try {
            ReviewModerationStatus status = ReviewModerationStatus.valueOf(request.getStatus().trim().toUpperCase());
            review.setModerationStatus(status);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid moderation status: " + request.getStatus());
        }

        Review updated = reviewRepository.save(review);
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getPendingReviews() {
        List<Review> pending = reviewRepository.findByModerationStatus(ReviewModerationStatus.PENDING);
        return pending.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private ReviewResponse mapToResponse(Review review) {
        String learnerName = userRepository.findById(review.getLearnerId())
                .map(User::getFullName)
                .orElse("Learner #" + review.getLearnerId());

        return new ReviewResponse(
                review.getId(),
                review.getTeamId(),
                review.getEnrolmentId(),
                review.getCourseId(),
                review.getLearnerId(),
                learnerName,
                review.getRating(),
                review.getComment(),
                review.getModerationStatus().name(),
                review.getCreatedAt()
        );
    }
}
