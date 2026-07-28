package com.smart.tutor.lesson;

import java.util.Map;

/**
 * Lesson Statistics (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Durable aggregates over every {@code LessonHistory} row ever written -- survives a restart,
 * unlike {@link LessonMetrics}'s live counters. Mirrors {@code ConversationStatistics}'s shape
 * from Chapter 10B: total count, an average, and a distribution -- here keyed by {@link
 * LessonContent.LessonType} name rather than by conversation phase, since this package's terminal
 * signal is "which lesson type was delivered", not "has this conversation been closed". Includes
 * {@link #empty()}, the zero-value used when no lesson has been delivered yet, mirroring {@code
 * ConversationStatistics#empty()}.
 */
public record LessonStatistics(
        long totalLessons,
        double averageDeliveryCount,
        Map<String, Long> lessonTypeDistribution) {

    public static LessonStatistics empty() {
        return new LessonStatistics(0, 0.0, Map.of());
    }
}
