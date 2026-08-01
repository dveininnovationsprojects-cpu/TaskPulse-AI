package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.ProjectSummaryResponse;
import com.nexora.taskpulseai.dto.ProjectUpdateRequest;
import com.nexora.taskpulseai.exception.BadRequestException;
import com.nexora.taskpulseai.exception.ResourceNotFoundException;
import com.nexora.taskpulseai.model.Project;
import com.nexora.taskpulseai.model.User;
import com.nexora.taskpulseai.model.UserRole;
import com.nexora.taskpulseai.repository.ProjectRepository;
import com.nexora.taskpulseai.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    private static final Logger logger = LoggerFactory.getLogger(ProjectService.class);

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        if (auth.getPrincipal() instanceof User) {
            return (User) auth.getPrincipal();
        }
        return userRepository.findByEmail(auth.getName()).orElse(null);
    }

    public List<Project> getAllProjects() {
        User user = getCurrentUser();

        if (user != null && user.getRole() == UserRole.CLIENT_VIEWER) {
            if (user.getAssignedProject() != null) {
                return Collections.singletonList(user.getAssignedProject());
            } else {
                return Collections.emptyList();
            }
        }
        return projectRepository.findAll();
    }

    public List<ProjectSummaryResponse> getProjectSummaries() {
        return projectRepository.findAll().stream()
                .map(ProjectSummaryResponse::fromProject)
                .collect(Collectors.toList());
    }

    public Project getProjectById(Long id) {
        User user = getCurrentUser();
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + id + "."));

        if (user != null && user.getRole() == UserRole.CLIENT_VIEWER) {
            if (user.getAssignedProject() == null || !user.getAssignedProject().getId().equals(project.getId())) {
                throw new AccessDeniedException("You do not have permission to view this project.");
            }
        }
        return project;
    }

    @Transactional
    public Project createProject(Project project) {
        if (project.getOwner() == null || project.getOwner().getId() == null) {
            throw new BadRequestException("Project owner ID must be provided.");
        }
        User owner = userRepository.findById(project.getOwner().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Project owner not found with ID: " + project.getOwner().getId() + "."));

        if (owner.getRole() == null) {
            logger.error("Owner role is NULL for user ID: {}", owner.getId());
            throw new BadRequestException("Owner user data is incomplete: role is missing.");
        } else {
            logger.info("Owner role for user ID {}: {}", owner.getId(), owner.getRole().name());
        }

        project.setOwner(owner);
        Project savedProject = projectRepository.save(project);

        if (savedProject.getOwner() != null) {
            if (savedProject.getOwner().getRole() == null) {
                logger.error("Saved project owner role is NULL for user ID: {}", savedProject.getOwner().getId());
            } else {
                savedProject.getOwner().getRole();
                logger.info("Saved project owner role for user ID {}: {}", savedProject.getOwner().getId(), savedProject.getOwner().getRole().name());
            }
        }

        return savedProject;
    }

    @Transactional
    public Project updateProject(Long id, ProjectUpdateRequest projectUpdateRequest) {
        Project existingProject = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + id + "."));

        if (projectUpdateRequest.getProjectName() != null) {
            existingProject.setProjectName(projectUpdateRequest.getProjectName());
        }
        if (projectUpdateRequest.getClientName() != null) {
            existingProject.setClientName(projectUpdateRequest.getClientName());
        }
        if (projectUpdateRequest.getOwnerId() != null) {
            User newOwner = userRepository.findById(projectUpdateRequest.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("New project owner not found with ID: " + projectUpdateRequest.getOwnerId() + "."));
            existingProject.setOwner(newOwner);
        }
        if (projectUpdateRequest.getStartDate() != null) {
            existingProject.setStartDate(projectUpdateRequest.getStartDate());
        }
        if (projectUpdateRequest.getDeadline() != null) {
            existingProject.setDeadline(projectUpdateRequest.getDeadline());
        }
        if (projectUpdateRequest.getStatus() != null) {
            existingProject.setStatus(projectUpdateRequest.getStatus());
        }
        if (projectUpdateRequest.getPriority() != null) {
            existingProject.setPriority(projectUpdateRequest.getPriority());
        }

        Project updatedProject = projectRepository.save(existingProject);

        if (updatedProject.getOwner() != null) {
            updatedProject.getOwner().getRole();
        }
        return updatedProject;
    }

    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found with ID: " + id + ".");
        }
        projectRepository.deleteById(id);
    }
}
