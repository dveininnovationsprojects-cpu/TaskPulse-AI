package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.SprintCreateRequest;
import com.nexora.taskpulseai.dto.SprintResponse;
import com.nexora.taskpulseai.dto.SprintUpdateRequest;
import com.nexora.taskpulseai.exception.BadRequestException;
import com.nexora.taskpulseai.exception.ResourceNotFoundException;
import com.nexora.taskpulseai.model.Project;
import com.nexora.taskpulseai.model.Sprint;
import com.nexora.taskpulseai.model.SprintStatus;
import com.nexora.taskpulseai.repository.ProjectRepository;
import com.nexora.taskpulseai.repository.SprintRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SprintService {

    private final SprintRepository sprintRepository;
    private final ProjectRepository projectRepository;

    public SprintService(SprintRepository sprintRepository, ProjectRepository projectRepository) {
        this.sprintRepository = sprintRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional
    public SprintResponse createSprint(SprintCreateRequest createRequest) {
        Project project = projectRepository.findById(createRequest.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + createRequest.getProjectId()));

        if (createRequest.getStartDate().isAfter(createRequest.getEndDate())) {
            throw new BadRequestException("Sprint start date cannot be after end date.");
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
        return sprintRepository.findAll().stream()
                .map(SprintResponse::fromSprint)
                .collect(Collectors.toList());
    }

    public SprintResponse getSprintById(Long id) {
        Sprint sprint = sprintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint not found with ID: " + id));
        return SprintResponse.fromSprint(sprint);
    }

    @Transactional
    public SprintResponse updateSprint(Long id, SprintUpdateRequest updateRequest) {
        Sprint existingSprint = sprintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint not found with ID: " + id));

        if (updateRequest.getSprintName() != null) {
            existingSprint.setSprintName(updateRequest.getSprintName());
        }
        if (updateRequest.getStartDate() != null) {
            existingSprint.setStartDate(updateRequest.getStartDate());
        }
        if (updateRequest.getEndDate() != null) {
            existingSprint.setEndDate(updateRequest.getEndDate());
        }
        if (updateRequest.getStartDate() != null && updateRequest.getEndDate() != null && updateRequest.getStartDate().isAfter(updateRequest.getEndDate())) {
            throw new BadRequestException("Sprint start date cannot be after end date.");
        } else if (updateRequest.getStartDate() != null && existingSprint.getEndDate() != null && updateRequest.getStartDate().isAfter(existingSprint.getEndDate())) {
            throw new BadRequestException("Sprint start date cannot be after end date.");
        } else if (updateRequest.getEndDate() != null && existingSprint.getStartDate() != null && existingSprint.getStartDate().isAfter(updateRequest.getEndDate())) {
            throw new BadRequestException("Sprint start date cannot be after end date.");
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
            throw new ResourceNotFoundException("Sprint not found with ID: " + id);
        }
        sprintRepository.deleteById(id);
    }
}
