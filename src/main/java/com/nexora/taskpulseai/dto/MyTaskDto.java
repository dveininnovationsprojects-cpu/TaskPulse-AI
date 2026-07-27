package com.nexora.taskpulseai.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class MyTaskDto {
    private Long taskId;
    private String taskName;
    private String projectName;
    private String status; // e.g., "In Progress", "Blocked"
    private LocalDate deadline;
    private String priority; // e.g., "High", "Medium"
}
