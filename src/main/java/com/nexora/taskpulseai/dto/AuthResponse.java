package com.nexora.taskpulseai.dto;

import com.nexora.taskpulseai.model.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor // Add NoArgsConstructor for easier deserialization if needed
@AllArgsConstructor
public class AuthResponse {
    private String accessToken;
    private Long userId; // Added userId
    private String name; // Added name
    private String email; // Added email
    private UserRole role; // Added role
}
