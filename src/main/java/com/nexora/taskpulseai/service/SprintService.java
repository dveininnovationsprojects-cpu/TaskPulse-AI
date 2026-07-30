package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.SprintCreateRequest;
import com.nexora.taskpulseai.dto.SprintResponse;
import com.nexora.taskpulseai.dto.SprintUpdateRequest;
import com.nexora.taskpulseai.exception.BadRequestException;
import com.nexora.taskpulseai.exception.ResourceNotFoundException;
import com.nexora.taskpulseai.model.Project;
import com.nexora.taskpulseai.model.Sprint;
import com.nexora.taskpulseai.model.User;
import com.nexora.taskpulseai.model.UserRole;
import com.nexora.taskpulseai.repository.ProjectRepository;
import com.nexora.taskpulseai.repository.SprintRepository;
import com.nexora.taskpulseai.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SprintService {

    private final SprintRepository sprintRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public SprintService(SprintRepository sprintRepository, ProjectRepository projectRepository, UserRepository userRepository) {
        this.sprintRepository = sprintRepository;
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

    @Transactional
    public SprintResponse createSprint(SprintCreateRequest createRequest) {
        Project project = projectRepository.findById(createRequest.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + createRequest.getProjectId() + ". Cannot create sprint."));

        if (createRequest.getStartDate().isAfter(createRequest.getEndDate())) {
            throw new BadRequestException("Sprint start date '" + createRequest.getStartDate() + "' cannot be after end date '" + createRequest.getEndDate() + "'.");
        }

        Sprint sprint = new Sprint();
        sprint.setProject(project);
        sprint.setSprintName(createRequest.getSprintName());
        sprint.setStartDate(createRequest.getStartDate());
        sprint.setEndDate(createRequest.getEndDate());
        sprint.setGoal(createRequest.getGoal());
        sprint.setStatus(createRequest.getStatus());
        sprint.setCapacityHours(createRequest.getCapacityHours());

        Sprint savedSprint = sprintRepository.save(sprint);
        return SprintResponse.fromSprint(savedSprint);
    }

    public List<SprintResponse> getAllSprints() {
        User user = getCurrentUser();

        if (user != null && user.getRole() == UserRole.CLIENT_VIEWER) {
            if (user.getAssignedProject() != null) {
                return sprintRepository.findByProject(user.getAssignedProject()).stream()
                        .map(SprintResponse::fromSprint)
                        .collect(Collectors.toList());
            } else {
                return Collections.emptyList();
            }
        }
        return sprintRepository.findAll().stream()
                .map(SprintResponse::fromSprint)
                .collect(Collectors.toList());
    }

    public SprintResponse getSprintById(Long id) {
        User user = getCurrentUser();
        Sprint sprint = sprintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint not found with ID: " + id + "."));

        if (user != null && user.getRole() == UserRole.CLIENT_VIEWER) {
            if (user.getAssignedProject() == null || !user.getAssignedProject().getId().equals(sprint.getProject().getId())) {
                throw new AccessDeniedException("You do not have permission to view this sprint.");
            }
        }
        return SprintResponse.fromSprint(sprint);
    }

    @Transactional
    public SprintResponse updateSprint(Long id, SprintUpdateRequest updateRequest) {
        Sprint existingSprint = sprintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint not found with ID: " + id + "."));

        if (updateRequest.getSprintName() != null) {
            existingSprint.setSprintName(updateRequest.getSprintName());
        }
        if (updateRequest.getStartDate() != null) {
            existingSprint.setStartDate(updateRequest.getStartDate());
        }
        if (updateRequest.getEndDate() != null) {
            existingSprint.setEndDate(updateRequest.getEndDate());
        }
        if (updateRequest.getStartDate() != null && updateRequest.getEndDate() != null) {
            if (updateRequest.getStartDate().isAfter(updateRequest.getEndDate())) {
                throw new BadRequestException("Sprint start date '" + updateRequest.getStartDate() + "' cannot be after end date '" + updateRequest.getEndDate() + "'.");
            }
        } else if (updateRequest.getStartDate() != null && existingSprint.getEndDate() != null) {
            if (updateRequest.getStartDate().isAfter(existingSprint.getEndDate())) {
                throw new BadRequestException("Sprint start date '" + updateRequest.getStartDate() + "' cannot be after existing end date '" + existingSprint.getEndDate() + "'.");
            }
        } else if (updateRequest.getEndDate() != null && existingSprint.getStartDate() != null) {
            if (existingSprint.getStartDate().isAfter(updateRequest.getEndDate())) {
                throw new BadRequestException("Sprint existing start date '" + existingSprint.getStartDate() + "' cannot be after new end date '" + updateRequest.getEndDate() + "'.");
            }
        }


        if (updateRequest.getGoal() != null) {
            existingSprint.setGoal(updateRequest.getGoal());
        }
        if (updateRequest.getStatus() != null) {
            existingSprint.setStatus(updateRequest.getStatus());
        }
        if (updateRequest.getCapacityHours() != null) {
            existingSprint.setCapacityHours(updateRequest.getCapacityHours());
        }

        Sprint updatedSprint = sprintRepository.save(existingSprint);
        return SprintResponse.fromSprint(updatedSprint);
    }

    public void deleteSprint(Long id) {
        if (!sprintRepository.existsById(id)) {
            throw new ResourceNotFoundException("Sprint not found with ID: " + id + ".");
        }
        sprintRepository.deleteById(id);
    }
}
