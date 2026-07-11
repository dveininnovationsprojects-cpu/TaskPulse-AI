package com.nexora.taskpulseai.repository;

import com.nexora.taskpulseai.model.Blocker;
import com.nexora.taskpulseai.model.BlockerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlockerRepository extends JpaRepository<Blocker, Long> {
    List<Blocker> findByTaskId(Long taskId);
    List<Blocker> findByStatus(BlockerStatus status);
}
