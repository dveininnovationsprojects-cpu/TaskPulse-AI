package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.SprintRequestDTO;
import com.nexora.taskpulseai.model.Project;
import com.nexora.taskpulseai.model.Sprint;
import com.nexora.taskpulseai.model.SprintStatus;
import com.nexora.taskpulseai.repository.ProjectRepository;
import com.nexora.taskpulseai.repository.SprintRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SprintService {

    private final SprintRepository sprintRepository;
    private final ProjectRepository projectRepository;

    public SprintService(SprintRepository sprintRepository, ProjectRepository projectRepository) {
        this.sprintRepository = sprintRepository;
        this.projectRepository = projectRepository;
    }

    public Sprint createSprint(SprintRequestDTO dto) {
        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + dto.getProjectId()));

        Sprint sprint = new Sprint();
        sprint.setSprintName(dto.getSprintName());
        sprint.setStartDate(dto.getStartDate());
        sprint.setEndDate(dto.getEndDate());
        sprint.setProject(project);
        sprint.setStatus(dto.getStatus() != null ? dto.getStatus() : SprintStatus.PLANNED);

        return sprintRepository.save(sprint);
    }

    public List<Sprint> getSprintsByProject(Long projectId) {
        return sprintRepository.findByProjectId(projectId);
    }

    public Sprint updateSprintStatus(Long sprintId, SprintStatus status) {
        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new IllegalArgumentException("Sprint not found with id: " + sprintId));
        sprint.setStatus(status);
        return sprintRepository.save(sprint);
    }
}
