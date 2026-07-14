package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.UserUpdateRequest;
import com.nexora.taskpulseai.exception.BadRequestException;
import com.nexora.taskpulseai.exception.ResourceNotFoundException;
import com.nexora.taskpulseai.model.User;
import com.nexora.taskpulseai.model.UserStatus;
import com.nexora.taskpulseai.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    @Transactional
    public User updateUser(Long id, UserUpdateRequest userUpdateRequest) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        if (userUpdateRequest.getName() != null) {
            existingUser.setName(userUpdateRequest.getName());
        }
        if (userUpdateRequest.getEmail() != null) {
            userRepository.findByEmail(userUpdateRequest.getEmail()).ifPresent(user -> {
                if (!user.getId().equals(id)) {
                    throw new BadRequestException("Email already in use by another user.");
                }
            });
            existingUser.setEmail(userUpdateRequest.getEmail());
        }
        if (userUpdateRequest.getRole() != null) {
            existingUser.setRole(userUpdateRequest.getRole());
        }
        if (userUpdateRequest.getStatus() != null) {
            existingUser.setStatus(userUpdateRequest.getStatus());
        }

        return userRepository.save(existingUser);
    }

    @Transactional
    public User activateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        user.setStatus(UserStatus.ACTIVE);
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with ID: " + id);
        }
        userRepository.deleteById(id);
    }
}
