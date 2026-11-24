package com.example.lms.course.controller;

import com.example.lms.common.dto.ApiResponse;
import com.example.lms.common.security.SecurityUtils;
import com.example.lms.course.dto.CourseCreateRequest;
import com.example.lms.course.dto.CourseResponse;
import com.example.lms.course.dto.CourseUpdateRequest;
import com.example.lms.course.service.CourseService;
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
@RequestMapping("/api/v1/courses")
@Tag(name = "M2 - Course & Curriculum", description = "Course catalogue, lifecycle, and search")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    @Operation(summary = "Search course catalogue", description = "Filter by title, category, status or team_id")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> searchCourses(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String teamId) {
        List<CourseResponse> courses = courseService.searchCourses(query, category, status, teamId);
        return ResponseEntity.ok(ApiResponse.success(courses));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get course by ID")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseById(@PathVariable Long id) {
        CourseResponse course = courseService.getCourseById(id);
        return ResponseEntity.ok(ApiResponse.success(course));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Create a new course (Trainer/Admin)")
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(@Valid @RequestBody CourseCreateRequest request) {
        CourseResponse course = courseService.createCourse(request);
        return new ResponseEntity<>(ApiResponse.success("Course created successfully", course), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Update course details (Owner Trainer/Admin)")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CourseUpdateRequest request) {
        CourseResponse course = courseService.updateCourse(id, request);
        return ResponseEntity.ok(ApiResponse.success("Course updated successfully", course));
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Publish course (Owner Trainer/Admin)")
    public ResponseEntity<ApiResponse<CourseResponse>> publishCourse(@PathVariable Long id) {
        CourseResponse course = courseService.publishCourse(id);
        return ResponseEntity.ok(ApiResponse.success("Course published successfully", course));
    }

    @PatchMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Archive course (Owner Trainer/Admin)")
    public ResponseEntity<ApiResponse<CourseResponse>> archiveCourse(@PathVariable Long id) {
        CourseResponse course = courseService.archiveCourse(id);
        return ResponseEntity.ok(ApiResponse.success("Course archived successfully", course));
    }

    @GetMapping("/my-courses")
    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Get current trainer's managed courses")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getMyCourses() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        List<CourseResponse> courses = courseService.getTrainerCourses(currentUserId);
        return ResponseEntity.ok(ApiResponse.success(courses));
    }
}
