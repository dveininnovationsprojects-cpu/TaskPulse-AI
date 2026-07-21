package com.nexora.taskpulseai.dto;

import com.nexora.taskpulseai.model.Project;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ProjectSummaryResponse {
    private Long id;
    private String projectName;

    public static ProjectSummaryResponse fromProject(Project project) {
        return new ProjectSummaryResponse(project.getId(), project.getProjectName());
    }
}
