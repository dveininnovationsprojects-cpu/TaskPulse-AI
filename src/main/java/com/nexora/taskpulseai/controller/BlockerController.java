package com.nexora.taskpulseai.controller;

import com.nexora.taskpulseai.dto.BlockerRequestDTO;
import com.nexora.taskpulseai.model.Blocker;
import com.nexora.taskpulseai.service.BlockerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/blockers")
public class BlockerController {

    private final BlockerService blockerService;

    public BlockerController(BlockerService blockerService) {
        this.blockerService = blockerService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEAD', 'DEVELOPER')")
    public ResponseEntity<Blocker> reportBlocker(@RequestBody BlockerRequestDTO dto) {
        return ResponseEntity.ok(blockerService.reportBlocker(dto));
    }

    @PutMapping("/{id}/resolve")
    @PreAuthorize("@securityUtils.canResolveBlocker(#id)")
    public ResponseEntity<Blocker> resolveBlocker(@PathVariable Long id) {
        return ResponseEntity.ok(blockerService.resolveBlocker(id));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEAD', 'DEVELOPER', 'DATA_ANALYST', 'CLIENT_VIEWER')")
    public ResponseEntity<List<Blocker>> getActiveBlockers() {
        return ResponseEntity.ok(blockerService.getActiveBlockers());
    }

    @GetMapping("/task/{taskId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEAD', 'DEVELOPER', 'DATA_ANALYST', 'CLIENT_VIEWER')")
    public ResponseEntity<List<Blocker>> getBlockersByTask(@PathVariable Long taskId) {
        return ResponseEntity.ok(blockerService.getBlockersByTask(taskId));
    }
}
