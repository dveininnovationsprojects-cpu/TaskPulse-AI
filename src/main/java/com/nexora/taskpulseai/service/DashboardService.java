package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.DashboardResponse;
import com.nexora.taskpulseai.dto.KpiCard;
import com.nexora.taskpulseai.dto.MyTaskDto;
import com.nexora.taskpulseai.dto.TeamWorkloadDto;
import com.nexora.taskpulseai.model.Project;
import com.nexora.taskpulseai.model.User;
import com.nexora.taskpulseai.model.UserRole;
import com.nexora.taskpulseai.repository.EmployeeRepository;
import com.nexora.taskpulseai.repository.ProjectRepository;
import com.nexora.taskpulseai.repository.SprintRepository;
import com.nexora.taskpulseai.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;
    private final EmployeeRepository employeeRepository;

    public DashboardService(UserRepository userRepository, ProjectRepository projectRepository,
                            SprintRepository sprintRepository, EmployeeRepository employeeRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.sprintRepository = sprintRepository;
        this.employeeRepository = employeeRepository;
    }

    public DashboardResponse getDashboardData() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        UserRole role = user.getRole();

        switch (role) {
            case ADMIN:
                return buildAdminDashboard();
            case PROJECT_MANAGER:
                return buildProjectManagerDashboard(user);
            case TEAM_LEAD:
                return buildTeamLeadDashboard(user);
            case DEVELOPER:
                return buildDeveloperDashboard(user);
            case CLIENT_VIEWER:
                return buildClientViewerDashboard(user);
            default:
                return buildDefaultDashboard(user);
        }
    }

    private DashboardResponse buildAdminDashboard() {
        DashboardResponse response = new DashboardResponse();
        response.setDashboardTitle("Executive Dashboard");

        List<KpiCard> kpiCards = new ArrayList<>();
        kpiCards.add(new KpiCard("Total Projects", String.valueOf(projectRepository.count()), "", "project-icon"));
        kpiCards.add(new KpiCard("Total Users", String.valueOf(userRepository.count()), "", "user-icon"));
        kpiCards.add(new KpiCard("Sprint Risk (High)", "N/A", "From AI Service", "sprint-risk-icon"));
        kpiCards.add(new KpiCard("Team Utilization", "N/A", "From AI Service", "team-icon"));
        response.setKpiCards(kpiCards);

        response.setCharts(new HashMap<>());
        // Placeholder for charts like "Overdue Trend" and "Blocker Summary"

        // Placeholder for Team Workload table
        List<TeamWorkloadDto> workloadData = List.of(
                new TeamWorkloadDto(1L, "Navin", 5, 3, 75.0, "Balanced"),
                new TeamWorkloadDto(2L, "Selvamani", 8, 4, 95.0, "Overloaded")
        );
        response.setTableData(workloadData);

        return response;
    }

    private DashboardResponse buildProjectManagerDashboard(User user) {
        DashboardResponse response = new DashboardResponse();
        response.setDashboardTitle("Manager Dashboard");

        List<KpiCard> kpiCards = new ArrayList<>();
        long projectsOwned = projectRepository.countByOwner(user);
        kpiCards.add(new KpiCard("My Projects", String.valueOf(projectsOwned), "", "project-icon"));
        kpiCards.add(new KpiCard("My Team's Overdue Tasks", "N/A", "From Task Module", "task-icon"));
        kpiCards.add(new KpiCard("My Sprints' Health", "N/A", "From AI Service", "sprint-health-icon"));
        kpiCards.add(new KpiCard("Workload Balance", "N/A", "From AI Service", "workload-icon"));
        response.setKpiCards(kpiCards);

        // Placeholder for charts like "Sprint Progress"

        // Placeholder for Assignee Workload table
        List<TeamWorkloadDto> workloadData = List.of(
                new TeamWorkloadDto(1L, "Navin", 5, 3, 75.0, "Balanced"),
                new TeamWorkloadDto(2L, "Selvamani", 8, 4, 95.0, "Overloaded")
        );
        response.setTableData(workloadData);

        return response;
    }

    private DashboardResponse buildTeamLeadDashboard(User user) {
        DashboardResponse response = new DashboardResponse();
        response.setDashboardTitle("Team Lead Dashboard");

        List<KpiCard> kpiCards = new ArrayList<>();
        kpiCards.add(new KpiCard("Assigned Sprint Tasks", "N/A", "", "task-icon"));
        kpiCards.add(new KpiCard("Blockers to Resolve", "N/A", "", "blocker-icon"));
        kpiCards.add(new KpiCard("Pending Work Logs", "N/A", "", "log-icon"));
        response.setKpiCards(kpiCards);

        // Placeholder for table of tasks in the current sprint
        List<MyTaskDto> tasks = List.of(
                new MyTaskDto(101L, "Implement Login API", "TaskPulse AI", "In Progress", LocalDate.now().plusDays(3), "High"),
                new MyTaskDto(102L, "Create User Model", "TaskPulse AI", "Completed", LocalDate.now().minusDays(1), "High")
        );
        response.setTableData(tasks);

        return response;
    }

    private DashboardResponse buildDeveloperDashboard(User user) {
        DashboardResponse response = new DashboardResponse();
        response.setDashboardTitle("My Dashboard");

        List<KpiCard> kpiCards = new ArrayList<>();
        kpiCards.add(new KpiCard("My Assigned Tasks", "N/A", "", "task-icon"));
        kpiCards.add(new KpiCard("My Overdue Tasks", "N/A", "", "overdue-icon"));
        kpiCards.add(new KpiCard("My Blockers", "N/A", "", "blocker-icon"));
        response.setKpiCards(kpiCards);

        // Placeholder for table of the developer's assigned tasks
        List<MyTaskDto> myTasks = List.of(
                new MyTaskDto(101L, "Implement Login API", "TaskPulse AI", "In Progress", LocalDate.now().plusDays(3), "High"),
                new MyTaskDto(105L, "Write Unit Tests", "TaskPulse AI", "Not Started", LocalDate.now().plusDays(5), "Medium")
        );
        response.setTableData(myTasks);

        return response;
    }

    private DashboardResponse buildClientViewerDashboard(User user) {
        DashboardResponse response = new DashboardResponse();
        response.setDashboardTitle("Project Overview");

        Project assignedProject = user.getAssignedProject();
        if (assignedProject == null) {
            response.setKpiCards(List.of(new KpiCard("No Project Assigned", "", "", "error-icon")));
            return response;
        }

        List<KpiCard> kpiCards = new ArrayList<>();
        kpiCards.add(new KpiCard("Project Name", assignedProject.getProjectName(), "", "project-icon"));
        kpiCards.add(new KpiCard("Project Status", assignedProject.getStatus().toString(), "", "status-icon"));
        kpiCards.add(new KpiCard("Overall Progress", "N/A", "From Task Module", "progress-icon"));
        kpiCards.add(new KpiCard("Project Risk", "N/A", "From AI Service", "risk-icon"));
        response.setKpiCards(kpiCards);

        // Placeholder for high-level milestone/sprint summary
        response.setTableData(Collections.emptyList());

        return response;
    }

    private DashboardResponse buildDefaultDashboard(User user) {
        DashboardResponse response = new DashboardResponse();
        response.setDashboardTitle("My Dashboard");
        response.setKpiCards(List.of(new KpiCard("Welcome", user.getName(), "No specific role dashboard configured.", "user-icon")));
        return response;
    }
}
