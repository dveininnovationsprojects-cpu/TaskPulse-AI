package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.AiPredictionDTOs.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

@Service
public class AiIntegrationService {

    private final RestTemplate restTemplate;
    
    @org.springframework.beans.factory.annotation.Value("${ai.service.url:http://localhost:8000/ai}")
    private String pythonAiBaseUrl;

    public AiIntegrationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public DelayPredictionResponse predictDelay(DelayPredictionRequest request) {
        String url = pythonAiBaseUrl + "/predict-delay";
        ResponseEntity<DelayPredictionResponse> response = restTemplate.postForEntity(url, request, DelayPredictionResponse.class);
        return response.getBody();
    }

    public WorkloadScoreResponse scoreWorkload(WorkloadScoreRequest request) {
        String url = pythonAiBaseUrl + "/workload-score";
        ResponseEntity<WorkloadScoreResponse> response = restTemplate.postForEntity(url, request, WorkloadScoreResponse.class);
        return response.getBody();
    }

    public SprintRiskResponse predictSprintRisk(SprintRiskRequest request) {
        String url = pythonAiBaseUrl + "/sprint-risk";
        ResponseEntity<SprintRiskResponse> response = restTemplate.postForEntity(url, request, SprintRiskResponse.class);
        return response.getBody();
    }

    public RecommendEmployeeResponse recommendEmployee(RecommendEmployeeRequest request) {
        String url = pythonAiBaseUrl + "/recommend-assignee";
        ResponseEntity<RecommendEmployeeResponse> response = restTemplate.postForEntity(url, request, RecommendEmployeeResponse.class);
        return response.getBody();
    }
}