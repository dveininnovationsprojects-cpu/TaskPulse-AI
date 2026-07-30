package com.nexora.taskpulseai.controller;

import com.nexora.taskpulseai.config.SecurityUtils;
import com.nexora.taskpulseai.dto.WorkLogRequestDTO;
import com.nexora.taskpulseai.model.User;
import com.nexora.taskpulseai.model.WorkLog;
import com.nexora.taskpulseai.service.WorkLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/worklogs")
public class WorkLogController {

    private final WorkLogService workLogService;
    private final SecurityUtils securityUtils;

    public WorkLogController(WorkLogService workLogService, SecurityUtils securityUtils) {
        this.workLogService = workLogService;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEAD', 'DEVELOPER')")
    public ResponseEntity<WorkLog> logWork(@RequestBody WorkLogRequestDTO dto) {
        return ResponseEntity.ok(workLogService.logWork(dto));
    }

    @GetMapping("/my-worklogs")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<WorkLog>> getMyWorkLogs() {
        User currentUser = securityUtils.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.ok(Collections.emptyList());
        }
        return ResponseEntity.ok(workLogService.getWorkLogsByUser(currentUser.getId()));
    }

    @GetMapping("/task/{taskId}")
    @PreAuthorize("@securityUtils.canUpdateTaskStatus(#taskId) or hasAnyRole('DATA_ANALYST', 'CLIENT_VIEWER')")
    public ResponseEntity<List<WorkLog>> getWorkLogsByTask(@PathVariable Long taskId) {
        return ResponseEntity.ok(workLogService.getWorkLogsByTask(taskId));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("@securityUtils.canViewUser(#userId)")
    public ResponseEntity<List<WorkLog>> getWorkLogsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(workLogService.getWorkLogsByUser(userId));
    }
}
