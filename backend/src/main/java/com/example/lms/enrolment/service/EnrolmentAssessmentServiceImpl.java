package com.example.lms.enrolment.service;

import com.example.lms.common.exception.BadRequestException;
import com.example.lms.common.exception.ConflictException;
import com.example.lms.common.exception.ForbiddenException;
import com.example.lms.common.exception.ResourceNotFoundException;
import com.example.lms.common.security.SecurityUtils;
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
import com.example.lms.notification.domain.NotificationType;
import com.example.lms.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class EnrolmentAssessmentServiceImpl implements EnrolmentAssessmentService {

    private final EnrolmentRepository enrolmentRepository;
    private final AssessmentRepository assessmentRepository;
    private final AssessmentAttemptRepository attemptRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public EnrolmentAssessmentServiceImpl(EnrolmentRepository enrolmentRepository,
                                          AssessmentRepository assessmentRepository,
                                          AssessmentAttemptRepository attemptRepository,
                                          CourseRepository courseRepository,
                                          UserRepository userRepository,
                                          NotificationRepository notificationRepository) {
        this.enrolmentRepository = enrolmentRepository;
        this.assessmentRepository = assessmentRepository;
        this.attemptRepository = attemptRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    public EnrolmentResponse enrolLearner(Long courseId, EnrolmentRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new BadRequestException("Cannot enrol in an unreleased or archived course");
        }

        Long learnerId = SecurityUtils.getCurrentUserId();
        String teamId = (request != null && request.getTeamId() != null && !request.getTeamId().trim().isEmpty())
                ? request.getTeamId().trim()
                : SecurityUtils.getCurrentTeamId();

        if (enrolmentRepository.existsByTeamIdAndLearnerIdAndCourseId(teamId, learnerId, courseId)) {
            throw new ConflictException("You are already enrolled in this course");
        }

        Enrolment enrolment = new Enrolment(teamId, learnerId, courseId);
        Enrolment saved = enrolmentRepository.save(enrolment);

        // Send In-App Notification
        Notification notification = new Notification(
                learnerId,
                "Enrolment Confirmed",
                "You have successfully enrolled in: " + course.getTitle(),
                NotificationType.ENROLMENT
        );
        notificationRepository.save(notification);

        return mapToEnrolmentResponse(saved, course);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrolmentResponse> getMyEnrolments() {
        Long learnerId = SecurityUtils.getCurrentUserId();
        String teamId = SecurityUtils.getCurrentTeamId();
        List<Enrolment> enrolments = enrolmentRepository.findByTeamIdAndLearnerId(teamId, learnerId);

        return enrolments.stream().map(e -> {
            Course course = courseRepository.findById(e.getCourseId()).orElse(null);
            return mapToEnrolmentResponse(e, course);
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrolmentResponse> getCourseEnrolments(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.hasRole("ADMIN");
        if (!isAdmin && !Objects.equals(course.getTrainerId(), currentUserId)) {
            throw new ForbiddenException("Only the course trainer or admin can view course enrolments");
        }

        List<Enrolment> enrolments = enrolmentRepository.findByCourseId(courseId);
        return enrolments.stream().map(e -> mapToEnrolmentResponse(e, course)).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EnrolmentResponse getEnrolment(Long enrolmentId) {
        Enrolment enrolment = enrolmentRepository.findById(enrolmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrolment not found with id: " + enrolmentId));
        Course course = courseRepository.findById(enrolment.getCourseId()).orElse(null);
        return mapToEnrolmentResponse(enrolment, course);
    }

    @Override
    public AssessmentResponse createAssessment(Long courseId, AssessmentCreateRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.hasRole("ADMIN");
        if (!isAdmin && !Objects.equals(course.getTrainerId(), currentUserId)) {
            throw new ForbiddenException("Only the course trainer or admin can create assessments");
        }

        Assessment assessment = new Assessment(
                courseId,
                request.getTitle().trim(),
                request.getDescription(),
                request.getPassingScore(),
                request.getDurationMinutes()
        );

        for (QuestionDto qDto : request.getQuestions()) {
            Question q = new Question(
                    assessment,
                    qDto.getQuestionText().trim(),
                    qDto.getOptionA().trim(),
                    qDto.getOptionB().trim(),
                    qDto.getOptionC().trim(),
                    qDto.getOptionD().trim(),
                    qDto.getCorrectOption().trim().toUpperCase(),
                    qDto.getPoints() <= 0 ? 10 : qDto.getPoints()
            );
            assessment.getQuestions().add(q);
        }

        Assessment saved = assessmentRepository.save(assessment);
        return mapToAssessmentResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AssessmentResponse getAssessmentByCourseId(Long courseId) {
        Assessment assessment = assessmentRepository.findByCourseId(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("No assessment found for course " + courseId));
        return mapToAssessmentResponse(assessment);
    }

    @Override
    public AttemptResponse submitAttempt(Long assessmentId, AttemptSubmitRequest request) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found with id: " + assessmentId));

        Long learnerId = SecurityUtils.getCurrentUserId();
        String teamId = SecurityUtils.getCurrentTeamId();

        // Check enrolment
        Optional<Enrolment> enrolmentOpt = enrolmentRepository.findByTeamIdAndLearnerIdAndCourseId(teamId, learnerId, assessment.getCourseId());
        if (enrolmentOpt.isEmpty()) {
            throw new ForbiddenException("You must be enrolled in the course to attempt this assessment");
        }

        int totalScore = 0;
        int maxScore = 0;
        Map<Long, String> answers = request != null && request.getAnswers() != null ? request.getAnswers() : Collections.emptyMap();

        for (Question q : assessment.getQuestions()) {
            maxScore += q.getPoints();
            String submitted = answers.get(q.getId());
            if (submitted != null && submitted.trim().equalsIgnoreCase(q.getCorrectOption().trim())) {
                totalScore += q.getPoints();
            }
        }

        if (maxScore == 0) maxScore = 100;
        double percentage = Math.round(((double) totalScore / maxScore) * 100.0);
        boolean passed = percentage >= assessment.getPassingScore();

        AssessmentAttempt attempt = new AssessmentAttempt(teamId, assessmentId, learnerId, totalScore, maxScore, passed);
        AssessmentAttempt saved = attemptRepository.save(attempt);

        // Update Enrolment if passed
        if (passed) {
            Enrolment enrolment = enrolmentOpt.get();
            enrolment.setProgressPercent(100.0);
            enrolment.setStatus(EnrolmentStatus.COMPLETED);
            enrolment.setCompletedAt(Instant.now());
            enrolmentRepository.save(enrolment);
        }

        // Notification
        String notifMsg = passed
                ? "Congratulations! You passed " + assessment.getTitle() + " with score " + totalScore + "/" + maxScore + " (" + percentage + "%)."
                : "Assessment results: You scored " + totalScore + "/" + maxScore + " (" + percentage + "%). Passing score is " + assessment.getPassingScore() + "%.";

        Notification notification = new Notification(learnerId, "Assessment Graded", notifMsg, NotificationType.ASSESSMENT);
        notificationRepository.save(notification);

        return new AttemptResponse(
                saved.getId(),
                saved.getAssessmentId(),
                saved.getLearnerId(),
                saved.getScore(),
                saved.getMaxScore(),
                percentage,
                saved.isPassed(),
                saved.getStatus().name(),
                saved.getAttemptedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttemptResponse> getMyAttempts(Long assessmentId) {
        Long learnerId = SecurityUtils.getCurrentUserId();
        List<AssessmentAttempt> attempts = attemptRepository.findByAssessmentIdAndLearnerId(assessmentId, learnerId);

        return attempts.stream().map(a -> {
            double pct = a.getMaxScore() > 0 ? Math.round(((double) a.getScore() / a.getMaxScore()) * 100.0) : 0;
            return new AttemptResponse(a.getId(), a.getAssessmentId(), a.getLearnerId(), a.getScore(), a.getMaxScore(), pct, a.isPassed(), a.getStatus().name(), a.getAttemptedAt());
        }).collect(Collectors.toList());
    }

    private EnrolmentResponse mapToEnrolmentResponse(Enrolment enrolment, Course course) {
        String learnerName = userRepository.findById(enrolment.getLearnerId())
                .map(User::getFullName)
                .orElse("Learner #" + enrolment.getLearnerId());

        String courseTitle = (course != null) ? course.getTitle() : "Course #" + enrolment.getCourseId();

        return new EnrolmentResponse(
                enrolment.getId(),
                enrolment.getTeamId(),
                enrolment.getLearnerId(),
                learnerName,
                enrolment.getCourseId(),
                courseTitle,
                enrolment.getStatus().name(),
                enrolment.getProgressPercent(),
                enrolment.getEnrolledAt(),
                enrolment.getCompletedAt()
        );
    }

    private AssessmentResponse mapToAssessmentResponse(Assessment assessment) {
        List<QuestionDto> qDtos = assessment.getQuestions().stream()
                .map(q -> new QuestionDto(q.getId(), q.getQuestionText(), q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD(), q.getCorrectOption(), q.getPoints()))
                .collect(Collectors.toList());

        return new AssessmentResponse(
                assessment.getId(),
                assessment.getCourseId(),
                assessment.getTitle(),
                assessment.getDescription(),
                assessment.getPassingScore(),
                assessment.getDurationMinutes(),
                qDtos,
                assessment.getCreatedAt()
        );
    }
}
