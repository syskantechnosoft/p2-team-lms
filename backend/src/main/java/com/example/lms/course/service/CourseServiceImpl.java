package com.example.lms.course.service;

import com.example.lms.common.exception.BadRequestException;
import com.example.lms.common.exception.ForbiddenException;
import com.example.lms.common.exception.ResourceNotFoundException;
import com.example.lms.common.security.SecurityUtils;
import com.example.lms.course.domain.Course;
import com.example.lms.course.domain.CourseStatus;
import com.example.lms.course.dto.CourseCreateRequest;
import com.example.lms.course.dto.CourseResponse;
import com.example.lms.course.dto.CourseUpdateRequest;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.identity.domain.User;
import com.example.lms.identity.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseServiceImpl(CourseRepository courseRepository, UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    @Override
    public CourseResponse createCourse(CourseCreateRequest request) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String teamId = (request.getTeamId() != null && !request.getTeamId().trim().isEmpty())
                ? request.getTeamId().trim()
                : SecurityUtils.getCurrentTeamId();

        Course course = new Course(
                teamId,
                currentUserId,
                request.getTitle().trim(),
                request.getDescription(),
                request.getCategory().trim(),
                request.getPrerequisites(),
                request.getObjectives()
        );

        Course saved = courseRepository.save(course);
        return mapToResponse(saved);
    }

    @Override
    public CourseResponse updateCourse(Long courseId, CourseUpdateRequest request) {
        Course course = getCourseEntity(courseId);
        checkOwnership(course);

        course.setTitle(request.getTitle().trim());
        course.setDescription(request.getDescription());
        course.setCategory(request.getCategory().trim());
        course.setPrerequisites(request.getPrerequisites());
        course.setObjectives(request.getObjectives());

        Course updated = courseRepository.save(course);
        return mapToResponse(updated);
    }

    @Override
    public CourseResponse publishCourse(Long courseId) {
        Course course = getCourseEntity(courseId);
        checkOwnership(course);

        if (course.getStatus() == CourseStatus.ARCHIVED) {
            throw new BadRequestException("Cannot directly publish an archived course");
        }

        course.setStatus(CourseStatus.PUBLISHED);
        Course updated = courseRepository.save(course);
        return mapToResponse(updated);
    }

    @Override
    public CourseResponse archiveCourse(Long courseId) {
        Course course = getCourseEntity(courseId);
        checkOwnership(course);

        course.setStatus(CourseStatus.ARCHIVED);
        Course updated = courseRepository.save(course);
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long courseId) {
        Course course = getCourseEntity(courseId);
        return mapToResponse(course);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> searchCourses(String query, String category, String status, String teamId) {
        CourseStatus courseStatus = null;
        if (status != null && !status.trim().isEmpty()) {
            try {
                courseStatus = CourseStatus.valueOf(status.toUpperCase().trim());
            } catch (IllegalArgumentException e) {
                // Ignore or leave as null
            }
        }

        List<Course> courses = courseRepository.searchCourses(query, category, courseStatus, teamId);
        return courses.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getTrainerCourses(Long trainerId) {
        List<Course> courses = courseRepository.findByTrainerId(trainerId);
        return courses.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private Course getCourseEntity(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
    }

    private void checkOwnership(Course course) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.hasRole("ADMIN");
        if (!isAdmin && !Objects.equals(course.getTrainerId(), currentUserId)) {
            throw new ForbiddenException("You do not own this course and cannot modify it");
        }
    }

    private CourseResponse mapToResponse(Course course) {
        String trainerName = userRepository.findById(course.getTrainerId())
                .map(User::getFullName)
                .orElse("Unknown Trainer");

        return new CourseResponse(
                course.getId(),
                course.getTeamId(),
                course.getTrainerId(),
                trainerName,
                course.getTitle(),
                course.getDescription(),
                course.getCategory(),
                course.getStatus().name(),
                course.getPrerequisites(),
                course.getObjectives(),
                course.getCreatedAt(),
                course.getUpdatedAt()
        );
    }
}
