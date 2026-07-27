package com.nexora.taskpulseai.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class KpiCard {
    private String title;
    private String value;
    private String trend; // e.g., "+5% from last week"
    private String icon; // For frontend to display an icon, e.g., "project-icon"
}
