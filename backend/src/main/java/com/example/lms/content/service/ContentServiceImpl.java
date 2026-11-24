package com.example.lms.content.service;

import com.example.lms.common.exception.BadRequestException;
import com.example.lms.common.exception.ForbiddenException;
import com.example.lms.common.exception.ResourceNotFoundException;
import com.example.lms.common.security.SecurityUtils;
import com.example.lms.content.domain.CourseModule;
import com.example.lms.content.domain.LearnerProgress;
import com.example.lms.content.domain.Lesson;
import com.example.lms.content.domain.ProgressStatus;
import com.example.lms.content.dto.*;
import com.example.lms.content.repository.CourseModuleRepository;
import com.example.lms.content.repository.LearnerProgressRepository;
import com.example.lms.content.repository.LessonRepository;
import com.example.lms.course.domain.Course;
import com.example.lms.course.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ContentServiceImpl implements ContentService {

    private final CourseModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final LearnerProgressRepository progressRepository;
    private final CourseRepository courseRepository;

    public ContentServiceImpl(CourseModuleRepository moduleRepository,
                              LessonRepository lessonRepository,
                              LearnerProgressRepository progressRepository,
                              CourseRepository courseRepository) {
        this.moduleRepository = moduleRepository;
        this.lessonRepository = lessonRepository;
        this.progressRepository = progressRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    public ModuleResponse createModule(Long courseId, ModuleCreateRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        checkCourseOwnership(course);

        int order = request.getOrderIndex();
        if (order <= 0) {
            order = moduleRepository.countByCourseId(courseId) + 1;
        }

        CourseModule module = new CourseModule(courseId, request.getTitle().trim(), request.getDescription(), order);
        CourseModule saved = moduleRepository.save(module);

        return new ModuleResponse(saved.getId(), saved.getCourseId(), saved.getTitle(), saved.getDescription(), saved.getOrderIndex(), saved.getCreatedAt());
    }

    @Override
    public LessonResponse addLesson(Long moduleId, LessonCreateRequest request) {
        CourseModule module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found with id: " + moduleId));

        Course course = courseRepository.findById(module.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found for module"));

        checkCourseOwnership(course);

        int order = request.getOrderIndex();
        if (order <= 0) {
            order = lessonRepository.countByModuleId(moduleId) + 1;
        }

        Lesson lesson = new Lesson(
                moduleId,
                request.getTitle().trim(),
                request.getContentType(),
                request.getResourceUrl(),
                request.getContentBody(),
                request.getDurationMinutes(),
                order,
                request.isMandatory()
        );

        Lesson saved = lessonRepository.save(lesson);

        return new LessonResponse(
                saved.getId(),
                saved.getModuleId(),
                saved.getTitle(),
                saved.getContentType(),
                saved.getResourceUrl(),
                saved.getContentBody(),
                saved.getDurationMinutes(),
                saved.getOrderIndex(),
                saved.isMandatory(),
                false,
                saved.getCreatedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public CourseContentResponse getCourseContent(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        Long currentUserId = null;
        String teamId = "team-1";
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
            teamId = SecurityUtils.getCurrentTeamId();
        } catch (Exception e) {
            // Unauthenticated or anonymous user
        }

        List<CourseModule> modules = moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        List<Long> moduleIds = modules.stream().map(CourseModule::getId).collect(Collectors.toList());

        List<Lesson> allLessons = moduleIds.isEmpty() ? Collections.emptyList() : lessonRepository.findByModuleIdIn(moduleIds);
        Map<Long, List<Lesson>> lessonsByModule = allLessons.stream().collect(Collectors.groupingBy(Lesson::getModuleId));

        // Get completed lessons for current user
        Set<Long> completedLessonIds = new HashSet<>();
        if (currentUserId != null) {
            List<LearnerProgress> progresses = progressRepository.findByTeamIdAndLearnerId(teamId, currentUserId);
            for (LearnerProgress lp : progresses) {
                if (lp.getStatus() == ProgressStatus.COMPLETED) {
                    completedLessonIds.add(lp.getLessonId());
                }
            }
        }

        List<ModuleResponse> moduleResponses = new ArrayList<>();
        int totalLessonCount = allLessons.size();

        for (CourseModule mod : modules) {
            ModuleResponse modResp = new ModuleResponse(mod.getId(), mod.getCourseId(), mod.getTitle(), mod.getDescription(), mod.getOrderIndex(), mod.getCreatedAt());
            List<Lesson> modLessons = lessonsByModule.getOrDefault(mod.getId(), Collections.emptyList());
            modLessons.sort(Comparator.comparingInt(Lesson::getOrderIndex));

            List<LessonResponse> lessonResponses = modLessons.stream().map(l -> new LessonResponse(
                    l.getId(),
                    l.getModuleId(),
                    l.getTitle(),
                    l.getContentType(),
                    l.getResourceUrl(),
                    l.getContentBody(),
                    l.getDurationMinutes(),
                    l.getOrderIndex(),
                    l.isMandatory(),
                    completedLessonIds.contains(l.getId()),
                    l.getCreatedAt()
            )).collect(Collectors.toList());

            modResp.setLessons(lessonResponses);
            moduleResponses.add(modResp);
        }

        double userProgress = (currentUserId != null) ? calculateCourseProgress(courseId, currentUserId, teamId) : 0.0;

        return new CourseContentResponse(
                course.getId(),
                course.getTitle(),
                modules.size(),
                totalLessonCount,
                userProgress,
                moduleResponses
        );
    }

    @Override
    public ProgressResponse updateLessonProgress(Long lessonId, ProgressUpdateRequest request) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found with id: " + lessonId));

        CourseModule module = moduleRepository.findById(lesson.getModuleId())
                .orElseThrow(() -> new ResourceNotFoundException("Module not found for lesson"));

        Long learnerId = SecurityUtils.getCurrentUserId();
        String teamId = SecurityUtils.getCurrentTeamId();

        ProgressStatus status;
        try {
            status = ProgressStatus.valueOf(request.getStatus().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            status = ProgressStatus.COMPLETED;
        }

        Optional<LearnerProgress> existing = progressRepository.findByTeamIdAndLearnerIdAndLessonId(teamId, learnerId, lessonId);
        LearnerProgress progress;
        if (existing.isPresent()) {
            progress = existing.get();
            progress.setStatus(status);
            progress.setCompletedAt(Instant.now());
        } else {
            progress = new LearnerProgress(teamId, learnerId, lessonId, status);
        }

        progressRepository.save(progress);

        double progressPercent = calculateCourseProgress(module.getCourseId(), learnerId, teamId);

        return new ProgressResponse(lessonId, module.getCourseId(), status.name(), progressPercent, progress.getCompletedAt());
    }

    @Override
    @Transactional(readOnly = true)
    public double calculateCourseProgress(Long courseId, Long learnerId, String teamId) {
        List<CourseModule> modules = moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        if (modules.isEmpty()) {
            return 0.0;
        }

        List<Long> moduleIds = modules.stream().map(CourseModule::getId).collect(Collectors.toList());
        List<Lesson> lessons = lessonRepository.findByModuleIdIn(moduleIds);
        if (lessons.isEmpty()) {
            return 0.0;
        }

        List<Long> mandatoryLessonIds = lessons.stream()
                .filter(Lesson::isMandatory)
                .map(Lesson::getId)
                .collect(Collectors.toList());

        if (mandatoryLessonIds.isEmpty()) {
            mandatoryLessonIds = lessons.stream().map(Lesson::getId).collect(Collectors.toList());
        }

        long completedMandatoryCount = progressRepository.countByTeamIdAndLearnerIdAndLessonIdInAndStatus(
                teamId, learnerId, mandatoryLessonIds, ProgressStatus.COMPLETED);

        double percent = ((double) completedMandatoryCount / mandatoryLessonIds.size()) * 100.0;
        return Math.round(percent * 10.0) / 10.0;
    }

    private void checkCourseOwnership(Course course) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.hasRole("ADMIN");
        if (!isAdmin && !Objects.equals(course.getTrainerId(), currentUserId)) {
            throw new ForbiddenException("Only the course owner trainer or admin can modify curriculum content");
        }
    }
}
