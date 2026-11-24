package com.example.lms.content.dto;

import java.time.Instant;

public class LessonResponse {

    private Long id;
    private Long moduleId;
    private String title;
    private String contentType;
    private String resourceUrl;
    private String contentBody;
    private int durationMinutes;
    private int orderIndex;
    private boolean mandatory;
    private boolean completed;
    private Instant createdAt;

    public LessonResponse() {
    }

    public LessonResponse(Long id, Long moduleId, String title, String contentType, String resourceUrl,
                          String contentBody, int durationMinutes, int orderIndex, boolean mandatory,
                          boolean completed, Instant createdAt) {
        this.id = id;
        this.moduleId = moduleId;
        this.title = title;
        this.contentType = contentType;
        this.resourceUrl = resourceUrl;
        this.contentBody = contentBody;
        this.durationMinutes = durationMinutes;
        this.orderIndex = orderIndex;
        this.mandatory = mandatory;
        this.completed = completed;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getModuleId() {
        return moduleId;
    }

    public void setModuleId(Long moduleId) {
        this.moduleId = moduleId;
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

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
