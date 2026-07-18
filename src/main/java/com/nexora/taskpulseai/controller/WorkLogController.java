package com.nexora.taskpulseai.controller;

import com.nexora.taskpulseai.dto.WorkLogRequestDTO;
import com.nexora.taskpulseai.model.WorkLog;
import com.nexora.taskpulseai.service.WorkLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/worklogs")
public class WorkLogController {

    private final WorkLogService workLogService;

    public WorkLogController(WorkLogService workLogService) {
        this.workLogService = workLogService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEAD', 'DEVELOPER')")
    public ResponseEntity<WorkLog> logWork(@RequestBody WorkLogRequestDTO dto) {
        return ResponseEntity.ok(workLogService.logWork(dto));
    }

    @GetMapping("/task/{taskId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEAD', 'DEVELOPER', 'DATA_ANALYST', 'CLIENT_VIEWER')")
    public ResponseEntity<List<WorkLog>> getWorkLogsByTask(@PathVariable Long taskId) {
        return ResponseEntity.ok(workLogService.getWorkLogsByTask(taskId));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("@securityUtils.canViewUser(#userId)")
    public ResponseEntity<List<WorkLog>> getWorkLogsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(workLogService.getWorkLogsByUser(userId));
    }
}
