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
    private final ActivityEventService activityEventService;

    public BlockerService(BlockerRepository blockerRepository, TaskRepository taskRepository,
                          UserRepository userRepository, ActivityEventService activityEventService) {
        this.blockerRepository = blockerRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.activityEventService = activityEventService;
    }

    @Transactional
    public Blocker reportBlocker(BlockerRequestDTO dto) {
        Task task = taskRepository.findById(dto.getTaskId())
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + dto.getTaskId()));

        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        User currentUser = null;
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            currentUser = userRepository.findByEmail(auth.getName()).orElse(null);
        }

        Long reportedById = dto.getReportedById();
        if (reportedById == null && currentUser != null) {
            reportedById = currentUser.getId();
        }
        if (reportedById == null) {
            throw new IllegalArgumentException("ReportedBy user ID is required.");
        }
        final Long targetReportedById = reportedById;

        User reportedBy = userRepository.findById(targetReportedById)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + targetReportedById));

        if (currentUser != null && currentUser.getRole() == UserRole.DEVELOPER) {
            if (!currentUser.getId().equals(targetReportedById)) {
                throw new org.springframework.security.access.AccessDeniedException("You can only report blockers for yourself.");
            }
            if (task.getAssignee() == null || !task.getAssignee().getId().equals(currentUser.getId())) {
                throw new org.springframework.security.access.AccessDeniedException("You can only report blockers on your assigned tasks.");
            }
        }

        String oldStatus = task.getStatus().name();

        Blocker blocker = new Blocker();
        blocker.setTask(task);
        blocker.setReportedBy(reportedBy);
        blocker.setReason(dto.getReason());
        blocker.setStatus(BlockerStatus.ACTIVE);
        blocker.setExpectedResolutionDate(dto.getExpectedResolutionDate());

        Blocker savedBlocker = blockerRepository.save(blocker);

        task.setStatus(TaskStatus.BLOCKED);
        taskRepository.save(task);

        activityEventService.logActivity("BLOCKER", savedBlocker.getId(), "BLOCKER_REPORT", null, savedBlocker.getReason());
        if (!oldStatus.equals("BLOCKED")) {
            activityEventService.logActivity("TASK", task.getId(), "STATUS_CHANGE", oldStatus, "BLOCKED");
        }

        return savedBlocker;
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
        String oldStatus = task.getStatus().name();
        task.setStatus(TaskStatus.IN_PROGRESS);
        taskRepository.save(task);

        Blocker savedBlocker = blockerRepository.save(blocker);

        activityEventService.logActivity("BLOCKER", savedBlocker.getId(), "BLOCKER_RESOLVED", savedBlocker.getReason(), "RESOLVED");
        if (!oldStatus.equals("IN_PROGRESS")) {
            activityEventService.logActivity("TASK", task.getId(), "STATUS_CHANGE", oldStatus, "IN_PROGRESS");
        }

        return savedBlocker;
    }

    public List<Blocker> getActiveBlockers() {
        return blockerRepository.findByStatus(BlockerStatus.ACTIVE);
    }

    public List<Blocker> getBlockersByTask(Long taskId) {
        return blockerRepository.findByTaskId(taskId);
    }
}
