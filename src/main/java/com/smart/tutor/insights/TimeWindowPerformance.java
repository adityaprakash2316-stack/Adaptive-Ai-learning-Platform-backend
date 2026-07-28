package com.smart.tutor.insights;

import java.util.Objects;

/**
 * Time-based Performance Analysis (Learning Insights Engine).
 *
 * <p>Average mastery/engagement/accuracy across all {@code AnalyticsHistory} snapshots recorded
 * for a student within a rolling window (e.g. "last 7 days"). {@code sampleSize} is the number of
 * snapshots that fell in the window, so a caller can tell "0.0 average because it's genuinely
 * zero" apart from "0.0 average because there was no data in this window".
 */
public record TimeWindowPerformance(String windowLabel, int windowDays, int sampleSize,
                                     double averageMastery, double averageEngagement, double averageAccuracy) {

    public TimeWindowPerformance {
        Objects.requireNonNull(windowLabel, "windowLabel");
        if (windowDays <= 0) {
            throw new IllegalArgumentException("windowDays must be > 0");
        }
    }
}
