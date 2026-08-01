package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.WorkLogRequestDTO;
import com.nexora.taskpulseai.model.*;
import com.nexora.taskpulseai.repository.TaskRepository;
import com.nexora.taskpulseai.repository.UserRepository;
import com.nexora.taskpulseai.repository.WorkLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
public class WorkLogService {

    private final WorkLogRepository workLogRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public WorkLogService(WorkLogRepository workLogRepository, TaskRepository taskRepository, UserRepository userRepository) {
        this.workLogRepository = workLogRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public WorkLog logWork(WorkLogRequestDTO dto) {
        Task task = taskRepository.findById(dto.getTaskId())
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + dto.getTaskId()));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = null;
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            currentUser = userRepository.findByEmail(auth.getName()).orElse(null);
        }

        Long userId = dto.getUserId();
        if (userId == null && currentUser != null) {
            userId = currentUser.getId();
        }
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required for work log.");
        }
        final Long targetUserId = userId;

        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + targetUserId));

        if (currentUser != null && currentUser.getRole() == UserRole.DEVELOPER) {
            if (!currentUser.getId().equals(targetUserId)) {
                throw new org.springframework.security.access.AccessDeniedException("You can only log work for yourself.");
            }
            if (task.getAssignee() == null || !task.getAssignee().getId().equals(currentUser.getId())) {
                throw new org.springframework.security.access.AccessDeniedException("You can only log work for your assigned tasks.");
            }
        }

        WorkLog workLog = new WorkLog();
        workLog.setTask(task);
        workLog.setUser(user);
        workLog.setLoggedHours(dto.getLoggedHours());
        workLog.setLogDate(dto.getLogDate());
        workLog.setDescription(dto.getNotes() != null ? dto.getNotes() : dto.getDescription());
        workLog.setProgressPercent(dto.getProgressPercent());

        double currentActual = task.getActualHours() != null ? task.getActualHours() : 0.0;
        task.setActualHours(currentActual + dto.getLoggedHours());
        taskRepository.save(task);

        return workLogRepository.save(workLog);
    }

    public List<WorkLog> getWorkLogsByTask(Long taskId) {
        return workLogRepository.findByTaskId(taskId);
    }

    public List<WorkLog> getWorkLogsByUser(Long userId) {
        return workLogRepository.findByUserId(userId);
    }
}
