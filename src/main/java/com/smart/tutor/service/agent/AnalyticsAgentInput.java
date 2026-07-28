package com.smart.tutor.service.agent;

import java.util.List;
import java.util.Map;

public record AnalyticsAgentInput(
        Map<String, Long> failedConceptCounts,
        List<String> commonMisconceptions,
        double averageMastery,
        double averageHintUsage,
        int atRiskStudentCount
) {}
