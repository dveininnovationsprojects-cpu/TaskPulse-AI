package com.nexora.taskpulseai.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class TeamWorkloadDto {
    private Long employeeId;
    private String employeeName;
    private int assignedTasks;
    private int completedTasks;
    private double workloadScore; // 0-100, where > 80 is high
    private String workloadStatus; // e.g., "Underutilized", "Balanced", "Overloaded"
}
