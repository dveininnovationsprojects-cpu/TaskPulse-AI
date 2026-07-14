package com.nexora.taskpulseai.dto;

import com.nexora.taskpulseai.model.ProjectPriority;
import com.nexora.taskpulseai.model.ProjectStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ProjectUpdateRequest {
    private String projectName;
    private String clientName;
    private Long ownerId; // To update the owner of the project
    private LocalDate startDate;
    private LocalDate deadline;
    private ProjectStatus status;
    private ProjectPriority priority;
}
