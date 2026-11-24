package com.example.lms.identity.service;

import com.example.lms.common.exception.BadRequestException;
import com.example.lms.common.exception.ConflictException;
import com.example.lms.common.exception.ResourceNotFoundException;
import com.example.lms.common.exception.UnauthorizedException;
import com.example.lms.common.security.JwtTokenProvider;
import com.example.lms.common.security.SecurityUtils;
import com.example.lms.common.security.UserPrincipal;
import com.example.lms.identity.domain.AccountStatus;
import com.example.lms.identity.domain.Role;
import com.example.lms.identity.domain.RoleName;
import com.example.lms.identity.domain.User;
import com.example.lms.identity.dto.*;
import com.example.lms.identity.repository.RoleRepository;
import com.example.lms.identity.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class IdentityServiceImpl implements IdentityService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public IdentityServiceImpl(UserRepository userRepository,
                               RoleRepository roleRepository,
                               PasswordEncoder passwordEncoder,
                               JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username '" + request.getUsername() + "' is already registered");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email '" + request.getEmail() + "' is already registered");
        }

        String teamId = (request.getTeamId() != null && !request.getTeamId().trim().isEmpty())
                ? request.getTeamId().trim() : "team-1";

        User user = new User(
                teamId,
                request.getUsername().trim(),
                request.getEmail().trim().toLowerCase(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName().trim()
        );

        // Determine Role
        RoleName roleName = RoleName.ROLE_LEARNER;
        if (request.getRole() != null && !request.getRole().trim().isEmpty()) {
            String requested = request.getRole().toUpperCase().trim();
            if (!requested.startsWith("ROLE_")) {
                requested = "ROLE_" + requested;
            }
            try {
                roleName = RoleName.valueOf(requested);
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid role specified: " + request.getRole());
            }
        }

        Role role = getOrCreateRole(roleName);
        user.getRoles().add(role);

        User savedUser = userRepository.save(user);

        Set<String> roleStrings = savedUser.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());

        UserPrincipal principal = UserPrincipal.create(
                savedUser.getId(),
                savedUser.getTeamId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getPasswordHash(),
                savedUser.getFullName(),
                savedUser.getStatus() == AccountStatus.ACTIVE,
                roleStrings
        );

        String token = tokenProvider.generateToken(principal);

        return new AuthResponse(
                token,
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getFullName(),
                savedUser.getTeamId(),
                roleStrings
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String input = request.getUsernameOrEmail().trim();
        User user = userRepository.findByUsernameOrEmail(input, input)
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new UnauthorizedException("Account is " + user.getStatus() + ". Please contact support.");
        }

        Set<String> roleStrings = user.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());

        UserPrincipal principal = UserPrincipal.create(
                user.getId(),
                user.getTeamId(),
                user.getUsername(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getFullName(),
                true,
                roleStrings
        );

        String token = tokenProvider.generateToken(principal);

        return new AuthResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getTeamId(),
                roleStrings
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return mapToProfile(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        return getProfile(currentUserId);
    }

    @Override
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setFullName(request.getFullName().trim());
        User updated = userRepository.save(user);
        return mapToProfile(updated);
    }

    @Override
    public UserProfileResponse assignRole(Long userId, AssignRoleRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        String roleStr = request.getRole().trim().toUpperCase();
        if (!roleStr.startsWith("ROLE_")) {
            roleStr = "ROLE_" + roleStr;
        }

        RoleName roleName;
        try {
            roleName = RoleName.valueOf(roleStr);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid role: " + request.getRole());
        }

        Role role = getOrCreateRole(roleName);
        user.getRoles().add(role);
        User updated = userRepository.save(user);
        return mapToProfile(updated);
    }

    @Override
    public UserProfileResponse changeStatus(Long userId, ChangeStatusRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        try {
            AccountStatus status = AccountStatus.valueOf(request.getStatus().trim().toUpperCase());
            user.setStatus(status);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status: " + request.getStatus());
        }

        User updated = userRepository.save(user);
        return mapToProfile(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserProfileResponse> getAllUsers(String teamId) {
        List<User> users = (teamId != null && !teamId.trim().isEmpty())
                ? userRepository.findByTeamId(teamId.trim())
                : userRepository.findAll();

        return users.stream().map(this::mapToProfile).collect(Collectors.toList());
    }

    private Role getOrCreateRole(RoleName roleName) {
        return roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(new Role(roleName, "Role " + roleName.name())));
    }

    private UserProfileResponse mapToProfile(User user) {
        Set<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());

        return new UserProfileResponse(
                user.getId(),
                user.getTeamId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getStatus().name(),
                roles,
                user.getCreatedAt()
        );
    }
}
