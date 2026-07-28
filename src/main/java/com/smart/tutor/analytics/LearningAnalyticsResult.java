package com.smart.tutor.analytics;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record LearningAnalyticsResult(
        LearningVelocityAnalyzer.Result velocity,
        MasteryProgressAnalyzer.Result mastery,
        EngagementAnalyzer.Result engagement,
        AccuracyAnalyzer.Result accuracy,
        ConfidenceAnalyzer.Result confidence,
        RetentionAnalyzer.Result retention,
        Map<String, Double> conceptMastery,
        List<LearningAnalyticsInsight> insights) {

    public LearningAnalyticsResult {
        Objects.requireNonNull(velocity, "velocity");
        Objects.requireNonNull(mastery, "mastery");
        Objects.requireNonNull(engagement, "engagement");
        Objects.requireNonNull(accuracy, "accuracy");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(retention, "retention");
        conceptMastery = conceptMastery == null ? Map.of() : Map.copyOf(conceptMastery);
        insights = insights == null ? List.of() : List.copyOf(insights);
    }
}
