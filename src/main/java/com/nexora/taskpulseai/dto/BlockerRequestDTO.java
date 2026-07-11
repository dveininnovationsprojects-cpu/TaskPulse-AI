package com.nexora.taskpulseai.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BlockerRequestDTO {
    private Long taskId;
    private Long reportedById;
    private String reason;
}
