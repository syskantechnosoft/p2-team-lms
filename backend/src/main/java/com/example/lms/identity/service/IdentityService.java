package com.example.lms.identity.service;

import com.example.lms.identity.dto.*;

import java.util.List;

public interface IdentityService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserProfileResponse getProfile(Long userId);
    UserProfileResponse getCurrentUserProfile();
    UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request);
    UserProfileResponse assignRole(Long userId, AssignRoleRequest request);
    UserProfileResponse changeStatus(Long userId, ChangeStatusRequest request);
    List<UserProfileResponse> getAllUsers(String teamId);
}
