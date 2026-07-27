package com.nexora.taskpulseai.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class AnalyticsQueryResponse {
    private String queryTitle;
    private Map<String, String> queryParameters;
    private List<?> results; // Can hold a list of any type of data (e.g., trend points, comparison rows)
}
