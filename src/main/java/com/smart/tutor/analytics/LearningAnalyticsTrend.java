package com.smart.tutor.analytics;

import java.util.List;
import java.util.Objects;

public record LearningAnalyticsTrend(String metricName, Direction direction, double changeMagnitude,
                                      List<Double> dataPoints) {

    public LearningAnalyticsTrend {
        Objects.requireNonNull(metricName, "metricName");
        Objects.requireNonNull(direction, "direction");
        dataPoints = dataPoints == null ? List.of() : List.copyOf(dataPoints);
    }

    public static LearningAnalyticsTrend of(String metricName, List<Double> chronologicalValues) {
        Objects.requireNonNull(metricName, "metricName");
        List<Double> values = chronologicalValues == null ? List.of() : List.copyOf(chronologicalValues);
        if (values.size() < 2) {
            return new LearningAnalyticsTrend(metricName, Direction.STABLE, 0.0, values);
        }
        int half = values.size() / 2;
        double firstHalfAverage = values.subList(0, half).stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double secondHalfAverage = values.subList(half, values.size()).stream()
                .mapToDouble(Double::doubleValue).average().orElse(0.0);
        double magnitude = secondHalfAverage - firstHalfAverage;
        Direction direction = magnitude > 0.05 ? Direction.IMPROVING : magnitude < -0.05 ? Direction.DECLINING : Direction.STABLE;
        return new LearningAnalyticsTrend(metricName, direction, magnitude, values);
    }

    public enum Direction { IMPROVING, STABLE, DECLINING }
}
