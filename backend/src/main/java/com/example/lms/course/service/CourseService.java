package com.example.lms.course.service;

import com.example.lms.course.dto.CourseCreateRequest;
import com.example.lms.course.dto.CourseResponse;
import com.example.lms.course.dto.CourseUpdateRequest;

import java.util.List;

public interface CourseService {
    CourseResponse createCourse(CourseCreateRequest request);
    CourseResponse updateCourse(Long courseId, CourseUpdateRequest request);
    CourseResponse publishCourse(Long courseId);
    CourseResponse archiveCourse(Long courseId);
    CourseResponse getCourseById(Long courseId);
    List<CourseResponse> searchCourses(String query, String category, String status, String teamId);
    List<CourseResponse> getTrainerCourses(Long trainerId);
}
