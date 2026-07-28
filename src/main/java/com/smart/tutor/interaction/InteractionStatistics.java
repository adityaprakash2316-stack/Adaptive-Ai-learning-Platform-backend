package com.smart.tutor.interaction;

import java.util.Map;

/**
 * Interaction Statistics (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Durable aggregates over every {@code InteractionHistory} row ever written -- survives a
 * restart, unlike {@link InteractionMetrics}'s live counters. Mirrors {@code
 * LessonStatistics}'s shape from Chapter 10C: total count, an average, and a distribution -- here
 * keyed by {@link InteractionEvaluation.CorrectnessLevel} name rather than by lesson type, since
 * this package's terminal signal is "how did each interaction track's latest response come out",
 * not "which lesson type was delivered last". Includes {@link #empty()}, the zero-value used when
 * no interaction has been evaluated yet, mirroring {@code LessonStatistics#empty()}.
 */
public record InteractionStatistics(
        long totalInteractionTracks,
        double averageInteractionScore,
        Map<String, Long> correctnessDistribution) {

    public static InteractionStatistics empty() {
        return new InteractionStatistics(0, 0.0, Map.of());
    }
}
