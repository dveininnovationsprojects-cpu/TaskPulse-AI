package com.nexora.taskpulseai.repository;

import com.nexora.taskpulseai.model.Project;
import com.nexora.taskpulseai.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    long countByOwner(User owner);
    List<Project> findByOwner(User owner);
}
