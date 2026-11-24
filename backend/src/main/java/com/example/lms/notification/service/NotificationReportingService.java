package com.example.lms.notification.service;

import com.example.lms.notification.dto.AdminDashboardSummary;
import com.example.lms.notification.dto.NotificationResponse;

import java.util.List;

public interface NotificationReportingService {
    List<NotificationResponse> getMyNotifications();
    NotificationResponse markAsRead(Long notificationId);
    void markAllAsRead();
    long getUnreadCount();
    AdminDashboardSummary getDashboardSummary(String teamId);
}
