package com.example.lms.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CourseUpdateRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 200)
    private String title;

    private String description;

    @NotBlank(message = "Category is required")
    private String category;

    private String prerequisites;

    private String objectives;

    public CourseUpdateRequest() {
    }

    public CourseUpdateRequest(String title, String description, String category, String prerequisites, String objectives) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.prerequisites = prerequisites;
        this.objectives = objectives;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPrerequisites() {
        return prerequisites;
    }

    public void setPrerequisites(String prerequisites) {
        this.prerequisites = prerequisites;
    }

    public String getObjectives() {
        return objectives;
    }

    public void setObjectives(String objectives) {
        this.objectives = objectives;
    }
}
