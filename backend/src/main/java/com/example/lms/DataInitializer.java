package com.example.lms;

import com.example.lms.content.domain.CourseModule;
import com.example.lms.content.domain.Lesson;
import com.example.lms.content.repository.CourseModuleRepository;
import com.example.lms.content.repository.LessonRepository;
import com.example.lms.course.domain.Course;
import com.example.lms.course.domain.CourseStatus;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.enrolment.domain.Assessment;
import com.example.lms.enrolment.domain.Enrolment;
import com.example.lms.enrolment.domain.EnrolmentStatus;
import com.example.lms.enrolment.domain.Question;
import com.example.lms.enrolment.repository.AssessmentRepository;
import com.example.lms.enrolment.repository.EnrolmentRepository;
import com.example.lms.identity.domain.AccountStatus;
import com.example.lms.identity.domain.Role;
import com.example.lms.identity.domain.RoleName;
import com.example.lms.identity.domain.User;
import com.example.lms.identity.repository.RoleRepository;
import com.example.lms.identity.repository.UserRepository;
import com.example.lms.notification.domain.Notification;
import com.example.lms.notification.domain.NotificationType;
import com.example.lms.notification.repository.NotificationRepository;
import com.example.lms.review.domain.Review;
import com.example.lms.review.repository.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
@Profile("!test") // Runs in dev, stage, prod, sqlite, postgres, mysql (test uses isolated test fixtures)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final CourseModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final AssessmentRepository assessmentRepository;
    private final EnrolmentRepository enrolmentRepository;
    private final ReviewRepository reviewRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           CourseRepository courseRepository,
                           CourseModuleRepository moduleRepository,
                           LessonRepository lessonRepository,
                           AssessmentRepository assessmentRepository,
                           EnrolmentRepository enrolmentRepository,
                           ReviewRepository reviewRepository,
                           NotificationRepository notificationRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.moduleRepository = moduleRepository;
        this.lessonRepository = lessonRepository;
        this.assessmentRepository = assessmentRepository;
        this.enrolmentRepository = enrolmentRepository;
        this.reviewRepository = reviewRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Checking baseline roles and demo seed data...");

        Role roleAdmin = getOrCreateRole(RoleName.ROLE_ADMIN, "Administrator with system-wide privileges");
        Role roleTrainer = getOrCreateRole(RoleName.ROLE_TRAINER, "Trainer capable of authoring courses and assessments");
        Role roleLearner = getOrCreateRole(RoleName.ROLE_LEARNER, "Learner capable of enrolling, studying, and reviewing");

        // Seed Default Users if not present
        User admin = getOrCreateUser("admin", "admin@lms.example.com", "Admin@123", "System Administrator", "team-1", Set.of(roleAdmin, roleTrainer));
        User trainer = getOrCreateUser("trainer", "trainer@lms.example.com", "Trainer@123", "Lead Trainer John Doe", "team-1", Set.of(roleTrainer));
        User learner = getOrCreateUser("learner", "learner@lms.example.com", "Learner@123", "Alice Learner", "team-1", Set.of(roleLearner));

        // Seed Sample Course
        if (courseRepository.count() == 0) {
            log.info("Seeding demo course with curriculum, assessment and reviews...");

            Course course = new Course(
                    "team-1",
                    trainer.getId(),
                    "Enterprise Spring Boot & Next.js Monolith",
                    "Master modern full-stack development building scalable modular enterprise systems with Spring Boot, Next.js, JPA and Multi-DB support.",
                    "Software Engineering",
                    "Proficiency with Java 21, TypeScript, and basic relational databases.",
                    "Design and implement 6-module modular monoliths, build robust JWT security, integrate Tailwind Next.js frontends, and achieve 95%+ test coverage."
            );
            course.setStatus(CourseStatus.PUBLISHED);
            Course savedCourse = courseRepository.save(course);

            // Module 1
            CourseModule mod1 = new CourseModule(savedCourse.getId(), "Module 1: Modular Monolith Architecture", "Understanding the 6-module architecture and DB isolation", 1);
            CourseModule savedMod1 = moduleRepository.save(mod1);

            lessonRepository.save(new Lesson(savedMod1.getId(), "Introduction to Enterprise LMS Architecture", "ARTICLE", "https://docs.spring.io", "This lesson covers the principles of single-artifact modular monoliths.", 15, 1, true));
            lessonRepository.save(new Lesson(savedMod1.getId(), "ERD & Relational Data Modeling", "ARTICLE", "https://martinfowler.com", "Learn how each module defines independent tables while sharing the DB schema.", 20, 2, true));

            // Module 2
            CourseModule mod2 = new CourseModule(savedCourse.getId(), "Module 2: JWT Security & RBAC", "Enforcing security boundaries and authorization checks", 2);
            CourseModule savedMod2 = moduleRepository.save(mod2);

            lessonRepository.save(new Lesson(savedMod2.getId(), "Stateless JWT Authentication", "VIDEO", "https://jwt.io", "Deep dive into HMAC-SHA256 token issuance and expiration.", 25, 1, true));
            lessonRepository.save(new Lesson(savedMod2.getId(), "TDD Testing Strategies with JUnit 5 & Mockito", "ARTICLE", "https://junit.org", "Writing comprehensive unit, controller slice, and integration tests.", 30, 2, true));

            // Assessment
            Assessment assessment = new Assessment(savedCourse.getId(), "Enterprise Monolith Certification Quiz", "Validate your mastery of the LMS architecture and Spring Boot standards.", 70, 30);
            assessment.getQuestions().add(new Question(assessment, "Which architecture pattern is implemented in this LMS?", "Modular Monolith", "Microservices", "Serverless Functions", "Service-Oriented Architecture (SOA)", "A", 10));
            assessment.getQuestions().add(new Question(assessment, "What is the primary purpose of the team_id discriminator?", "Multi-tenant cloud billing", "Data isolation between 6 parallel teams sharing one schema", "Kafka topic partitioning", "Sharding across database nodes", "B", 10));
            assessment.getQuestions().add(new Question(assessment, "Which HTTP status code is returned when a learner attempts a duplicate enrolment?", "400 Bad Request", "401 Unauthorized", "409 Conflict", "403 Forbidden", "C", 10));
            assessment.getQuestions().add(new Question(assessment, "Which tool provides interactive API exploration in this application?", "Postman", "Swagger / OpenAPI 3", "GraphiQL", "SoapUI", "B", 10));
            assessmentRepository.save(assessment);

            // Enrol Alice
            Enrolment enrolment = new Enrolment("team-1", learner.getId(), savedCourse.getId());
            enrolment.setProgressPercent(100.0);
            enrolment.setStatus(EnrolmentStatus.COMPLETED);
            Enrolment savedEnrolment = enrolmentRepository.save(enrolment);

            // Add Review from Alice
            reviewRepository.save(new Review("team-1", savedEnrolment.getId(), savedCourse.getId(), learner.getId(), 5, "Outstanding curriculum! Clear module boundaries, robust JWT security, and flawless test coverage."));

            // Welcome Notification
            notificationRepository.save(new Notification(learner.getId(), "Welcome to Enterprise LMS", "Your account has been activated. Explore our catalogue and begin learning!", NotificationType.SYSTEM));
        }

        log.info("Baseline initialization complete.");
    }

    private Role getOrCreateRole(RoleName name, String description) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(new Role(name, description)));
    }

    private User getOrCreateUser(String username, String email, String password, String fullName, String teamId, Set<Role> roles) {
        return userRepository.findByUsername(username)
                .orElseGet(() -> {
                    User user = new User(teamId, username, email, passwordEncoder.encode(password), fullName);
                    user.setStatus(AccountStatus.ACTIVE);
                    user.setRoles(roles);
                    return userRepository.save(user);
                });
    }
}
