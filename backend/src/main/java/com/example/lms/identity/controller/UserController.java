package com.example.lms.identity.controller;

import com.example.lms.common.dto.ApiResponse;
import com.example.lms.common.security.SecurityUtils;
import com.example.lms.identity.dto.AssignRoleRequest;
import com.example.lms.identity.dto.ChangeStatusRequest;
import com.example.lms.identity.dto.UpdateProfileRequest;
import com.example.lms.identity.dto.UserProfileResponse;
import com.example.lms.identity.service.IdentityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "M1 - Users & Profile", description = "User profiles, roles, and status management")
@SecurityRequirement(name = "BearerAuth")
public class UserController {

    private final IdentityService identityService;

    public UserController(IdentityService identityService) {
        this.identityService = identityService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUser() {
        UserProfileResponse profile = identityService.getCurrentUserProfile();
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateCurrentUser(@Valid @RequestBody UpdateProfileRequest request) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        UserProfileResponse updated = identityService.updateProfile(currentUserId, request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updated));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all users (Admin only)")
    public ResponseEntity<ApiResponse<List<UserProfileResponse>>> getAllUsers(
            @RequestParam(required = false) String teamId) {
        List<UserProfileResponse> users = identityService.getAllUsers(teamId);
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @PostMapping("/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign a role to user (Admin only)")
    public ResponseEntity<ApiResponse<UserProfileResponse>> assignRole(
            @PathVariable Long id,
            @Valid @RequestBody AssignRoleRequest request) {
        UserProfileResponse response = identityService.assignRole(id, request);
        return ResponseEntity.ok(ApiResponse.success("Role assigned successfully", response));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Change user status (Admin only)")
    public ResponseEntity<ApiResponse<UserProfileResponse>> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeStatusRequest request) {
        UserProfileResponse response = identityService.changeStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("Status changed successfully", response));
    }
}
