package com.example.lms.notification.dto;

import java.time.Instant;

public class AdminDashboardSummary {

    private long totalUsers;
    private long totalCourses;
    private long publishedCourses;
    private long draftCourses;
    private long archivedCourses;
    private long totalEnrolments;
    private long completedEnrolments;
    private long activeEnrolments;
    private long totalReviews;
    private long pendingReviews;
    private double overallAverageRating;
    private String teamId;
    private Instant generatedAt;

    public AdminDashboardSummary() {
        this.generatedAt = Instant.now();
    }

    public AdminDashboardSummary(long totalUsers, long totalCourses, long publishedCourses,
                                 long draftCourses, long archivedCourses, long totalEnrolments,
                                 long completedEnrolments, long activeEnrolments, long totalReviews,
                                 long pendingReviews, double overallAverageRating, String teamId) {
        this.totalUsers = totalUsers;
        this.totalCourses = totalCourses;
        this.publishedCourses = publishedCourses;
        this.draftCourses = draftCourses;
        this.archivedCourses = archivedCourses;
        this.totalEnrolments = totalEnrolments;
        this.completedEnrolments = completedEnrolments;
        this.activeEnrolments = activeEnrolments;
        this.totalReviews = totalReviews;
        this.pendingReviews = pendingReviews;
        this.overallAverageRating = overallAverageRating;
        this.teamId = teamId;
        this.generatedAt = Instant.now();
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalCourses() {
        return totalCourses;
    }

    public void setTotalCourses(long totalCourses) {
        this.totalCourses = totalCourses;
    }

    public long getPublishedCourses() {
        return publishedCourses;
    }

    public void setPublishedCourses(long publishedCourses) {
        this.publishedCourses = publishedCourses;
    }

    public long getDraftCourses() {
        return draftCourses;
    }

    public void setDraftCourses(long draftCourses) {
        this.draftCourses = draftCourses;
    }

    public long getArchivedCourses() {
        return archivedCourses;
    }

    public void setArchivedCourses(long archivedCourses) {
        this.archivedCourses = archivedCourses;
    }

    public long getTotalEnrolments() {
        return totalEnrolments;
    }

    public void setTotalEnrolments(long totalEnrolments) {
        this.totalEnrolments = totalEnrolments;
    }

    public long getCompletedEnrolments() {
        return completedEnrolments;
    }

    public void setCompletedEnrolments(long completedEnrolments) {
        this.completedEnrolments = completedEnrolments;
    }

    public long getActiveEnrolments() {
        return activeEnrolments;
    }

    public void setActiveEnrolments(long activeEnrolments) {
        this.activeEnrolments = activeEnrolments;
    }

    public long getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(long totalReviews) {
        this.totalReviews = totalReviews;
    }

    public long getPendingReviews() {
        return pendingReviews;
    }

    public void setPendingReviews(long pendingReviews) {
        this.pendingReviews = pendingReviews;
    }

    public double getOverallAverageRating() {
        return overallAverageRating;
    }

    public void setOverallAverageRating(double overallAverageRating) {
        this.overallAverageRating = overallAverageRating;
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Instant generatedAt) {
        this.generatedAt = generatedAt;
    }
}
