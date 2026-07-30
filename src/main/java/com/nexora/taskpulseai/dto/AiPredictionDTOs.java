package com.nexora.taskpulseai.dto;

import lombok.Data;
import java.util.List;

public class AiPredictionDTOs {

    // 1. Task Delay Prediction
    @Data
    public static class DelayPredictionRequest {
        private String task_id;
        private Double estimated_hours;
        private Double hours_logged;
        private Integer days_remaining;
        private Integer total_days;
        private Integer blocker_count;
        private Double employee_past_delay_rate;
    }

    @Data
    public static class DelayPredictionResponse {
        private String task_id;
        private Double delay_risk_score;
        private String risk_level;
    }

    // 2. Workload Scoring
    @Data
    public static class WorkloadScoreRequest {
        private String employee_id;
        private Double active_task_hours;
        private Double priority_weight;
        private Double available_capacity_hours;
    }

    @Data
    public static class WorkloadScoreResponse {
        private String employee_id;
        private Double workload_score;
        private String workload_level;
    }

    // 3. Sprint Risk Prediction
    @Data
    public static class SprintRiskRequest {
        private String sprint_id;
        private Double avg_task_delay_risk;
        private Double blocker_density;
        private Double planned_story_points;
        private Double completed_story_points;
    }

    @Data
    public static class SprintRiskResponse {
        private String sprint_id;
        private Double sprint_risk_score;
        private String risk_level;
    }

    // 4. Employee Recommendation
    @Data
    public static class RecommendEmployeeRequest {
        private String task_id;
        private List<String> required_skills;
        private List<CandidateDTO> candidates;
    }

    @Data
    public static class CandidateDTO {
        private String employee_id;
        private List<String> skills;
        private Double active_task_hours;
        private Double available_capacity_hours;
        private Double past_performance_score;
    }

    @Data
    public static class RecommendEmployeeResponse {
        private String task_id;
        private String recommended_employee_id;
        private Double recommendation_score;
        private String recommendation_level;
        private List<RankedCandidateDTO> ranked;
    }

    @Data
    public static class RankedCandidateDTO {
        private String employee_id;
        private Double score;
        private String level;
        private List<String> matching_skills;
    }
}