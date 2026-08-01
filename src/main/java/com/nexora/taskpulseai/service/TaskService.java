package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.TaskRequestDTO;
import com.nexora.taskpulseai.model.*;
import com.nexora.taskpulseai.repository.ProjectRepository;
import com.nexora.taskpulseai.repository.SprintRepository;
import com.nexora.taskpulseai.repository.UserRepository;
import com.nexora.taskpulseai.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;
    private final UserRepository userRepository;
    private final ActivityEventService activityEventService;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository,
                       SprintRepository sprintRepository, UserRepository userRepository,
                       ActivityEventService activityEventService) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.sprintRepository = sprintRepository;
        this.userRepository = userRepository;
        this.activityEventService = activityEventService;
    }

    private void validateAssigneeRole(User assignee) {
        if (assignee != null && assignee.getRole() != null) {
            UserRole role = assignee.getRole();
            if (role == UserRole.ADMIN || role == UserRole.PROJECT_MANAGER || role == UserRole.CLIENT_VIEWER) {
                throw new IllegalArgumentException("Tasks cannot be assigned to user with role '" + role + "'. Tasks can only be assigned to developers or team members.");
            }
        }
    }

    public Task createTask(TaskRequestDTO dto) {
        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + dto.getProjectId()));

        Sprint sprint = null;
        if (dto.getSprintId() != null) {
            sprint = sprintRepository.findById(dto.getSprintId())
                    .orElseThrow(() -> new IllegalArgumentException("Sprint not found with id: " + dto.getSprintId()));
        }

        User assignee = null;
        if (dto.getAssigneeId() != null) {
            assignee = userRepository.findById(dto.getAssigneeId())
                    .orElseThrow(() -> new IllegalArgumentException("Assignee user not found with id: " + dto.getAssigneeId()));
            validateAssigneeRole(assignee);
        }

        Task task = new Task();
        task.setTaskName(dto.getTaskName());
        task.setDescription(dto.getDescription());
        task.setProject(project);
        task.setSprint(sprint);
        task.setAssignee(assignee);
        task.setStatus(dto.getStatus() != null ? dto.getStatus() : TaskStatus.TODO);
        task.setPriority(dto.getPriority() != null ? dto.getPriority() : TaskPriority.MEDIUM);
        task.setEstimatedHours(dto.getEstimatedHours());
        task.setActualHours(0.0);
        task.setComplexity(dto.getComplexity());
        task.setDeadline(dto.getDeadline());

        Task saved = taskRepository.save(task);
        activityEventService.logActivity("TASK", saved.getId(), "CREATE_TASK", null, saved.getStatus().name());
        return saved;
    }

    public Task updateTask(Long taskId, TaskRequestDTO dto) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + taskId));

        String oldStatus = task.getStatus().name();
        String oldComplexity = task.getComplexity();
        LocalDate oldDeadline = task.getDeadline();

        if (dto.getTaskName() != null) {
            task.setTaskName(dto.getTaskName());
        }
        if (dto.getDescription() != null) {
            task.setDescription(dto.getDescription());
        }
        if (dto.getSprintId() != null) {
            Sprint sprint = sprintRepository.findById(dto.getSprintId())
                    .orElseThrow(() -> new IllegalArgumentException("Sprint not found with id: " + dto.getSprintId()));
            task.setSprint(sprint);
        } else if (dto.getSprintId() == null && dto.getProjectId() != null) {
            task.setSprint(null);
        }
        if (dto.getAssigneeId() != null) {
            User assignee = userRepository.findById(dto.getAssigneeId())
                    .orElseThrow(() -> new IllegalArgumentException("Assignee user not found with id: " + dto.getAssigneeId()));
            validateAssigneeRole(assignee);
            task.setAssignee(assignee);
        } else if (dto.getAssigneeId() == null && dto.getProjectId() != null) {
            task.setAssignee(null);
        }
        if (dto.getStatus() != null) {
            task.setStatus(dto.getStatus());
        }
        if (dto.getPriority() != null) {
            task.setPriority(dto.getPriority());
        }
        if (dto.getEstimatedHours() != null) {
            task.setEstimatedHours(dto.getEstimatedHours());
        }
        if (dto.getComplexity() != null) {
            task.setComplexity(dto.getComplexity());
        }
        if (dto.getDeadline() != null) {
            task.setDeadline(dto.getDeadline());
        }

        Task saved = taskRepository.save(task);

        if (dto.getStatus() != null && !oldStatus.equals(saved.getStatus().name())) {
            activityEventService.logActivity("TASK", saved.getId(), "STATUS_CHANGE", oldStatus, saved.getStatus().name());
        }
        if (dto.getComplexity() != null && (oldComplexity == null || !oldComplexity.equals(saved.getComplexity()))) {
            activityEventService.logActivity("TASK", saved.getId(), "COMPLEXITY_CHANGE", oldComplexity, saved.getComplexity());
        }
        if (dto.getDeadline() != null && (oldDeadline == null || !oldDeadline.equals(saved.getDeadline()))) {
            activityEventService.logActivity("TASK", saved.getId(), "DEADLINE_CHANGE", 
                oldDeadline != null ? oldDeadline.toString() : null, 
                saved.getDeadline() != null ? saved.getDeadline().toString() : null);
        }

        return saved;
    }

    public Task updateTaskStatus(Long taskId, TaskStatus status) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + taskId));
        String oldStatus = task.getStatus().name();
        task.setStatus(status);
        Task saved = taskRepository.save(task);

        if (!oldStatus.equals(status.name())) {
            activityEventService.logActivity("TASK", saved.getId(), "STATUS_CHANGE", oldStatus, status.name());
        }
        return saved;
    }

    public Task assignTask(Long taskId, Long assigneeId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + taskId));

        String oldAssignee = task.getAssignee() != null ? task.getAssignee().getEmail() : "UNASSIGNED";

        if (assigneeId != null) {
            User assignee = userRepository.findById(assigneeId)
                    .orElseThrow(() -> new IllegalArgumentException("Assignee user not found with id: " + assigneeId));
            validateAssigneeRole(assignee);
            task.setAssignee(assignee);
        } else {
            task.setAssignee(null);
        }
        Task saved = taskRepository.save(task);

        String newAssignee = saved.getAssignee() != null ? saved.getAssignee().getEmail() : "UNASSIGNED";
        if (!oldAssignee.equals(newAssignee)) {
            activityEventService.logActivity("TASK", saved.getId(), "ASSIGNEE_CHANGE", oldAssignee, newAssignee);
        }
        return saved;
    }

    public List<Task> getTasksByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    public List<Task> getTasksBySprint(Long sprintId) {
        return taskRepository.findBySprintId(sprintId);
    }

    public List<Task> getTasksByAssignee(Long assigneeId) {
        return taskRepository.findByAssigneeId(assigneeId);
    }

    public Task getTaskById(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + taskId));
    }

    public void deleteTask(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + taskId));
        taskRepository.delete(task);
        activityEventService.logActivity("TASK", taskId, "DELETE_TASK", task.getTaskName(), null);
    }
}
