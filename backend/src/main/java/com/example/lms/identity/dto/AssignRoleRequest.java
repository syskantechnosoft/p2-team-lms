package com.example.lms.identity.dto;

import jakarta.validation.constraints.NotBlank;

public class AssignRoleRequest {

    @NotBlank(message = "Role name is required")
    private String role; // e.g. "ROLE_ADMIN", "ROLE_TRAINER", "ROLE_LEARNER"

    public AssignRoleRequest() {
    }

    public AssignRoleRequest(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
