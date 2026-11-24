package com.example.lms.content.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LessonCreateRequest {

    @NotBlank(message = "Lesson title is required")
    @Size(min = 2, max = 200)
    private String title;

    private String contentType = "ARTICLE";

    private String resourceUrl;

    private String contentBody;

    private int durationMinutes = 15;

    private int orderIndex = 1;

    private boolean mandatory = true;

    public LessonCreateRequest() {
    }

    public LessonCreateRequest(String title, String contentType, String resourceUrl, String contentBody, int durationMinutes, int orderIndex, boolean mandatory) {
        this.title = title;
        this.contentType = contentType;
        this.resourceUrl = resourceUrl;
        this.contentBody = contentBody;
        this.durationMinutes = durationMinutes;
        this.orderIndex = orderIndex;
        this.mandatory = mandatory;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getResourceUrl() {
        return resourceUrl;
    }

    public void setResourceUrl(String resourceUrl) {
        this.resourceUrl = resourceUrl;
    }

    public String getContentBody() {
        return contentBody;
    }

    public void setContentBody(String contentBody) {
        this.contentBody = contentBody;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }

    public boolean isMandatory() {
        return mandatory;
    }

    public void setMandatory(boolean mandatory) {
        this.mandatory = mandatory;
    }
}
