package com.example.lms.enrolment.controller;

import com.example.lms.common.dto.ApiResponse;
import com.example.lms.enrolment.dto.AssessmentCreateRequest;
import com.example.lms.enrolment.dto.AssessmentResponse;
import com.example.lms.enrolment.dto.AttemptResponse;
import com.example.lms.enrolment.dto.AttemptSubmitRequest;
import com.example.lms.enrolment.service.EnrolmentAssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "M4 - Assessments", description = "Question banks, quizzes, and attempts evaluation")
@SecurityRequirement(name = "BearerAuth")
public class AssessmentController {

    private final EnrolmentAssessmentService enrolmentService;

    public AssessmentController(EnrolmentAssessmentService enrolmentService) {
        this.enrolmentService = enrolmentService;
    }

    @PostMapping("/courses/{courseId}/assessments")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    @Operation(summary = "Create an assessment with questions for a course (Trainer/Admin)")
    public ResponseEntity<ApiResponse<AssessmentResponse>> createAssessment(
            @PathVariable Long courseId,
            @Valid @RequestBody AssessmentCreateRequest request) {
        AssessmentResponse response = enrolmentService.createAssessment(courseId, request);
        return new ResponseEntity<>(ApiResponse.success("Assessment created successfully", response), HttpStatus.CREATED);
    }

    @GetMapping("/courses/{courseId}/assessments")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get assessment for a course")
    public ResponseEntity<ApiResponse<AssessmentResponse>> getAssessment(@PathVariable Long courseId) {
        AssessmentResponse response = enrolmentService.getAssessmentByCourseId(courseId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/assessments/{id}/attempts")
    @PreAuthorize("hasRole('LEARNER') or hasRole('ADMIN')")
    @Operation(summary = "Submit an assessment attempt and receive scoring")
    public ResponseEntity<ApiResponse<AttemptResponse>> submitAttempt(
            @PathVariable Long id,
            @RequestBody AttemptSubmitRequest request) {
        AttemptResponse response = enrolmentService.submitAttempt(id, request);
        return new ResponseEntity<>(ApiResponse.success("Attempt submitted and evaluated", response), HttpStatus.CREATED);
    }

    @GetMapping("/assessments/{id}/my-attempts")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List current user's past attempts on an assessment")
    public ResponseEntity<ApiResponse<List<AttemptResponse>>> getMyAttempts(@PathVariable Long id) {
        List<AttemptResponse> attempts = enrolmentService.getMyAttempts(id);
        return ResponseEntity.ok(ApiResponse.success(attempts));
    }
}
