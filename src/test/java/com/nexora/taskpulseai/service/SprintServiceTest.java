package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.SprintCreateRequest;
import com.nexora.taskpulseai.dto.SprintResponse;
import com.nexora.taskpulseai.dto.SprintUpdateRequest;
import com.nexora.taskpulseai.exception.ResourceNotFoundException;
import com.nexora.taskpulseai.model.Project;
import com.nexora.taskpulseai.model.Sprint;
import com.nexora.taskpulseai.model.SprintStatus;
import com.nexora.taskpulseai.repository.ProjectRepository;
import com.nexora.taskpulseai.repository.SprintRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SprintServiceTest {

    @Mock
    private SprintRepository sprintRepository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private SprintService sprintService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createSprint_Success() {
        SprintCreateRequest dto = new SprintCreateRequest();
        dto.setProjectId(1L);
        dto.setSprintName("Sprint 1");
        dto.setStartDate(LocalDate.now());
        dto.setEndDate(LocalDate.now().plusDays(14));
        dto.setStatus(SprintStatus.PLANNING);

        Project project = new Project();
        project.setId(1L);
        project.setProjectName("Test Project");

        Sprint sprint = new Sprint();
        sprint.setId(1L);
        sprint.setSprintName("Sprint 1");
        sprint.setProject(project);
        sprint.setStatus(SprintStatus.PLANNING);
        sprint.setStartDate(dto.getStartDate());
        sprint.setEndDate(dto.getEndDate());

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(sprintRepository.save(any(Sprint.class))).thenReturn(sprint);

        SprintResponse created = sprintService.createSprint(dto);

        assertNotNull(created);
        assertEquals("Sprint 1", created.getSprintName());
        assertEquals(1L, created.getProjectId());
        verify(projectRepository, times(1)).findById(1L);
        verify(sprintRepository, times(1)).save(any(Sprint.class));
    }

    @Test
    void createSprint_ProjectNotFound_ThrowsException() {
        SprintCreateRequest dto = new SprintCreateRequest();
        dto.setProjectId(99L);
        dto.setSprintName("Invalid Project Sprint");
        dto.setStartDate(LocalDate.now());
        dto.setEndDate(LocalDate.now().plusDays(14));

        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
            sprintService.createSprint(dto);
        });

        assertTrue(exception.getMessage().contains("Project not found with ID: 99"));
        verify(sprintRepository, never()).save(any(Sprint.class));
    }

    @Test
    void updateSprint_Success() {
        Project project = new Project();
        project.setId(1L);
        project.setProjectName("Test Project");

        Sprint sprint = new Sprint();
        sprint.setId(1L);
        sprint.setProject(project);
        sprint.setStatus(SprintStatus.PLANNING);
        sprint.setSprintName("Sprint 1");

        SprintUpdateRequest updateRequest = new SprintUpdateRequest();
        updateRequest.setStatus(SprintStatus.ACTIVE);

        when(sprintRepository.findById(1L)).thenReturn(Optional.of(sprint));
        when(sprintRepository.save(any(Sprint.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SprintResponse updated = sprintService.updateSprint(1L, updateRequest);

        assertNotNull(updated);
        assertEquals(SprintStatus.ACTIVE, updated.getStatus());
        verify(sprintRepository, times(1)).findById(1L);
        verify(sprintRepository, times(1)).save(sprint);
    }
}
