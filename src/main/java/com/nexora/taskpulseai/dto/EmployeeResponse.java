package com.nexora.taskpulseai.dto;

import com.nexora.taskpulseai.model.Employee;
import com.nexora.taskpulseai.model.User;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeResponse {
    private Long employeeId;
    private Long userId;
    private String name;
    private String email;
    private String department;
    private String skills;
    private Double capacityHours;
    private Long reportingManagerId;

    public static EmployeeResponse fromEmployee(Employee employee) {
        EmployeeResponse dto = new EmployeeResponse();
        User user = employee.getUser();

        dto.setEmployeeId(employee.getId());
        dto.setUserId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setDepartment(employee.getDepartment());
        dto.setSkills(employee.getSkills());
        dto.setCapacityHours(employee.getCapacityHours());
        dto.setReportingManagerId(employee.getReportingManagerId());

        return dto;
    }
}
