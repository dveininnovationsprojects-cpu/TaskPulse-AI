package com.nexora.taskpulseai.dto;

import com.nexora.taskpulseai.model.SprintStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SprintCreateRequest {
    @NotNull(message = "Project ID cannot be null")
    private Long projectId;

    @NotBlank(message = "Sprint name cannot be empty")
    private String sprintName;

    @NotNull(message = "Start date cannot be null")
    private LocalDate startDate;

    @NotNull(message = "End date cannot be null")
    private LocalDate endDate;

    private String goal;
    private SprintStatus status = SprintStatus.PLANNING; // Default status
    private Double capacityHours;
}
