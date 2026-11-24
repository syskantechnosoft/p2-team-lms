package com.example.lms.content.dto;

public class ProgressUpdateRequest {

    private String status = "COMPLETED"; // "NOT_STARTED", "IN_PROGRESS", "COMPLETED"

    public ProgressUpdateRequest() {
    }

    public ProgressUpdateRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
