package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.ChangePasswordRequest;
import com.nexora.taskpulseai.dto.UserResponse;
import com.nexora.taskpulseai.dto.UserUpdateRequest;
import com.nexora.taskpulseai.exception.BadRequestException;
import com.nexora.taskpulseai.exception.ResourceNotFoundException;
import com.nexora.taskpulseai.model.User;
import com.nexora.taskpulseai.model.UserRole;
import com.nexora.taskpulseai.model.UserStatus;
import com.nexora.taskpulseai.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class  UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityEventService activityEventService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, ActivityEventService activityEventService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.activityEventService = activityEventService;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::fromUser)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAssignableUsers() {
        List<UserRole> unassignableRoles = List.of(UserRole.ADMIN, UserRole.PROJECT_MANAGER, UserRole.CLIENT_VIEWER);
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == null || !unassignableRoles.contains(u.getRole()))
                .map(UserResponse::fromUser)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id + "."));
        return UserResponse.fromUser(user);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest changePasswordRequest) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        // 1. Verify old password
        if (!passwordEncoder.matches(changePasswordRequest.getOldPassword(), user.getPassword())) {
            throw new BadRequestException("Incorrect old password.");
        }

        // 2. Verify new password and confirm password match
        if (!changePasswordRequest.getNewPassword().equals(changePasswordRequest.getConfirmPassword())) {
            throw new BadRequestException("New password and confirm password do not match.");
        }

        // 3. Encode and set new password
        user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
        userRepository.save(user);
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest userUpdateRequest) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id + "."));

        if (userUpdateRequest.getName() != null) {
            existingUser.setName(userUpdateRequest.getName());
        }
        if (userUpdateRequest.getEmail() != null) {
            userRepository.findByEmail(userUpdateRequest.getEmail()).ifPresent(user -> {
                if (!user.getId().equals(id)) {
                    throw new BadRequestException("The email address '" + userUpdateRequest.getEmail() + "' is already in use by another user.");
                }
            });
            existingUser.setEmail(userUpdateRequest.getEmail());
        }
        if (userUpdateRequest.getRole() != null && !userUpdateRequest.getRole().equals(existingUser.getRole())) {
            String oldRole = existingUser.getRole() != null ? existingUser.getRole().name() : "NONE";
            existingUser.setRole(userUpdateRequest.getRole());
            activityEventService.logActivity("USER", existingUser.getId(), "ROLE_CHANGE", oldRole, userUpdateRequest.getRole().name());
        }
        if (userUpdateRequest.getStatus() != null) {
            existingUser.setStatus(userUpdateRequest.getStatus());
        }

        User updatedUser = userRepository.save(existingUser);
        return UserResponse.fromUser(updatedUser);
    }

    @Transactional
    public User activateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId + "."));
        user.setStatus(UserStatus.ACTIVE);
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with ID: " + id + ".");
        }
        userRepository.deleteById(id);
    }

    @Transactional
    public User createUser(com.nexora.taskpulseai.dto.RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Email already in use");
        }
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() != null ? request.getRole() : UserRole.DEVELOPER);
        user.setStatus(UserStatus.ACTIVE);
        
        User savedUser = userRepository.save(user);
        activityEventService.logActivity("USER", savedUser.getId(), "CREATE_USER", null, savedUser.getEmail());
        return savedUser;
    }
}
