package com.smart.tutor.academicanalytics;

import com.smart.tutor.analytics.LearningAnalyticsService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class PerformanceDistributionAnalyzer {

    private static final double[] BUCKET_BOUNDS = {0.0, 0.2, 0.4, 0.6, 0.8, 1.0001};
    private static final String[] BUCKET_LABELS = {"0-20%", "20-40%", "40-60%", "60-80%", "80-100%"};

    private final LearningAnalyticsService learningAnalyticsService;

    public PerformanceDistributionAnalyzer(LearningAnalyticsService learningAnalyticsService) {
        this.learningAnalyticsService = learningAnalyticsService;
    }

    public PerformanceDistribution analyze(List<Long> studentIds) {
        Objects.requireNonNull(studentIds, "studentIds");
        List<Double> masteryValues = studentIds.stream()
                .distinct()
                .map(learningAnalyticsService::preview)
                .map(r -> r.masteryStatistics().value())
                .sorted()
                .toList();

        if (masteryValues.isEmpty()) {
            return new PerformanceDistribution(List.of(), 0.0, 0.0);
        }

        List<PerformanceDistribution.Bucket> buckets = new ArrayList<>();
        for (int i = 0; i < BUCKET_LABELS.length; i++) {
            double lower = BUCKET_BOUNDS[i];
            double upper = BUCKET_BOUNDS[i + 1];
            long count = masteryValues.stream().filter(v -> v >= lower && v < upper).count();
            buckets.add(new PerformanceDistribution.Bucket(BUCKET_LABELS[i], lower, upper, count));
        }

        double median = median(masteryValues);
        double mean = masteryValues.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double variance = masteryValues.stream().mapToDouble(v -> Math.pow(v - mean, 2)).average().orElse(0.0);

        return new PerformanceDistribution(buckets, median, Math.sqrt(variance));
    }

    private static double median(List<Double> sortedValues) {
        int size = sortedValues.size();
        if (size % 2 == 1) {
            return sortedValues.get(size / 2);
        }
        return (sortedValues.get(size / 2 - 1) + sortedValues.get(size / 2)) / 2.0;
    }
}
