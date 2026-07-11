package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.WorkLogRequestDTO;
import com.nexora.taskpulseai.model.*;
import com.nexora.taskpulseai.repository.TaskRepository;
import com.nexora.taskpulseai.repository.UserRepository;
import com.nexora.taskpulseai.repository.WorkLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + dto.getUserId()));

        WorkLog workLog = new WorkLog();
        workLog.setTask(task);
        workLog.setUser(user);
        workLog.setLoggedHours(dto.getLoggedHours());
        workLog.setLogDate(dto.getLogDate());
        workLog.setDescription(dto.getDescription());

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
