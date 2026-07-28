package com.smart.tutor.knowledgegap;

import java.util.Map;

public record KnowledgeGapStatistics(
        long totalReportsGenerated,
        double averageSeverityValue,
        double averageConfidenceValue,
        Map<String, Long> severityDistribution) {

    public static KnowledgeGapStatistics empty() {
        return new KnowledgeGapStatistics(0, 0.0, 0.0, Map.of());
    }
}
