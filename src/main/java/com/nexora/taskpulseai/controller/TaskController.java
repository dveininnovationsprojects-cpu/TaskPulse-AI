package com.nexora.taskpulseai.controller;

import com.nexora.taskpulseai.dto.TaskRequestDTO;
import com.nexora.taskpulseai.config.SecurityUtils;
import com.nexora.taskpulseai.model.User;
import com.nexora.taskpulseai.model.Task;
import com.nexora.taskpulseai.model.TaskStatus;
import com.nexora.taskpulseai.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final SecurityUtils securityUtils;

    public TaskController(TaskService taskService, SecurityUtils securityUtils) {
        this.taskService = taskService;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    @PreAuthorize("@securityUtils.canCreateTask(#dto.projectId, #dto.sprintId)")
    public ResponseEntity<Task> createTask(@RequestBody TaskRequestDTO dto) {
        return ResponseEntity.ok(taskService.createTask(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@securityUtils.canManageTask(#id)")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @RequestBody TaskRequestDTO dto) {
        return ResponseEntity.ok(taskService.updateTask(id, dto));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("@securityUtils.canUpdateTaskStatus(#id)")
    public ResponseEntity<Task> updateTaskStatus(@PathVariable Long id, @RequestParam TaskStatus status) {
        return ResponseEntity.ok(taskService.updateTaskStatus(id, status));
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("@securityUtils.canManageTask(#id)")
    public ResponseEntity<Task> assignTask(@PathVariable Long id, @RequestParam(required = false) Long assigneeId) {
        return ResponseEntity.ok(taskService.assignTask(id, assigneeId));
    }

    @GetMapping("/project/{projectId}")
    @PreAuthorize("@securityUtils.canViewProject(#projectId)")
    public ResponseEntity<List<Task>> getTasksByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(taskService.getTasksByProject(projectId));
    }

    @GetMapping("/sprint/{sprintId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEAD', 'DEVELOPER', 'DATA_ANALYST', 'CLIENT_VIEWER')")
    public ResponseEntity<List<Task>> getTasksBySprint(@PathVariable Long sprintId) {
        return ResponseEntity.ok(taskService.getTasksBySprint(sprintId));
    }

    @GetMapping("/my-tasks")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Task>> getMyTasks() {
        User currentUser = securityUtils.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.ok(Collections.emptyList());
        }
        return ResponseEntity.ok(taskService.getTasksByAssignee(currentUser.getId()));
    }

    @GetMapping("/assignee/{assigneeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEAD', 'DATA_ANALYST') or (hasRole('DEVELOPER') and @securityUtils.getCurrentUser().id == #assigneeId)")
    public ResponseEntity<List<Task>> getTasksByAssignee(@PathVariable Long assigneeId) {
        return ResponseEntity.ok(taskService.getTasksByAssignee(assigneeId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@securityUtils.canViewTask(#id)")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@securityUtils.canManageTask(#id)")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok().build();
    }
}
