package com.example.lms.review.service;

import com.example.lms.common.exception.BadRequestException;
import com.example.lms.common.exception.ConflictException;
import com.example.lms.common.exception.ForbiddenException;
import com.example.lms.common.security.UserPrincipal;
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
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private EnrolmentRepository enrolmentRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private UserPrincipal learnerPrincipal;
    private Enrolment completedEnrolment;
    private Review sampleReview;

    @BeforeEach
    void setUp() {
        learnerPrincipal = UserPrincipal.create(20L, "team-1", "alice", "alice@example.com", "pass", "Alice Learner", true, Set.of("ROLE_LEARNER"));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(learnerPrincipal, null, learnerPrincipal.getAuthorities())
        );

        completedEnrolment = new Enrolment("team-1", 20L, 100L);
        completedEnrolment.setId(500L);
        completedEnrolment.setStatus(EnrolmentStatus.COMPLETED);
        completedEnrolment.setProgressPercent(100.0);

        sampleReview = new Review("team-1", 500L, 100L, 20L, 5, "Great Course!");
        sampleReview.setId(800L);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Should successfully create review for completed enrolment")
    void testCreateReview_Success() {
        ReviewCreateRequest request = new ReviewCreateRequest(5, "Great Course!");

        when(enrolmentRepository.findById(500L)).thenReturn(Optional.of(completedEnrolment));
        when(reviewRepository.existsByTeamIdAndEnrolmentId("team-1", 500L)).thenReturn(false);
        when(reviewRepository.save(any(Review.class))).thenReturn(sampleReview);
        when(userRepository.findById(20L)).thenReturn(Optional.of(new User("team-1", "alice", "alice@example.com", "pass", "Alice Learner")));

        ReviewResponse response = reviewService.createReview(500L, request);

        assertNotNull(response);
        assertEquals(5, response.getRating());
        assertEquals("Great Course!", response.getComment());
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    @DisplayName("Should throw ForbiddenException when user reviews another learner's enrolment")
    void testCreateReview_NotOwner() {
        completedEnrolment.setLearnerId(99L);
        when(enrolmentRepository.findById(500L)).thenReturn(Optional.of(completedEnrolment));

        assertThrows(ForbiddenException.class, () -> reviewService.createReview(500L, new ReviewCreateRequest(5, "Comment")));
    }

    @Test
    @DisplayName("Should throw BadRequestException when enrolment is not completed (< 80% progress)")
    void testCreateReview_Ineligible() {
        completedEnrolment.setStatus(EnrolmentStatus.ACTIVE);
        completedEnrolment.setProgressPercent(50.0);
        when(enrolmentRepository.findById(500L)).thenReturn(Optional.of(completedEnrolment));

        assertThrows(BadRequestException.class, () -> reviewService.createReview(500L, new ReviewCreateRequest(5, "Comment")));
    }

    @Test
    @DisplayName("Should throw ConflictException on duplicate review for same enrolment")
    void testCreateReview_Duplicate() {
        when(enrolmentRepository.findById(500L)).thenReturn(Optional.of(completedEnrolment));
        when(reviewRepository.existsByTeamIdAndEnrolmentId("team-1", 500L)).thenReturn(true);

        assertThrows(ConflictException.class, () -> reviewService.createReview(500L, new ReviewCreateRequest(5, "Comment")));
    }

    @Test
    @DisplayName("Should get course rating summary with distribution")
    void testGetCourseRatingSummary() {
        when(reviewRepository.findByCourseIdAndModerationStatus(100L, ReviewModerationStatus.APPROVED))
                .thenReturn(List.of(sampleReview));

        CourseRatingSummary summary = reviewService.getCourseRatingSummary(100L);

        assertNotNull(summary);
        assertEquals(5.0, summary.getAverageRating());
        assertEquals(1, summary.getTotalReviews());
        assertEquals(1L, summary.getDistribution().get(5));
    }

    @Test
    @DisplayName("Should moderate review (approve or reject)")
    void testModerateReview_Success() {
        when(reviewRepository.findById(800L)).thenReturn(Optional.of(sampleReview));
        when(reviewRepository.save(any(Review.class))).thenReturn(sampleReview);

        ReviewResponse response = reviewService.moderateReview(800L, new ReviewModerationRequest("APPROVED"));

        assertNotNull(response);
        assertEquals("APPROVED", response.getModerationStatus());
    }
}
