package com.nexora.taskpulseai.dto;

import com.nexora.taskpulseai.model.SprintStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SprintUpdateRequest {
    private String sprintName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String goal;
    private SprintStatus status;
    private Double capacityHours;
}
