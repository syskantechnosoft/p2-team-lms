package com.example.lms.notification.controller;

import com.example.lms.common.dto.ApiResponse;
import com.example.lms.notification.dto.AdminDashboardSummary;
import com.example.lms.notification.service.NotificationReportingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/reports")
@Tag(name = "M6 - Reporting & Metrics", description = "Administrative analytics, dashboard metrics and summaries")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminReportController {

    private final NotificationReportingService notificationService;

    public AdminReportController(NotificationReportingService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get aggregate system metrics and statistics (Admin only)")
    public ResponseEntity<ApiResponse<AdminDashboardSummary>> getSummaryMetrics(
            @RequestParam(required = false) String teamId) {
        AdminDashboardSummary summary = notificationService.getDashboardSummary(teamId);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }
}
