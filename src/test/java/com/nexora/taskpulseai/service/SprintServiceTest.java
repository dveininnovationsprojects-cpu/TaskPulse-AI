package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.SprintRequestDTO;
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
        SprintRequestDTO dto = new SprintRequestDTO();
        dto.setProjectId(1L);
        dto.setSprintName("Sprint 1");
        dto.setStartDate(LocalDate.now());
        dto.setEndDate(LocalDate.now().plusDays(14));
        dto.setStatus(SprintStatus.PLANNED);

        Project project = new Project();
        project.setId(1L);
        project.setProjectName("Test Project");

        Sprint sprint = new Sprint();
        sprint.setId(1L);
        sprint.setSprintName("Sprint 1");
        sprint.setProject(project);
        sprint.setStatus(SprintStatus.PLANNED);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(sprintRepository.save(any(Sprint.class))).thenReturn(sprint);

        Sprint created = sprintService.createSprint(dto);

        assertNotNull(created);
        assertEquals("Sprint 1", created.getSprintName());
        assertEquals(project, created.getProject());
        verify(projectRepository, times(1)).findById(1L);
        verify(sprintRepository, times(1)).save(any(Sprint.class));
    }

    @Test
    void createSprint_ProjectNotFound_ThrowsException() {
        SprintRequestDTO dto = new SprintRequestDTO();
        dto.setProjectId(99L);
        dto.setSprintName("Invalid Project Sprint");

        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            sprintService.createSprint(dto);
        });

        assertEquals("Project not found with id: 99", exception.getMessage());
        verify(sprintRepository, never()).save(any(Sprint.class));
    }

    @Test
    void updateSprintStatus_Success() {
        Sprint sprint = new Sprint();
        sprint.setId(1L);
        sprint.setStatus(SprintStatus.PLANNED);

        when(sprintRepository.findById(1L)).thenReturn(Optional.of(sprint));
        when(sprintRepository.save(any(Sprint.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Sprint updated = sprintService.updateSprintStatus(1L, SprintStatus.ACTIVE);

        assertNotNull(updated);
        assertEquals(SprintStatus.ACTIVE, updated.getStatus());
        verify(sprintRepository, times(1)).findById(1L);
        verify(sprintRepository, times(1)).save(sprint);
    }
}
