package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.model.ActivityEvent;
import com.nexora.taskpulseai.repository.ActivityEventRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActivityEventServiceImpl implements ActivityEventService {

    private final ActivityEventRepository activityEventRepository;

    public ActivityEventServiceImpl(ActivityEventRepository activityEventRepository) {
        this.activityEventRepository = activityEventRepository;
    }

    @Override
    @Transactional
    public ActivityEvent logActivity(String entityType, Long entityId, String action, String oldValue, String newValue) {
        String performedBy = "SYSTEM";
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            performedBy = auth.getName();
        }

        ActivityEvent event = new ActivityEvent();
        event.setEntityType(entityType);
        event.setEntityId(entityId);
        event.setAction(action);
        event.setOldValue(oldValue);
        event.setNewValue(newValue);
        event.setPerformedBy(performedBy);
        event.setTimestamp(LocalDateTime.now());

        return activityEventRepository.save(event);
    }

    @Override
    public List<ActivityEvent> getAllActivities() {
        return activityEventRepository.findAll();
    }

    @Override
    public List<ActivityEvent> getActivitiesByEntity(String entityType, Long entityId) {
        return activityEventRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }
}
