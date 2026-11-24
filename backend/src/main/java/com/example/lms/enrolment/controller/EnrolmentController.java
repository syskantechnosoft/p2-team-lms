package com.example.lms.enrolment.controller;

import com.example.lms.common.dto.ApiResponse;
import com.example.lms.enrolment.dto.EnrolmentRequest;
import com.example.lms.enrolment.dto.EnrolmentResponse;
import com.example.lms.enrolment.service.EnrolmentAssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "M4 - Enrolment & Assessment", description = "Course enrolments and assessments")
@SecurityRequirement(name = "BearerAuth")
public class EnrolmentController {

    private final EnrolmentAssessmentService enrolmentService;

    public EnrolmentController(EnrolmentAssessmentService enrolmentService) {
        this.enrolmentService = enrolmentService;
    }

    @PostMapping("/courses/{courseId}/enrolments")
    @PreAuthorize("hasRole('LEARNER') or hasRole('ADMIN')")
    @Operation(summary = "Enrol current learner in course")
    public ResponseEntity<ApiResponse<EnrolmentResponse>> enrolCourse(
            @PathVariable Long courseId,
            @RequestBody(required = false) EnrolmentRequest request) {
        EnrolmentResponse response = enrolmentService.enrolLearner(courseId, request);
        return new ResponseEntity<>(ApiResponse.success("Enrolment successful", response), HttpStatus.CREATED);
    }

    @GetMapping("/enrolments/my-enrolments")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List current user enrolments")
    public ResponseEntity<ApiResponse<List<EnrolmentResponse>>> getMyEnrolments() {
        List<EnrolmentResponse> enrolments = enrolmentService.getMyEnrolments();
        return ResponseEntity.ok(ApiResponse.success(enrolments));
    }

    @GetMapping("/courses/{courseId}/enrolments")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    @Operation(summary = "Get all enrolments for a course (Trainer/Admin)")
    public ResponseEntity<ApiResponse<List<EnrolmentResponse>>> getCourseEnrolments(@PathVariable Long courseId) {
        List<EnrolmentResponse> enrolments = enrolmentService.getCourseEnrolments(courseId);
        return ResponseEntity.ok(ApiResponse.success(enrolments));
    }

    @GetMapping("/enrolments/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get enrolment details by ID")
    public ResponseEntity<ApiResponse<EnrolmentResponse>> getEnrolmentById(@PathVariable Long id) {
        EnrolmentResponse enrolment = enrolmentService.getEnrolment(id);
        return ResponseEntity.ok(ApiResponse.success(enrolment));
    }
}
