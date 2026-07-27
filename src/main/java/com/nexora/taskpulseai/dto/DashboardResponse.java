package com.nexora.taskpulseai.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class DashboardResponse {
    private String dashboardTitle;
    private List<KpiCard> kpiCards;
    private Map<String, Object> charts; // Flexible map for chart data, e.g., "projectStatusChart" -> data
    private List<?> tableData; // Flexible list for table rows, e.g., List<MyTasksDto>
}
