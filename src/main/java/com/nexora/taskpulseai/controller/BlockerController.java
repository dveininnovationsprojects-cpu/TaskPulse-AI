package com.nexora.taskpulseai.controller;

import com.nexora.taskpulseai.dto.BlockerRequestDTO;
import com.nexora.taskpulseai.model.Blocker;
import com.nexora.taskpulseai.service.BlockerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blockers")
public class BlockerController {

    private final BlockerService blockerService;

    public BlockerController(BlockerService blockerService) {
        this.blockerService = blockerService;
    }

    @PostMapping
    public ResponseEntity<Blocker> reportBlocker(@RequestBody BlockerRequestDTO dto) {
        return ResponseEntity.ok(blockerService.reportBlocker(dto));
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<Blocker> resolveBlocker(@PathVariable Long id) {
        return ResponseEntity.ok(blockerService.resolveBlocker(id));
    }

    @GetMapping("/active")
    public ResponseEntity<List<Blocker>> getActiveBlockers() {
        return ResponseEntity.ok(blockerService.getActiveBlockers());
    }

    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<Blocker>> getBlockersByTask(@PathVariable Long taskId) {
        return ResponseEntity.ok(blockerService.getBlockersByTask(taskId));
    }
}
