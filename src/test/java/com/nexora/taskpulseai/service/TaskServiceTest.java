package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.TaskRequestDTO;
import com.nexora.taskpulseai.model.*;
import com.nexora.taskpulseai.repository.ProjectRepository;
import com.nexora.taskpulseai.repository.SprintRepository;
import com.nexora.taskpulseai.repository.TaskRepository;
import com.nexora.taskpulseai.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private SprintRepository sprintRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ActivityEventService activityEventService;

    @InjectMocks
    private TaskService taskService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createTask_Success() {
        TaskRequestDTO dto = new TaskRequestDTO();
        dto.setProjectId(1L);
        dto.setSprintId(2L);
        dto.setAssigneeId(3L);
        dto.setTaskName("Test Task");
        dto.setDescription("Task Description");
        dto.setEstimatedHours(10.0);
        dto.setStatus(TaskStatus.TODO);
        dto.setPriority(TaskPriority.HIGH);

        Project project = new Project();
        project.setId(1L);

        Sprint sprint = new Sprint();
        sprint.setId(2L);

        User assignee = new User();
        assignee.setId(3L);
        assignee.setRole(UserRole.DEVELOPER);

        Task task = new Task();
        task.setId(10L);
        task.setTaskName("Test Task");
        task.setProject(project);
        task.setSprint(sprint);
        task.setAssignee(assignee);
        task.setStatus(TaskStatus.TODO);
        task.setPriority(TaskPriority.HIGH);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(sprintRepository.findById(2L)).thenReturn(Optional.of(sprint));
        when(userRepository.findById(3L)).thenReturn(Optional.of(assignee));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        Task created = taskService.createTask(dto);

        assertNotNull(created);
        assertEquals("Test Task", created.getTaskName());
        assertEquals(project, created.getProject());
        assertEquals(sprint, created.getSprint());
        assertEquals(assignee, created.getAssignee());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void updateTaskStatus_Success() {
        Task task = new Task();
        task.setId(1L);
        task.setStatus(TaskStatus.TODO);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task updated = taskService.updateTaskStatus(1L, TaskStatus.IN_PROGRESS);

        assertNotNull(updated);
        assertEquals(TaskStatus.IN_PROGRESS, updated.getStatus());
        verify(taskRepository, times(1)).findById(1L);
        verify(taskRepository, times(1)).save(task);
    }

    @Test
    void assignTask_Success() {
        Task task = new Task();
        task.setId(1L);
        task.setAssignee(null);

        User user = new User();
        user.setId(5L);
        user.setRole(UserRole.DEVELOPER);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task updated = taskService.assignTask(1L, 5L);

        assertNotNull(updated);
        assertEquals(user, updated.getAssignee());
        verify(taskRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findById(5L);
        verify(taskRepository, times(1)).save(task);
    }

    @Test
    void assignTask_ThrowsException_WhenAssigneeIsAdminOrManager() {
        Task task = new Task();
        task.setId(1L);

        User adminUser = new User();
        adminUser.setId(2L);
        adminUser.setRole(UserRole.ADMIN);

        User managerUser = new User();
        managerUser.setId(3L);
        managerUser.setRole(UserRole.PROJECT_MANAGER);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(userRepository.findById(2L)).thenReturn(Optional.of(adminUser));
        when(userRepository.findById(3L)).thenReturn(Optional.of(managerUser));

        IllegalArgumentException exAdmin = assertThrows(IllegalArgumentException.class, () -> taskService.assignTask(1L, 2L));
        assertTrue(exAdmin.getMessage().contains("Tasks cannot be assigned to user with role 'ADMIN'"));

        IllegalArgumentException exManager = assertThrows(IllegalArgumentException.class, () -> taskService.assignTask(1L, 3L));
        assertTrue(exManager.getMessage().contains("Tasks cannot be assigned to user with role 'PROJECT_MANAGER'"));
    }
}
