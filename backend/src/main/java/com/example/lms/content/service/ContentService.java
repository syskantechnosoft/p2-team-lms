package com.example.lms.content.service;

import com.example.lms.content.dto.*;

public interface ContentService {
    ModuleResponse createModule(Long courseId, ModuleCreateRequest request);
    LessonResponse addLesson(Long moduleId, LessonCreateRequest request);
    CourseContentResponse getCourseContent(Long courseId);
    ProgressResponse updateLessonProgress(Long lessonId, ProgressUpdateRequest request);
    double calculateCourseProgress(Long courseId, Long learnerId, String teamId);
}
