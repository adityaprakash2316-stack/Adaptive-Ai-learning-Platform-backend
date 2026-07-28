package com.smart.tutor.adaptive;

import java.util.Map;

/**
 * Tutor Statistics (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Durable aggregates over every {@code TutorHistory} row ever written -- survives a restart,
 * unlike {@link TutorMetrics}'s live counters. Mirrors {@code ExecutionStatistics}'s shape: total
 * sessions, average completion, and a distribution -- here keyed by final status ({@code
 * "COMPLETED"} / {@code "CANCELLED"}) rather than by validity, since this package's terminal
 * states come from {@link TutorStatus} rather than a boolean validation outcome. Includes {@link
 * #empty()}, the zero-value used when no session has ever ended yet, mirroring {@code
 * ExecutionStatistics#empty()}.
 */
public record TutorStatistics(
        long totalSessions,
        double averageCompletionPercentage,
        Map<String, Long> statusDistribution) {

    public static TutorStatistics empty() {
        return new TutorStatistics(0, 0.0, Map.of());
    }
}
