package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.EmployeeCreateRequest;
import com.nexora.taskpulseai.dto.EmployeeResponse;
import com.nexora.taskpulseai.dto.EmployeeUpdateRequest;
import com.nexora.taskpulseai.exception.BadRequestException;
import com.nexora.taskpulseai.exception.ResourceNotFoundException;
import com.nexora.taskpulseai.model.Employee;
import com.nexora.taskpulseai.model.User;
import com.nexora.taskpulseai.repository.EmployeeRepository;
import com.nexora.taskpulseai.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final UserService userService; // Inject UserService

    public EmployeeService(EmployeeRepository employeeRepository, UserRepository userRepository, UserService userService) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Transactional
    public EmployeeResponse createEmployee(EmployeeCreateRequest createRequest) {
        User user = userRepository.findById(createRequest.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + createRequest.getUserId()));

        // Check if an employee profile already exists for this user
        employeeRepository.findByUser(user).ifPresent(e -> {
            throw new BadRequestException("An employee profile already exists for user ID: " + user.getId());
        });

        Employee employee = new Employee();
        employee.setUser(user);
        employee.setDepartment(createRequest.getDepartment());
        employee.setSkills(createRequest.getSkills());
        employee.setCapacityHours(createRequest.getCapacityHours());
        employee.setReportingManagerId(createRequest.getReportingManagerId());

        Employee savedEmployee = employeeRepository.save(employee);

        // Activate the user after creating their employee profile
        userService.activateUser(user.getId());

        return EmployeeResponse.fromEmployee(savedEmployee);
    }

    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(EmployeeResponse::fromEmployee)
                .collect(Collectors.toList());
    }

    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + id));
        return EmployeeResponse.fromEmployee(employee);
    }

    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest updateRequest) {
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + id));

        if (updateRequest.getDepartment() != null) {
            existingEmployee.setDepartment(updateRequest.getDepartment());
        }
        if (updateRequest.getSkills() != null) {
            existingEmployee.setSkills(updateRequest.getSkills());
        }
        if (updateRequest.getCapacityHours() != null) {
            existingEmployee.setCapacityHours(updateRequest.getCapacityHours());
        }
        if (updateRequest.getReportingManagerId() != null) {
            existingEmployee.setReportingManagerId(updateRequest.getReportingManagerId());
        }

        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        return EmployeeResponse.fromEmployee(updatedEmployee);
    }

    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee not found with ID: " + id);
        }
        // Optionally, deactivate the associated user when employee is deleted
        // User user = employeeRepository.findById(id).get().getUser();
        // userService.deactivateUser(user.getId());
        employeeRepository.deleteById(id);
    }
}
