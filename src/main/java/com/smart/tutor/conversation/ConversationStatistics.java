package com.smart.tutor.conversation;

import java.util.Map;

/**
 * Conversation Statistics (Chapter 10B -- Conversation Engine).
 *
 * <p>Durable aggregates over every {@code ConversationHistory} row ever written -- survives a
 * restart, unlike {@link ConversationMetrics}'s live counters. Mirrors {@code TutorStatistics}'s
 * shape from Chapter 10A: total count, an average, and a distribution -- here keyed by {@link
 * ConversationState.ConversationPhase} name rather than by tutoring outcome, since this package's
 * terminal signal is "has this conversation been closed", not "did this session complete".
 * Includes {@link #empty()}, the zero-value used when no conversation has produced a message yet,
 * mirroring {@code TutorStatistics#empty()}.
 */
public record ConversationStatistics(
        long totalConversations,
        double averageTurnCount,
        Map<String, Long> phaseDistribution) {

    public static ConversationStatistics empty() {
        return new ConversationStatistics(0, 0.0, Map.of());
    }
}
