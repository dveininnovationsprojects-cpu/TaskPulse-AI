package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.model.ActivityEvent;
import java.util.List;




public interface ActivityEventService {
    ActivityEvent logActivity(String entityType, Long entityId, String action, String oldValue, String newValue);
    List<ActivityEvent> getAllActivities();
    List<ActivityEvent> getActivitiesByEntity(String entityType, Long entityId);
}
