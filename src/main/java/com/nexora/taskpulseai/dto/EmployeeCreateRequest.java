package com.nexora.taskpulseai.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeCreateRequest {
    @NotNull(message = "User ID cannot be null")
    private Long userId;

    private String department;
    private String skills;
    private Double capacityHours;
    private Long reportingManagerId;
}
