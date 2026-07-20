package com.nexora.taskpulseai.config;

import com.nexora.taskpulseai.model.*;
import com.nexora.taskpulseai.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("securityUtils")
public class SecurityUtils {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;
    private final BlockerRepository blockerRepository;

    public SecurityUtils(UserRepository userRepository, TaskRepository taskRepository,
                         ProjectRepository projectRepository, SprintRepository sprintRepository,
                         BlockerRepository blockerRepository) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.sprintRepository = sprintRepository;
        this.blockerRepository = blockerRepository;
    }

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        return userRepository.findByEmail(auth.getName()).orElse(null);
    }

    public String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return auth.getName();
        }
        return "SYSTEM";
    }

    public boolean hasRole(String... roles) {
        User user = getCurrentUser();
        if (user == null || user.getRole() == null) {
            return false;
        }
        String userRole = user.getRole().name();
        for (String role : roles) {
            if (userRole.equalsIgnoreCase(role)) {
                return true;
            }
        }
        return false;
    }

    public boolean canViewUser(Long targetUserId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;

        UserRole role = currentUser.getRole();
        if (role == UserRole.ADMIN || role == UserRole.PROJECT_MANAGER || role == UserRole.TEAM_LEAD || role == UserRole.DATA_ANALYST) {
            return true;
        }
        if (role == UserRole.DEVELOPER) {
            return currentUser.getId().equals(targetUserId);
        }
        return false;
    }

    public boolean canManageProject(Long projectId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        return currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.PROJECT_MANAGER;
    }

    public boolean canViewProject(Long projectId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;

        UserRole role = currentUser.getRole();
        if (role == UserRole.ADMIN || role == UserRole.PROJECT_MANAGER || role == UserRole.DATA_ANALYST || role == UserRole.CLIENT_VIEWER) {
            return true;
        }

        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (!projectOpt.isPresent()) return false;
        Project project = projectOpt.get();

        if (role == UserRole.TEAM_LEAD) {
            return project.getOwner() != null && project.getOwner().getId().equals(currentUser.getId());
        }
        if (role == UserRole.DEVELOPER) {
            return taskRepository.findByProjectId(projectId).stream()
                    .anyMatch(task -> task.getAssignee() != null && task.getAssignee().getId().equals(currentUser.getId()));
        }
        return false;
    }

    public boolean canCreateTask(Long projectId, Long sprintId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;

        UserRole role = currentUser.getRole();
        if (role == UserRole.ADMIN || role == UserRole.PROJECT_MANAGER) {
            return true;
        }
        if (role == UserRole.TEAM_LEAD) {
            if (sprintId != null) {
                Optional<Sprint> sprintOpt = sprintRepository.findById(sprintId);
                if (sprintOpt.isPresent()) {
                    Project project = sprintOpt.get().getProject();
                    return project.getOwner() != null && project.getOwner().getId().equals(currentUser.getId());
                }
            }
            if (projectId != null) {
                Optional<Project> projectOpt = projectRepository.findById(projectId);
                return projectOpt.isPresent() && projectOpt.get().getOwner() != null && projectOpt.get().getOwner().getId().equals(currentUser.getId());
            }
            return true;
        }
        return false;
    }

    public boolean canManageTask(Long taskId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;

        UserRole role = currentUser.getRole();
        if (role == UserRole.ADMIN || role == UserRole.PROJECT_MANAGER) {
            return true;
        }

        Optional<Task> taskOpt = taskRepository.findById(taskId);
        if (!taskOpt.isPresent()) return false;
        Task task = taskOpt.get();

        if (role == UserRole.TEAM_LEAD) {
            Project project = task.getProject();
            return project.getOwner() != null && project.getOwner().getId().equals(currentUser.getId());
        }

        return false;
    }

    public boolean canUpdateTaskStatus(Long taskId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;

        UserRole role = currentUser.getRole();
        if (role == UserRole.ADMIN || role == UserRole.PROJECT_MANAGER) {
            return true;
        }

        Optional<Task> taskOpt = taskRepository.findById(taskId);
        if (!taskOpt.isPresent()) return false;
        Task task = taskOpt.get();

        if (role == UserRole.TEAM_LEAD) {
            Project project = task.getProject();
            return project.getOwner() != null && project.getOwner().getId().equals(currentUser.getId());
        }

        if (role == UserRole.DEVELOPER) {
            return task.getAssignee() != null && task.getAssignee().getId().equals(currentUser.getId());
        }

        return false;
    }

    public boolean canResolveBlocker(Long blockerId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;

        UserRole role = currentUser.getRole();
        if (role == UserRole.ADMIN || role == UserRole.PROJECT_MANAGER) {
            return true;
        }

        Optional<Blocker> blockerOpt = blockerRepository.findById(blockerId);
        if (blockerOpt.isPresent()) {
            Task task = blockerOpt.get().getTask();
            if (role == UserRole.TEAM_LEAD) {
                Project project = task.getProject();
                return project.getOwner() != null && project.getOwner().getId().equals(currentUser.getId());
            }
        }
        return false;
    }

    public boolean canViewTask(Long taskId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;

        UserRole role = currentUser.getRole();
        if (role == UserRole.ADMIN || role == UserRole.PROJECT_MANAGER || role == UserRole.DATA_ANALYST || role == UserRole.CLIENT_VIEWER) {
            return true;
        }

        Optional<Task> taskOpt = taskRepository.findById(taskId);
        if (!taskOpt.isPresent()) return false;
        Task task = taskOpt.get();

        if (role == UserRole.TEAM_LEAD) {
            Project project = task.getProject();
            return project.getOwner() != null && project.getOwner().getId().equals(currentUser.getId());
        }

        if (role == UserRole.DEVELOPER) {
            return task.getAssignee() != null && task.getAssignee().getId().equals(currentUser.getId());
        }

        return false;
    }
}
