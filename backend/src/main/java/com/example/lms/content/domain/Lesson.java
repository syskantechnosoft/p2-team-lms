package com.example.lms.content.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "lessons")
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "module_id", nullable = false)
    private Long moduleId;

    @Column(length = 200, nullable = false)
    private String title;

    @Column(name = "content_type", length = 50, nullable = false)
    private String contentType = "ARTICLE"; // ARTICLE, VIDEO, QUIZ, LINK

    @Column(name = "resource_url", length = 500)
    private String resourceUrl;

    @Column(name = "content_body", columnDefinition = "TEXT")
    private String contentBody;

    @Column(name = "duration_minutes")
    private int durationMinutes = 15;

    @Column(name = "order_index", nullable = false)
    private int orderIndex = 1;

    @Column(name = "is_mandatory", nullable = false)
    private boolean mandatory = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Lesson() {
    }

    public Lesson(Long moduleId, String title, String contentType, String resourceUrl,
                  String contentBody, int durationMinutes, int orderIndex, boolean mandatory) {
        this.moduleId = moduleId;
        this.title = title;
        this.contentType = contentType != null ? contentType : "ARTICLE";
        this.resourceUrl = resourceUrl;
        this.contentBody = contentBody;
        this.durationMinutes = durationMinutes;
        this.orderIndex = orderIndex;
        this.mandatory = mandatory;
        this.createdAt = Instant.now();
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
