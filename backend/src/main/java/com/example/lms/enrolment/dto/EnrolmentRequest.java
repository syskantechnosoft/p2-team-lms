package com.example.lms.enrolment.dto;

public class EnrolmentRequest {

    private String teamId;

    public EnrolmentRequest() {
    }

    public EnrolmentRequest(String teamId) {
        this.teamId = teamId;
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }
}
