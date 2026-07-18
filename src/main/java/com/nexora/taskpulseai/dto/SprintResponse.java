package com.nexora.taskpulseai.dto;

import com.nexora.taskpulseai.model.Sprint;
import com.nexora.taskpulseai.model.SprintStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SprintResponse {
    private Long id;
    private Long projectId;
    private String projectName; // To show project name in response
    private String sprintName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String goal;
    private SprintStatus status;
    private Double capacityHours;

    public static SprintResponse fromSprint(Sprint sprint) {
        SprintResponse dto = new SprintResponse();
        dto.setId(sprint.getId());
        dto.setProjectId(sprint.getProject().getId());
        dto.setProjectName(sprint.getProject().getProjectName());
        dto.setSprintName(sprint.getSprintName());
        dto.setStartDate(sprint.getStartDate());
        dto.setEndDate(sprint.getEndDate());
        dto.setGoal(sprint.getGoal());
        dto.setStatus(sprint.getStatus());
        dto.setCapacityHours(sprint.getCapacityHours());
        return dto;
    }
}
