package com.smart.tutor.recommendation;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

@Component
public class RecommendationMetrics {

    private final LongAdder totalRecommendationsGenerated = new LongAdder();
    private final DoubleAdder scoreSum = new DoubleAdder();
    private final DoubleAdder confidenceSum = new DoubleAdder();
    private final LongAdder totalTopicsGenerated = new LongAdder();
    private final LongAdder totalPracticeGenerated = new LongAdder();
    private final LongAdder totalRevisionGenerated = new LongAdder();
    private final LongAdder totalResourcesGenerated = new LongAdder();

    public void recordRecommendationGenerated(RecommendationProfile profile) {
        totalRecommendationsGenerated.increment();
        scoreSum.add(profile.overallScore().value());
        confidenceSum.add(profile.overallConfidence().value());
        totalTopicsGenerated.add(profile.topics().items().size());
        totalPracticeGenerated.add(profile.practice().items().size());
        totalRevisionGenerated.add(profile.revision().items().size());
        totalResourcesGenerated.add(profile.resources().items().size());
    }

    public Snapshot snapshot() {
        long total = totalRecommendationsGenerated.sum();
        return new Snapshot(
                total,
                total == 0 ? 0.0 : scoreSum.sum() / total,
                total == 0 ? 0.0 : confidenceSum.sum() / total,
                totalTopicsGenerated.sum(),
                totalPracticeGenerated.sum(),
                totalRevisionGenerated.sum(),
                totalResourcesGenerated.sum());
    }

    public record Snapshot(long totalRecommendationsGenerated, double averageScore, double averageConfidence,
                            long totalTopicsGenerated, long totalPracticeGenerated, long totalRevisionGenerated,
                            long totalResourcesGenerated) {
    }
}
