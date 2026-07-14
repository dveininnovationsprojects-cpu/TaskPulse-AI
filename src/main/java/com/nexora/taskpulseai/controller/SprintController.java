package com.nexora.taskpulseai.controller;

import com.nexora.taskpulseai.dto.SprintRequestDTO;
import com.nexora.taskpulseai.model.Sprint;
import com.nexora.taskpulseai.model.SprintStatus;
import com.nexora.taskpulseai.service.SprintService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sprints")
public class SprintController {

    private final SprintService sprintService;

    public SprintController(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @PostMapping
    // DEVELOPER access enabled for testing sprint creation workflow
    @PreAuthorize("hasAnyRole('DEVELOPER', 'PROJECT_MANAGER', 'TEAM_LEAD', 'ADMIN')")
    public ResponseEntity<Sprint> createSprint(@RequestBody SprintRequestDTO dto) {
        return ResponseEntity.ok(sprintService.createSprint(dto));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<Sprint>> getSprintsByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(sprintService.getSprintsByProject(projectId));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'PROJECT_MANAGER', 'TEAM_LEAD', 'ADMIN')")
    public ResponseEntity<Sprint> updateSprintStatus(@PathVariable Long id, @RequestParam SprintStatus status) {
        return ResponseEntity.ok(sprintService.updateSprintStatus(id, status));
    }
}