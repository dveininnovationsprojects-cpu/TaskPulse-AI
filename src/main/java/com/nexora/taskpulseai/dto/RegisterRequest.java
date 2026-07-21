package com.nexora.taskpulseai.dto;

import com.nexora.taskpulseai.model.UserRole;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private UserRole role;
    private Long projectId;
}
