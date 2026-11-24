package com.example.lms.identity.controller;

import com.example.lms.common.dto.ApiResponse;
import com.example.lms.identity.dto.AuthResponse;
import com.example.lms.identity.dto.LoginRequest;
import com.example.lms.identity.dto.RegisterRequest;
import com.example.lms.identity.service.IdentityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "M1 - Authentication & Identity", description = "User registration, authentication and JWT tokens")
public class AuthController {

    private final IdentityService identityService;

    public AuthController(IdentityService identityService) {
        this.identityService = identityService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Public endpoint to register as LEARNER, TRAINER or ADMIN")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = identityService.register(request);
        return new ResponseEntity<>(ApiResponse.success("User registered successfully", response), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and issue JWT", description = "Authenticates using username/email and password")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = identityService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Authentication successful", response));
    }
}
