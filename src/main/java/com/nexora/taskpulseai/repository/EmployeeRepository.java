package com.nexora.taskpulseai.repository;

import com.nexora.taskpulseai.model.Employee;
import com.nexora.taskpulseai.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByUser(User user);
}
