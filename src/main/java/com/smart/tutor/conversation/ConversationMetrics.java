package com.smart.tutor.conversation;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

/**
 * Conversation Metrics (Chapter 10B -- Conversation Engine).
 *
 * <p>Live, in-process counters -- reset on restart, distinct from the durable {@link
 * ConversationStatistics} {@link ConversationHistoryService} computes from stored rows. Mirrors
 * {@code TutorMetrics}'s role exactly from Chapter 10A. Thread-safe via {@link LongAdder}/{@link
 * DoubleAdder}, since conversations across many students run concurrently. Backs {@code GET
 * /api/v1/conversation/metrics}.
 */
@Component
public class ConversationMetrics {

    private final LongAdder totalConversationsStarted = new LongAdder();
    private final LongAdder totalMessagesGenerated = new LongAdder();
    private final LongAdder totalConversationsCompleted = new LongAdder();
    private final DoubleAdder completedTurnCountSum = new DoubleAdder();

    public void recordConversationStarted() {
        totalConversationsStarted.increment();
    }

    public void recordMessageGenerated() {
        totalMessagesGenerated.increment();
    }

    public void recordConversationCompleted(int turnCount) {
        totalConversationsCompleted.increment();
        completedTurnCountSum.add(turnCount);
    }

    public ConversationMetricsSnapshot snapshot() {
        long completed = totalConversationsCompleted.sum();
        double averageTurns = completed == 0 ? 0.0 : completedTurnCountSum.sum() / completed;
        return new ConversationMetricsSnapshot(
                totalConversationsStarted.sum(),
                totalMessagesGenerated.sum(),
                completed,
                averageTurns);
    }

    public record ConversationMetricsSnapshot(
            long totalConversationsStarted,
            long totalMessagesGenerated,
            long totalConversationsCompleted,
            double averageTurnsPerCompletedConversation) {
    }
}
