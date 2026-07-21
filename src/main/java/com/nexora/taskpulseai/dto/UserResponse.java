package com.nexora.taskpulseai.dto;

import com.nexora.taskpulseai.model.User;
import com.nexora.taskpulseai.model.UserRole;
import com.nexora.taskpulseai.model.UserStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private UserRole role;
    private UserStatus status;
    private LocalDateTime createdAt;
    private Long assignedProjectId; // Use ID to prevent recursion

    public static UserResponse fromUser(User user) {
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());
        dto.setCreatedAt(user.getCreatedAt());
        if (user.getAssignedProject() != null) {
            dto.setAssignedProjectId(user.getAssignedProject().getId());
        }
        return dto;
    }
}
