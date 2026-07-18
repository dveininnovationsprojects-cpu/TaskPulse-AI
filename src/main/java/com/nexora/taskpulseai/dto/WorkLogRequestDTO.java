package com.nexora.taskpulseai.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class WorkLogRequestDTO {
    private Long taskId;
    private Long userId;
    private Double loggedHours;
    private LocalDate logDate;
    private String description;
    private String notes;
    private Double progressPercent;
}
