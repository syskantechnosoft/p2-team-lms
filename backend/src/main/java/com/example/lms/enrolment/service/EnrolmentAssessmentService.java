package com.example.lms.enrolment.service;

import com.example.lms.enrolment.dto.*;

import java.util.List;

public interface EnrolmentAssessmentService {
    EnrolmentResponse enrolLearner(Long courseId, EnrolmentRequest request);
    List<EnrolmentResponse> getMyEnrolments();
    List<EnrolmentResponse> getCourseEnrolments(Long courseId);
    EnrolmentResponse getEnrolment(Long enrolmentId);
    AssessmentResponse createAssessment(Long courseId, AssessmentCreateRequest request);
    AssessmentResponse getAssessmentByCourseId(Long courseId);
    AttemptResponse submitAttempt(Long assessmentId, AttemptSubmitRequest request);
    List<AttemptResponse> getMyAttempts(Long assessmentId);
}
