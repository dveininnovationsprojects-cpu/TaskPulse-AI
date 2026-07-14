package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.ProjectUpdateRequest;
import com.nexora.taskpulseai.exception.BadRequestException;
import com.nexora.taskpulseai.exception.ResourceNotFoundException;
import com.nexora.taskpulseai.model.Project;
import com.nexora.taskpulseai.model.User;
import com.nexora.taskpulseai.repository.ProjectRepository;
import com.nexora.taskpulseai.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private static final Logger logger = LoggerFactory.getLogger(ProjectService.class);

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public Project getProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + id));
    }

    @Transactional
    public Project createProject(Project project) {
        if (project.getOwner() != null && project.getOwner().getId() != null) {
            User owner = userRepository.findById(project.getOwner().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project owner not found with ID: " + project.getOwner().getId()));

            if (owner.getRole() == null) {
                logger.error("Owner role is NULL for user ID: {}", owner.getId());
                // Consider throwing a BadRequestException here if a null role is truly an invalid state for an owner
            } else {
                logger.info("Owner role for user ID {}: {}", owner.getId(), owner.getRole().name());
            }

            project.setOwner(owner);
        } else {
            throw new BadRequestException("Project owner must be provided.");
        }
        Project savedProject = projectRepository.save(project);

        if (savedProject.getOwner() != null) {
            if (savedProject.getOwner().getRole() == null) {
                logger.error("Saved project owner role is NULL for user ID: {}", savedProject.getOwner().getId());
            } else {
                savedProject.getOwner().getRole(); // Ensure role is loaded for serialization
                logger.info("Saved project owner role for user ID {}: {}", savedProject.getOwner().getId(), savedProject.getOwner().getRole().name());
            }
        }

        return savedProject;
    }

    @Transactional
    public Project updateProject(Long id, ProjectUpdateRequest projectUpdateRequest) {
        Project existingProject = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + id));

        if (projectUpdateRequest.getProjectName() != null) {
            existingProject.setProjectName(projectUpdateRequest.getProjectName());
        }
        if (projectUpdateRequest.getClientName() != null) {
            existingProject.setClientName(projectUpdateRequest.getClientName());
        }
        if (projectUpdateRequest.getOwnerId() != null) {
            User newOwner = userRepository.findById(projectUpdateRequest.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("New project owner not found with ID: " + projectUpdateRequest.getOwnerId()));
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

        // Ensure owner's role is loaded for serialization
        if (updatedProject.getOwner() != null) {
            updatedProject.getOwner().getRole();
        }
        return updatedProject;
    }

    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found with ID: " + id);
        }
        projectRepository.deleteById(id);
    }
}
