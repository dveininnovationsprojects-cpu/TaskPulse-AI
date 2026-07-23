package com.nexora.taskpulseai.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class BlockerRequestDTO {
    private Long taskId;
    private Long reportedById;
    private String reason;
    private LocalDate expectedResolutionDate;
}
