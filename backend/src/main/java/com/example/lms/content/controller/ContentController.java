package com.example.lms.content.controller;

import com.example.lms.common.dto.ApiResponse;
import com.example.lms.content.dto.*;
import com.example.lms.content.service.ContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "M3 - Learning Content & Delivery", description = "Modules, lessons, and progress tracking")
public class ContentController {

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    @PostMapping("/courses/{courseId}/modules")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Create a module in course (Trainer/Admin)")
    public ResponseEntity<ApiResponse<ModuleResponse>> createModule(
            @PathVariable Long courseId,
            @Valid @RequestBody ModuleCreateRequest request) {
        ModuleResponse module = contentService.createModule(courseId, request);
        return new ResponseEntity<>(ApiResponse.success("Module created successfully", module), HttpStatus.CREATED);
    }

    @PostMapping("/modules/{moduleId}/lessons")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Add a lesson to module (Trainer/Admin)")
    public ResponseEntity<ApiResponse<LessonResponse>> addLesson(
            @PathVariable Long moduleId,
            @Valid @RequestBody LessonCreateRequest request) {
        LessonResponse lesson = contentService.addLesson(moduleId, request);
        return new ResponseEntity<>(ApiResponse.success("Lesson created successfully", lesson), HttpStatus.CREATED);
    }

    @GetMapping("/courses/{courseId}/content")
    @Operation(summary = "Get full course curriculum and progress")
    public ResponseEntity<ApiResponse<CourseContentResponse>> getCourseContent(@PathVariable Long courseId) {
        CourseContentResponse response = contentService.getCourseContent(courseId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/lessons/{lessonId}/progress")
    @PreAuthorize("hasAnyRole('LEARNER', 'TRAINER', 'ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Update learner progress on a lesson")
    public ResponseEntity<ApiResponse<ProgressResponse>> updateProgress(
            @PathVariable Long lessonId,
            @RequestBody(required = false) ProgressUpdateRequest request) {
        if (request == null) {
            request = new ProgressUpdateRequest("COMPLETED");
        }
        ProgressResponse response = contentService.updateLessonProgress(lessonId, request);
        return ResponseEntity.ok(ApiResponse.success("Progress updated", response));
    }
}
