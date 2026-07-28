package com.smart.tutor.analytics;

import java.util.Objects;

public record LearningStatistics(String metricName, double value, LearningAnalyticsScore.Band band,
                                  LearningAnalyticsTrend.Direction trendDirection, int sampleSize) {

    public LearningStatistics {
        Objects.requireNonNull(metricName, "metricName");
        Objects.requireNonNull(band, "band");
        Objects.requireNonNull(trendDirection, "trendDirection");
        value = Math.max(0.0, Math.min(1.0, value));
        if (sampleSize < 0) {
            throw new IllegalArgumentException("sampleSize must be >= 0, got " + sampleSize);
        }
    }

    public static LearningStatistics of(String metricName, LearningAnalyticsScore score,
                                         LearningAnalyticsTrend trend, int sampleSize) {
        Objects.requireNonNull(score, "score");
        Objects.requireNonNull(trend, "trend");
        return new LearningStatistics(metricName, score.value(), score.band(), trend.direction(), sampleSize);
    }
}
