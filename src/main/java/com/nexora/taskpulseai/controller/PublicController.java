package com.nexora.taskpulseai.controller;

import com.nexora.taskpulseai.dto.ProjectSummaryResponse;
import com.nexora.taskpulseai.service.ProjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final ProjectService projectService;

    public PublicController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/projects")
    public ResponseEntity<List<ProjectSummaryResponse>> getProjectSummaries() {
        return ResponseEntity.ok(projectService.getProjectSummaries());
    }
}
