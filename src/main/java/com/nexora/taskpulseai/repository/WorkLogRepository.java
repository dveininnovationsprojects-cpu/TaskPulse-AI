package com.nexora.taskpulseai.repository;

import com.nexora.taskpulseai.model.WorkLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkLogRepository extends JpaRepository<WorkLog, Long> {
    List<WorkLog> findByTaskId(Long taskId);
    List<WorkLog> findByUserId(Long userId);
}
