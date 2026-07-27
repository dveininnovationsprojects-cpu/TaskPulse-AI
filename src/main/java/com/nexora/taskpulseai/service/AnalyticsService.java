package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.AnalyticsQueryResponse;
import com.nexora.taskpulseai.model.Project; // Added import for Project
import com.nexora.taskpulseai.model.ProjectStatus;
import com.nexora.taskpulseai.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final ProjectRepository projectRepository;

    public AnalyticsService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    /**
     * Placeholder method for trend analysis.
     * In a real scenario, this would query the Task/WorkLog tables.
     */
    public AnalyticsQueryResponse getTaskCompletionTrend(LocalDate startDate, LocalDate endDate, Long projectId) {
        AnalyticsQueryResponse response = new AnalyticsQueryResponse();
        response.setQueryTitle("Task Completion Trend");

        Map<String, String> params = new HashMap<>();
        params.put("startDate", startDate.toString());
        params.put("endDate", endDate.toString());
        params.put("projectId", projectId != null ? projectId.toString() : "All");
        response.setQueryParameters(params);

        // ** MOCK DATA **
        // In a real implementation, you would query the database to get this data.
        // e.g., SELECT DATE_TRUNC('week', completion_date) as week, COUNT(*) as completed_tasks
        //      FROM tasks WHERE ... GROUP BY week ORDER BY week;
        Map<String, Integer> mockTrendData = new HashMap<>();
        mockTrendData.put("2026-07-01", 15);
        mockTrendData.put("2026-07-08", 22);
        mockTrendData.put("2026-07-15", 18);
        response.setResults(List.of(mockTrendData));

        return response;
    }

    /**
     * Gets the distribution of projects by their status.
     */
    public AnalyticsQueryResponse getProjectStatusDistribution() {
        AnalyticsQueryResponse response = new AnalyticsQueryResponse();
        response.setQueryTitle("Project Status Distribution");

        // This query would be more efficient if done directly in the repository
        Map<ProjectStatus, Long> statusCounts = projectRepository.findAll().stream()
                .collect(Collectors.groupingBy(Project::getStatus, Collectors.counting()));

        response.setResults(List.of(statusCounts));
        return response;
    }
}
