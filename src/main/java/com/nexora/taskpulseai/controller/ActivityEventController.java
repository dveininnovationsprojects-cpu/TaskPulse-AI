package com.nexora.taskpulseai.controller;

import com.nexora.taskpulseai.model.ActivityEvent;
import com.nexora.taskpulseai.service.ActivityEventService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityEventController {

    private final ActivityEventService activityEventService;

    public ActivityEventController(ActivityEventService activityEventService) {
        this.activityEventService = activityEventService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEAD', 'DEVELOPER', 'DATA_ANALYST')")
    public ResponseEntity<List<ActivityEvent>> getAllActivities() {
        return ResponseEntity.ok(activityEventService.getAllActivities());
    }

    @GetMapping("/entity/{entityType}/{entityId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEAD')")
    public ResponseEntity<List<ActivityEvent>> getActivitiesByEntity(
            @PathVariable String entityType,
            @PathVariable Long entityId) {
        return ResponseEntity.ok(activityEventService.getActivitiesByEntity(entityType, entityId));
    }
}
