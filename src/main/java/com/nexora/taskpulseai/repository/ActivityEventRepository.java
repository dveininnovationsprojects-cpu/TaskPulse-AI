package com.nexora.taskpulseai.repository;

import com.nexora.taskpulseai.model.ActivityEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityEventRepository extends JpaRepository<ActivityEvent, Long> {
    List<ActivityEvent> findByEntityTypeAndEntityId(String entityType, Long entityId);
    List<ActivityEvent> findByPerformedBy(String performedBy);
}
