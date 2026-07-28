package com.smart.tutor.adaptation;

import java.util.List;
import java.util.Objects;

public record AdaptationProfile(
        double overallSessionPerformance,
        double accuracyValue,
        double engagementValue,
        double confidenceValue,
        double completionFraction,
        AdaptationState state,
        List<String> strengths,
        List<String> improvementAreas,
        List<AdaptationRecommendation> recommendations) {

    public AdaptationProfile {
        Objects.requireNonNull(state, "state");
        overallSessionPerformance = clamp(overallSessionPerformance);
        accuracyValue = clamp(accuracyValue);
        engagementValue = clamp(engagementValue);
        confidenceValue = clamp(confidenceValue);
        completionFraction = clamp(completionFraction);
        strengths = strengths == null ? List.of() : List.copyOf(strengths);
        improvementAreas = improvementAreas == null ? List.of() : List.copyOf(improvementAreas);
        recommendations = recommendations == null ? List.of() : List.copyOf(recommendations);
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
