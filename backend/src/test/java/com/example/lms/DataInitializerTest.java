package com.example.lms;

import com.example.lms.content.domain.CourseModule;
import com.example.lms.content.repository.CourseModuleRepository;
import com.example.lms.content.repository.LessonRepository;
import com.example.lms.course.domain.Course;
import com.example.lms.course.repository.CourseRepository;
import com.example.lms.enrolment.domain.Enrolment;
import com.example.lms.enrolment.repository.AssessmentRepository;
import com.example.lms.enrolment.repository.EnrolmentRepository;
import com.example.lms.identity.domain.Role;
import com.example.lms.identity.domain.RoleName;
import com.example.lms.identity.domain.User;
import com.example.lms.identity.repository.RoleRepository;
import com.example.lms.identity.repository.UserRepository;
import com.example.lms.notification.repository.NotificationRepository;
import com.example.lms.review.repository.ReviewRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock
    private RoleRepository roleRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private CourseModuleRepository moduleRepository;
    @Mock
    private LessonRepository lessonRepository;
    @Mock
    private AssessmentRepository assessmentRepository;
    @Mock
    private EnrolmentRepository enrolmentRepository;
    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private DataInitializer dataInitializer;

    @Test
    @DisplayName("Should run initialization and seed baseline records when db empty")
    void testRun_EmptyDatabase() {
        Role adminRole = new Role(RoleName.ROLE_ADMIN, "Admin");
        adminRole.setId(1L);
        Role trainerRole = new Role(RoleName.ROLE_TRAINER, "Trainer");
        trainerRole.setId(2L);
        Role learnerRole = new Role(RoleName.ROLE_LEARNER, "Learner");
        learnerRole.setId(3L);

        when(roleRepository.findByName(RoleName.ROLE_ADMIN)).thenReturn(Optional.of(adminRole));
        when(roleRepository.findByName(RoleName.ROLE_TRAINER)).thenReturn(Optional.of(trainerRole));
        when(roleRepository.findByName(RoleName.ROLE_LEARNER)).thenReturn(Optional.of(learnerRole));

        User trainerUser = new User("team-1", "trainer", "trainer@lms.example.com", "hash", "Trainer");
        trainerUser.setId(10L);
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(trainerUser);

        when(courseRepository.count()).thenReturn(0L);

        Course savedCourse = new Course("team-1", 10L, "Course", "Desc", "Cat", "Pre", "Obj");
        savedCourse.setId(100L);
        when(courseRepository.save(any(Course.class))).thenReturn(savedCourse);

        CourseModule savedMod = new CourseModule(100L, "Mod 1", "Desc", 1);
        savedMod.setId(200L);
        when(moduleRepository.save(any(CourseModule.class))).thenReturn(savedMod);

        Enrolment savedEnrol = new Enrolment("team-1", 10L, 100L);
        savedEnrol.setId(300L);
        when(enrolmentRepository.save(any(Enrolment.class))).thenReturn(savedEnrol);

        dataInitializer.run();

        verify(courseRepository).save(any(Course.class));
        verify(assessmentRepository).save(any());
        verify(reviewRepository).save(any());
        verify(notificationRepository).save(any());
    }

    @Test
    @DisplayName("Should skip seeding course if already populated")
    void testRun_AlreadyPopulated() {
        Role adminRole = new Role(RoleName.ROLE_ADMIN, "Admin");
        Role trainerRole = new Role(RoleName.ROLE_TRAINER, "Trainer");
        Role learnerRole = new Role(RoleName.ROLE_LEARNER, "Learner");

        when(roleRepository.findByName(RoleName.ROLE_ADMIN)).thenReturn(Optional.of(adminRole));
        when(roleRepository.findByName(RoleName.ROLE_TRAINER)).thenReturn(Optional.of(trainerRole));
        when(roleRepository.findByName(RoleName.ROLE_LEARNER)).thenReturn(Optional.of(learnerRole));

        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(new User("team-1", "user", "email", "hash", "name")));
        when(courseRepository.count()).thenReturn(10L);

        dataInitializer.run();

        verify(courseRepository, never()).save(any(Course.class));
    }
}
