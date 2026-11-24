package com.example.lms.identity.service;

import com.example.lms.common.exception.BadRequestException;
import com.example.lms.common.exception.ConflictException;
import com.example.lms.common.exception.ResourceNotFoundException;
import com.example.lms.common.exception.UnauthorizedException;
import com.example.lms.common.security.JwtTokenProvider;
import com.example.lms.common.security.UserPrincipal;
import com.example.lms.identity.domain.AccountStatus;
import com.example.lms.identity.domain.Role;
import com.example.lms.identity.domain.RoleName;
import com.example.lms.identity.domain.User;
import com.example.lms.identity.dto.*;
import com.example.lms.identity.repository.RoleRepository;
import com.example.lms.identity.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IdentityServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    @InjectMocks
    private IdentityServiceImpl identityService;

    private User sampleUser;
    private Role sampleRole;

    @BeforeEach
    void setUp() {
        sampleRole = new Role(RoleName.ROLE_LEARNER, "Learner Role");
        sampleRole.setId(1L);

        sampleUser = new User("team-1", "john_doe", "john@example.com", "encoded_pass", "John Doe");
        sampleUser.setId(10L);
        sampleUser.getRoles().add(sampleRole);
    }

    @Test
    @DisplayName("Should successfully register a new user")
    void testRegister_Success() {
        RegisterRequest request = new RegisterRequest("john_doe", "john@example.com", "secret123", "John Doe", "ROLE_LEARNER", "team-1");

        when(userRepository.existsByUsername("john_doe")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.ROLE_LEARNER)).thenReturn(Optional.of(sampleRole));
        when(passwordEncoder.encode("secret123")).thenReturn("encoded_pass");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(tokenProvider.generateToken(any(UserPrincipal.class))).thenReturn("mock_jwt_token");

        AuthResponse response = identityService.register(request);

        assertNotNull(response);
        assertEquals("mock_jwt_token", response.getToken());
        assertEquals("john_doe", response.getUsername());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw ConflictException when username exists")
    void testRegister_DuplicateUsername() {
        RegisterRequest request = new RegisterRequest("john_doe", "john@example.com", "secret123", "John Doe", "ROLE_LEARNER", "team-1");
        when(userRepository.existsByUsername("john_doe")).thenReturn(true);

        assertThrows(ConflictException.class, () -> identityService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw ConflictException when email exists")
    void testRegister_DuplicateEmail() {
        RegisterRequest request = new RegisterRequest("john_doe", "john@example.com", "secret123", "John Doe", "ROLE_LEARNER", "team-1");
        when(userRepository.existsByUsername("john_doe")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThrows(ConflictException.class, () -> identityService.register(request));
    }

    @Test
    @DisplayName("Should throw BadRequestException when role is invalid")
    void testRegister_InvalidRole() {
        RegisterRequest request = new RegisterRequest("john_doe", "john@example.com", "secret123", "John Doe", "INVALID_ROLE", "team-1");
        when(userRepository.existsByUsername("john_doe")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> identityService.register(request));
    }

    @Test
    @DisplayName("Should successfully authenticate user and issue JWT")
    void testLogin_Success() {
        LoginRequest request = new LoginRequest("john_doe", "secret123");

        when(userRepository.findByUsernameOrEmail("john_doe", "john_doe")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("secret123", "encoded_pass")).thenReturn(true);
        when(tokenProvider.generateToken(any(UserPrincipal.class))).thenReturn("mock_login_jwt");

        AuthResponse response = identityService.login(request);

        assertNotNull(response);
        assertEquals("mock_login_jwt", response.getToken());
        assertEquals("john_doe", response.getUsername());
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when password does not match")
    void testLogin_InvalidPassword() {
        LoginRequest request = new LoginRequest("john_doe", "wrong_password");

        when(userRepository.findByUsernameOrEmail("john_doe", "john_doe")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrong_password", "encoded_pass")).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> identityService.login(request));
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user not found")
    void testLogin_UserNotFound() {
        LoginRequest request = new LoginRequest("unknown", "secret");
        when(userRepository.findByUsernameOrEmail("unknown", "unknown")).thenReturn(Optional.empty());

        assertThrows(UnauthorizedException.class, () -> identityService.login(request));
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user account is inactive")
    void testLogin_InactiveUser() {
        sampleUser.setStatus(AccountStatus.INACTIVE);
        LoginRequest request = new LoginRequest("john_doe", "secret123");

        when(userRepository.findByUsernameOrEmail("john_doe", "john_doe")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("secret123", "encoded_pass")).thenReturn(true);

        assertThrows(UnauthorizedException.class, () -> identityService.login(request));
    }

    @Test
    @DisplayName("Should return user profile by ID")
    void testGetProfile_Success() {
        when(userRepository.findById(10L)).thenReturn(Optional.of(sampleUser));

        UserProfileResponse profile = identityService.getProfile(10L);

        assertNotNull(profile);
        assertEquals(10L, profile.getId());
        assertEquals("john_doe", profile.getUsername());
        assertTrue(profile.getRoles().contains("ROLE_LEARNER"));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user profile not found")
    void testGetProfile_NotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> identityService.getProfile(99L));
    }

    @Test
    @DisplayName("Should update user profile")
    void testUpdateProfile_Success() {
        UpdateProfileRequest request = new UpdateProfileRequest("John Updated Doe");
        when(userRepository.findById(10L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        UserProfileResponse response = identityService.updateProfile(10L, request);

        assertNotNull(response);
        assertEquals("John Updated Doe", sampleUser.getFullName());
    }

    @Test
    @DisplayName("Should assign a role to user")
    void testAssignRole_Success() {
        AssignRoleRequest request = new AssignRoleRequest("ROLE_TRAINER");
        Role trainerRole = new Role(RoleName.ROLE_TRAINER, "Trainer Role");

        when(userRepository.findById(10L)).thenReturn(Optional.of(sampleUser));
        when(roleRepository.findByName(RoleName.ROLE_TRAINER)).thenReturn(Optional.of(trainerRole));
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        UserProfileResponse response = identityService.assignRole(10L, request);

        assertNotNull(response);
        verify(userRepository).save(sampleUser);
    }

    @Test
    @DisplayName("Should throw BadRequestException when assigned role is invalid")
    void testAssignRole_Invalid() {
        AssignRoleRequest request = new AssignRoleRequest("ROLE_BOGUS");
        when(userRepository.findById(10L)).thenReturn(Optional.of(sampleUser));

        assertThrows(BadRequestException.class, () -> identityService.assignRole(10L, request));
    }

    @Test
    @DisplayName("Should change user account status")
    void testChangeStatus_Success() {
        ChangeStatusRequest request = new ChangeStatusRequest("SUSPENDED");
        when(userRepository.findById(10L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        UserProfileResponse response = identityService.changeStatus(10L, request);

        assertNotNull(response);
        assertEquals(AccountStatus.SUSPENDED, sampleUser.getStatus());
    }

    @Test
    @DisplayName("Should list all users filtered by teamId")
    void testGetAllUsers() {
        when(userRepository.findByTeamId("team-1")).thenReturn(List.of(sampleUser));

        List<UserProfileResponse> users = identityService.getAllUsers("team-1");

        assertNotNull(users);
        assertEquals(1, users.size());
    }
}
