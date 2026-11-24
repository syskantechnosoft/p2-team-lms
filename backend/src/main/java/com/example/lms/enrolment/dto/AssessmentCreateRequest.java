package com.example.lms.enrolment.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.ArrayList;
import java.util.List;

public class AssessmentCreateRequest {

    @NotBlank(message = "Assessment title is required")
    private String title;

    private String description;

    private int passingScore = 70;

    private int durationMinutes = 30;

    @NotEmpty(message = "Assessment must have at least one question")
    @Valid
    private List<QuestionDto> questions = new ArrayList<>();

    public AssessmentCreateRequest() {
    }

    public AssessmentCreateRequest(String title, String description, int passingScore, int durationMinutes, List<QuestionDto> questions) {
        this.title = title;
        this.description = description;
        this.passingScore = passingScore;
        this.durationMinutes = durationMinutes;
        this.questions = questions;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPassingScore() {
        return passingScore;
    }

    public void setPassingScore(int passingScore) {
        this.passingScore = passingScore;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public List<QuestionDto> getQuestions() {
        return questions;
    }

    public void setQuestions(List<QuestionDto> questions) {
        this.questions = questions;
    }
}
