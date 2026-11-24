package com.example.lms.identity.dto;

import jakarta.validation.constraints.NotBlank;

public class ChangeStatusRequest {

    @NotBlank(message = "Status is required")
    private String status; // "ACTIVE", "INACTIVE", "SUSPENDED"

    public ChangeStatusRequest() {
    }

    public ChangeStatusRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
