package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.config.JwtTokenProvider;
import com.nexora.taskpulseai.dto.AuthResponse;
import com.nexora.taskpulseai.dto.LoginRequest;
import com.nexora.taskpulseai.dto.RegisterRequest;
import com.nexora.taskpulseai.exception.UserNotApprovedException;
import com.nexora.taskpulseai.model.User;
import com.nexora.taskpulseai.model.UserRole;
import com.nexora.taskpulseai.model.UserStatus;
import com.nexora.taskpulseai.repository.EmployeeRepository;
import com.nexora.taskpulseai.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(AuthenticationManager authenticationManager, UserRepository userRepository,
                       EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder, JwtTokenProvider tokenProvider) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Transactional
    public AuthResponse login(LoginRequest loginRequest) {
        logger.info("Attempting login for user: {}", loginRequest.getEmail());
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
            logger.info("Authentication successful for user: {}", loginRequest.getEmail());
        } catch (Exception e) {
            logger.error("Authentication failed for user {}: {}", loginRequest.getEmail(), e.getMessage());
            throw e;
        }


        User user = (User) authentication.getPrincipal();
        logger.info("User principal obtained: ID={}, Email={}, Status={}", user.getId(), user.getEmail(), user.getStatus());


        if (user.getStatus() == UserStatus.PENDING) {
            logger.warn("Login denied for pending user: {}", user.getEmail());
            throw new UserNotApprovedException("Access denied. User is pending admin approval.");
        }

        if (user.getRole() != UserRole.ADMIN && !employeeRepository.findByUser(user).isPresent()) {
            logger.warn("Login denied for user {} (non-admin) - no employee profile found.", user.getEmail());
            throw new UserNotApprovedException("Access denied. Employee profile not created by admin.");
        }

        String token = tokenProvider.createToken(authentication);
        logger.info("JWT token generated for user: {}", loginRequest.getEmail());
        return new AuthResponse(token);
    }

    @Transactional
    public User register(RegisterRequest registerRequest) {
        logger.info("Attempting registration for user: {}", registerRequest.getEmail());
        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            logger.warn("Registration failed: Email already in use: {}", registerRequest.getEmail());
            throw new IllegalArgumentException("Email already in use");
        }

        User user = new User();
        user.setName(registerRequest.getName());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));

        if (registerRequest.getRole() == UserRole.ADMIN) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || authentication.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                logger.warn("Registration failed: Non-admin user attempted to register ADMIN role: {}", registerRequest.getEmail());
                throw new AccessDeniedException("Only an existing ADMIN can register another ADMIN.");
            }
            user.setRole(UserRole.ADMIN);

            user.setStatus(UserStatus.PENDING);
            logger.info("User {} registered as PENDING ADMIN.", registerRequest.getEmail());
        } else {
            user.setRole(registerRequest.getRole() != null ? registerRequest.getRole() : UserRole.DEVELOPER);
            user.setStatus(UserStatus.PENDING); // Non-admin users are PENDING by default
            logger.info("User {} registered as PENDING {}.", registerRequest.getEmail(), user.getRole());
        }

        User savedUser = userRepository.save(user);
        logger.info("User {} saved with ID: {}", savedUser.getEmail(), savedUser.getId());
        return savedUser;
    }
}
