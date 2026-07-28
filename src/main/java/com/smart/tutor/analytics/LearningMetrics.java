package com.smart.tutor.analytics;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

@Component
public class LearningMetrics {

    private final LongAdder totalReportsGenerated = new LongAdder();
    private final DoubleAdder velocitySum = new DoubleAdder();
    private final DoubleAdder masterySum = new DoubleAdder();
    private final DoubleAdder engagementSum = new DoubleAdder();
    private final DoubleAdder accuracySum = new DoubleAdder();
    private final DoubleAdder confidenceSum = new DoubleAdder();
    private final DoubleAdder retentionSum = new DoubleAdder();
    private final LongAdder totalInsightsGenerated = new LongAdder();

    public void recordReportGenerated(LearningAnalyticsResult result) {
        totalReportsGenerated.increment();
        velocitySum.add(result.velocity().score().value());
        masterySum.add(result.mastery().score().value());
        engagementSum.add(result.engagement().score().value());
        accuracySum.add(result.accuracy().score().value());
        confidenceSum.add(result.confidence().score().value());
        retentionSum.add(result.retention().score().value());
        totalInsightsGenerated.add(result.insights().size());
    }

    public Snapshot snapshot() {
        long total = totalReportsGenerated.sum();
        return new Snapshot(
                total,
                average(velocitySum.sum(), total),
                average(masterySum.sum(), total),
                average(engagementSum.sum(), total),
                average(accuracySum.sum(), total),
                average(confidenceSum.sum(), total),
                average(retentionSum.sum(), total),
                totalInsightsGenerated.sum());
    }

    private double average(double sum, long total) {
        return total == 0 ? 0.0 : sum / total;
    }

    public record Snapshot(long totalReportsGenerated, double averageVelocity, double averageMastery,
                            double averageEngagement, double averageAccuracy, double averageConfidence,
                            double averageRetention, long totalInsightsGenerated) {
    }
}
