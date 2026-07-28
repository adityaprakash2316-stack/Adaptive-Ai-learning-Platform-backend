package com.smart.tutor.reflection;

import java.util.Map;

public record ReflectionStatistics(
        long totalReflectionsGenerated,
        double averageReflectionScoreValue,
        double averageConfidenceValue,
        Map<String, Long> reflectionScoreBandDistribution) {

    public static ReflectionStatistics empty() {
        return new ReflectionStatistics(0, 0.0, 0.0, Map.of());
    }
}
