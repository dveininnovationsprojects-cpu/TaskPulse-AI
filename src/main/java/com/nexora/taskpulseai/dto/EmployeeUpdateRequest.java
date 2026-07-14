package com.nexora.taskpulseai.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeUpdateRequest {
    private String department;
    private String skills;
    private Double capacityHours;
    private Long reportingManagerId;
}
