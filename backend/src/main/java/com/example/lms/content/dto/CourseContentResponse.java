package com.example.lms.content.dto;

import java.util.ArrayList;
import java.util.List;

public class CourseContentResponse {

    private Long courseId;
    private String courseTitle;
    private int totalModules;
    private int totalLessons;
    private double userProgressPercent;
    private List<ModuleResponse> modules = new ArrayList<>();

    public CourseContentResponse() {
    }

    public CourseContentResponse(Long courseId, String courseTitle, int totalModules, int totalLessons, double userProgressPercent, List<ModuleResponse> modules) {
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.totalModules = totalModules;
        this.totalLessons = totalLessons;
        this.userProgressPercent = userProgressPercent;
        this.modules = modules;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public int getTotalModules() {
        return totalModules;
    }

    public void setTotalModules(int totalModules) {
        this.totalModules = totalModules;
    }

    public int getTotalLessons() {
        return totalLessons;
    }

    public void setTotalLessons(int totalLessons) {
        this.totalLessons = totalLessons;
    }

    public double getUserProgressPercent() {
        return userProgressPercent;
    }

    public void setUserProgressPercent(double userProgressPercent) {
        this.userProgressPercent = userProgressPercent;
    }

    public List<ModuleResponse> getModules() {
        return modules;
    }

    public void setModules(List<ModuleResponse> modules) {
        this.modules = modules;
    }
}
