package com.smart.tutor.difficulty;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

@Component
public class DifficultyMetrics {

    private final LongAdder totalProfilesGenerated = new LongAdder();
    private final DoubleAdder challengeScoreSum = new DoubleAdder();
    private final DoubleAdder confidenceSum = new DoubleAdder();
    private final LongAdder totalIncreaseAdjustments = new LongAdder();
    private final LongAdder totalDecreaseAdjustments = new LongAdder();
    private final LongAdder totalMaintainAdjustments = new LongAdder();

    public void recordProfileGenerated(DifficultyRecommendation recommendation) {
        totalProfilesGenerated.increment();
        challengeScoreSum.add(recommendation.challengeScore().value());
        confidenceSum.add(recommendation.confidence().value());
        recommendation.adjustments().forEach(adjustment -> {
            switch (adjustment.direction()) {
                case INCREASE -> totalIncreaseAdjustments.increment();
                case DECREASE -> totalDecreaseAdjustments.increment();
                case MAINTAIN -> totalMaintainAdjustments.increment();
            }
        });
    }

    public Snapshot snapshot() {
        long total = totalProfilesGenerated.sum();
        return new Snapshot(
                total,
                total == 0 ? 0.0 : challengeScoreSum.sum() / total,
                total == 0 ? 0.0 : confidenceSum.sum() / total,
                totalIncreaseAdjustments.sum(),
                totalDecreaseAdjustments.sum(),
                totalMaintainAdjustments.sum());
    }

    public record Snapshot(long totalProfilesGenerated, double averageChallengeScore, double averageConfidence,
                            long totalIncreaseAdjustments, long totalDecreaseAdjustments,
                            long totalMaintainAdjustments) {
    }
}
