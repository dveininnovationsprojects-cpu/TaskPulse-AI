package com.nexora.taskpulseai;

import com.nexora.taskpulseai.model.User;
import com.nexora.taskpulseai.model.UserRole;
import com.nexora.taskpulseai.model.UserStatus;
import com.nexora.taskpulseai.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@SpringBootApplication
public class TaskPulseAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskPulseAiApplication.class, args);
    }

    @Bean
    public CommandLineRunner initSuperAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            final String SUPER_ADMIN_EMAIL = "admin@gmail.com";
            final String SUPER_ADMIN_PASSWORD = "admin@123"; // This should ideally be from environment variables in production

            Optional<User> superAdminOptional = userRepository.findByEmail(SUPER_ADMIN_EMAIL);

            if (superAdminOptional.isEmpty()) {
                // Create Super Admin if not found
                User superAdmin = new User();
                superAdmin.setName("Super Admin");
                superAdmin.setEmail(SUPER_ADMIN_EMAIL);
                superAdmin.setPassword(passwordEncoder.encode(SUPER_ADMIN_PASSWORD));
                superAdmin.setRole(UserRole.ADMIN);
                superAdmin.setStatus(UserStatus.ACTIVE);
                userRepository.save(superAdmin);
                System.out.println("Super Admin created: " + SUPER_ADMIN_EMAIL);
            } else {
                // Ensure existing admin@gmail.com is an active ADMIN
                User existingAdmin = superAdminOptional.get();
                if (existingAdmin.getRole() != UserRole.ADMIN || existingAdmin.getStatus() != UserStatus.ACTIVE) {
                    existingAdmin.setRole(UserRole.ADMIN);
                    existingAdmin.setStatus(UserStatus.ACTIVE);
                    userRepository.save(existingAdmin);
                    System.out.println("Existing user " + SUPER_ADMIN_EMAIL + " updated to Super Admin.");
                } else {
                    System.out.println("Super Admin already exists: " + SUPER_ADMIN_EMAIL);
                }
            }
        };
    }
}
