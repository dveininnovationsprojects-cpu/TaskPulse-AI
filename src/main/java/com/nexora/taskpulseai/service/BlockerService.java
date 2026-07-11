package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.BlockerRequestDTO;
import com.nexora.taskpulseai.model.*;
import com.nexora.taskpulseai.repository.BlockerRepository;
import com.nexora.taskpulseai.repository.TaskRepository;
import com.nexora.taskpulseai.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BlockerService {

    private final BlockerRepository blockerRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public BlockerService(BlockerRepository blockerRepository, TaskRepository taskRepository, UserRepository userRepository) {
        this.blockerRepository = blockerRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Blocker reportBlocker(BlockerRequestDTO dto) {
        Task task = taskRepository.findById(dto.getTaskId())
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + dto.getTaskId()));

        User reportedBy = userRepository.findById(dto.getReportedById())
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + dto.getReportedById()));

        Blocker blocker = new Blocker();
        blocker.setTask(task);
        blocker.setReportedBy(reportedBy);
        blocker.setReason(dto.getReason());
        blocker.setStatus(BlockerStatus.ACTIVE);

        task.setStatus(TaskStatus.BLOCKED);
        taskRepository.save(task);

        return blockerRepository.save(blocker);
    }

    @Transactional
    public Blocker resolveBlocker(Long blockerId) {
        Blocker blocker = blockerRepository.findById(blockerId)
                .orElseThrow(() -> new IllegalArgumentException("Blocker not found with id: " + blockerId));

        if (blocker.getStatus() == BlockerStatus.RESOLVED) {
            throw new IllegalStateException("Blocker is already resolved");
        }

        blocker.setStatus(BlockerStatus.RESOLVED);
        blocker.setResolvedAt(LocalDateTime.now());

        Task task = blocker.getTask();
        task.setStatus(TaskStatus.IN_PROGRESS);
        taskRepository.save(task);

        return blockerRepository.save(blocker);
    }

    public List<Blocker> getActiveBlockers() {
        return blockerRepository.findByStatus(BlockerStatus.ACTIVE);
    }

    public List<Blocker> getBlockersByTask(Long taskId) {
        return blockerRepository.findByTaskId(taskId);
    }
}
