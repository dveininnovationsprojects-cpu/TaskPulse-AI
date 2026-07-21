package com.nexora.taskpulseai.repository;

import com.nexora.taskpulseai.model.Project;
import com.nexora.taskpulseai.model.Sprint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SprintRepository extends JpaRepository<Sprint, Long> {
    List<Sprint> findByProject(Project project);
}
