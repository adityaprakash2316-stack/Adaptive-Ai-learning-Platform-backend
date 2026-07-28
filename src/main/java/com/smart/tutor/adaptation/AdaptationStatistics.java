package com.smart.tutor.adaptation;

import java.util.Map;

public record AdaptationStatistics(
        long totalAdaptationsRecorded,
        double averageSessionPerformance,
        Map<String, Long> adaptationStateDistribution) {

    public static AdaptationStatistics empty() {
        return new AdaptationStatistics(0, 0.0, Map.of());
    }
}
