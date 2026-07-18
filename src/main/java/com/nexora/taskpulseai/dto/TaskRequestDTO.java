package com.nexora.taskpulseai.dto;

import com.nexora.taskpulseai.model.TaskPriority;
import com.nexora.taskpulseai.model.TaskStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TaskRequestDTO {
    private String taskName;
    private String description;
    private Long projectId;
    private Long sprintId;
    private Long assigneeId;
    private TaskStatus status;
    private TaskPriority priority;
    private Double estimatedHours;
    private String complexity;
    private LocalDate deadline;
}
