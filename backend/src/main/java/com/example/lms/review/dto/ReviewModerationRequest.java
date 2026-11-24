package com.example.lms.review.dto;

import jakarta.validation.constraints.NotBlank;

public class ReviewModerationRequest {

    @NotBlank(message = "Status is required (APPROVED, REJECTED, PENDING)")
    private String status;

    public ReviewModerationRequest() {
    }

    public ReviewModerationRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
