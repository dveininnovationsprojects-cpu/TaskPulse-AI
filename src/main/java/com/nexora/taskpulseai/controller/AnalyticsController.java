package com.nexora.taskpulseai.controller;

import com.nexora.taskpulseai.dto.AnalyticsQueryResponse;
import com.nexora.taskpulseai.service.AnalyticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/analytics")
@PreAuthorize("hasAnyRole('ADMIN', 'DATA_ANALYST')")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/task-completion-trend")
    public ResponseEntity<AnalyticsQueryResponse> getTaskCompletionTrend(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long projectId) {
        return ResponseEntity.ok(analyticsService.getTaskCompletionTrend(startDate, endDate, projectId));
    }

    @GetMapping("/project-status")
    public ResponseEntity<AnalyticsQueryResponse> getProjectStatusDistribution() {
        return ResponseEntity.ok(analyticsService.getProjectStatusDistribution());
    }

    @GetMapping("/employee-comparison")
    public ResponseEntity<AnalyticsQueryResponse> getEmployeeComparison(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        // This would call a new method in AnalyticsService, e.g., analyticsService.getEmployeeComparisonData(...)
        // For now, returning a placeholder response.
        return ResponseEntity.ok(new AnalyticsQueryResponse());
    }

    @GetMapping("/export")
    public ResponseEntity<String> exportData(
            @RequestParam String reportType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        // In a real implementation, this would generate a file (CSV, Excel) and return it.
        // For now, it returns a simple confirmation message.
        return ResponseEntity.ok("Export functionality for report type '" + reportType + "' is not yet implemented.");
    }
}
