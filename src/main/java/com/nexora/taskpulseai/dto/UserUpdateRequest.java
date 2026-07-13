package com.nexora.taskpulseai.dto;

import com.nexora.taskpulseai.model.UserRole;
import com.nexora.taskpulseai.model.UserStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdateRequest {
    private String name;
    private String email;
    private UserRole role;
    private UserStatus status;
}
