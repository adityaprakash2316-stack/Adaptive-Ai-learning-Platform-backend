package com.smart.tutor.analytics;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LearningMetricCalculator {

    public double average(List<Double> values) {
        return values == null || values.isEmpty() ? 0.0
                : values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    public double stability(List<Double> values) {
        if (values == null || values.size() < 2) {
            return 1.0;
        }
        double mean = average(values);
        double variance = values.stream().mapToDouble(v -> Math.pow(v - mean, 2)).average().orElse(0.0);
        double stdDev = Math.sqrt(variance);
        return Math.max(0.0, 1.0 - stdDev);
    }

    public double completionRate(List<Double> completionPercentages) {
        if (completionPercentages == null || completionPercentages.isEmpty()) {
            return 0.0;
        }
        long completed = completionPercentages.stream().filter(p -> p >= 100.0).count();
        return (double) completed / completionPercentages.size();
    }

    public double sessionConsistency(List<java.time.LocalDateTime> sessionTimestamps) {
        if (sessionTimestamps == null || sessionTimestamps.size() < 2) {
            return 1.0;
        }
        List<Long> gaps = new java.util.ArrayList<>();
        for (int i = 1; i < sessionTimestamps.size(); i++) {
            gaps.add(java.time.Duration.between(sessionTimestamps.get(i - 1), sessionTimestamps.get(i)).toHours());
        }
        double meanGap = gaps.stream().mapToLong(Long::longValue).average().orElse(0.0);
        double variance = gaps.stream().mapToDouble(g -> Math.pow(g - meanGap, 2)).average().orElse(0.0);
        double stdDev = Math.sqrt(variance);
        double coefficientOfVariation = meanGap == 0 ? 0.0 : stdDev / meanGap;
        return Math.max(0.0, Math.min(1.0, 1.0 - coefficientOfVariation));
    }

    public double revisionFrequency(List<String> weakConcepts, List<String> improvementAreasAcrossSessions) {
        if (weakConcepts == null || weakConcepts.isEmpty()) {
            return 0.0;
        }
        if (improvementAreasAcrossSessions == null || improvementAreasAcrossSessions.isEmpty()) {
            return 0.0;
        }
        long repeated = weakConcepts.stream().filter(improvementAreasAcrossSessions::contains).count();
        return (double) repeated / weakConcepts.size();
    }

    public LearningAnalyticsTrend trend(String metricName, List<Double> chronologicalValues) {
        return LearningAnalyticsTrend.of(metricName, chronologicalValues);
    }
}
