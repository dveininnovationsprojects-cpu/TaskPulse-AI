package com.nexora.taskpulseai.controller;

import com.nexora.taskpulseai.dto.AiPredictionDTOs.*;
import com.nexora.taskpulseai.service.AiIntegrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AiIntegrationController {

    private final AiIntegrationService aiIntegrationService;

    public AiIntegrationController(AiIntegrationService aiIntegrationService) {
        this.aiIntegrationService = aiIntegrationService;
    }

    @PostMapping("/predict-delay")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEAD', 'DEVELOPER')")
    public ResponseEntity<DelayPredictionResponse> predictDelay(@RequestBody DelayPredictionRequest request) {
        return ResponseEntity.ok(aiIntegrationService.predictDelay(request));
    }

    @PostMapping("/workload-score")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEAD')")
    public ResponseEntity<WorkloadScoreResponse> scoreWorkload(@RequestBody WorkloadScoreRequest request) {
        return ResponseEntity.ok(aiIntegrationService.scoreWorkload(request));
    }

    @PostMapping("/sprint-risk")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<SprintRiskResponse> predictSprintRisk(@RequestBody SprintRiskRequest request) {
        return ResponseEntity.ok(aiIntegrationService.predictSprintRisk(request));
    }

    @PostMapping("/recommend-employee")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEAD')")
    public ResponseEntity<RecommendEmployeeResponse> recommendEmployee(@RequestBody RecommendEmployeeRequest request) {
        return ResponseEntity.ok(aiIntegrationService.recommendEmployee(request));
    }
}