package com.smart.tutor.conversation;

import org.springframework.stereotype.Service;

/**
 * Conversation Metrics Service (Chapter 10B -- Conversation Engine).
 *
 * <p>Facade over {@link ConversationMetrics} (live) and {@link ConversationHistoryService}
 * (durable), mirroring {@code TutorMetricsService}'s role from Chapter 10A: {@link #metrics()}
 * answers "what's happened since this process started", {@link #statistics()} answers "what's
 * true across every conversation turn ever recorded". Delegates {@link #statistics()} to {@link
 * ConversationHistoryService} rather than re-querying {@code ConversationHistoryRepository}
 * directly, so the aggregate logic lives in exactly one place. Backs {@code GET
 * /api/v1/conversation/metrics} and {@code GET /api/v1/conversation/statistics}.
 */
@Service
public class ConversationMetricsService {

    private final ConversationMetrics metrics;
    private final ConversationHistoryService historyService;

    public ConversationMetricsService(ConversationMetrics metrics, ConversationHistoryService historyService) {
        this.metrics = metrics;
        this.historyService = historyService;
    }

    public ConversationMetrics.ConversationMetricsSnapshot metrics() {
        return metrics.snapshot();
    }

    public ConversationStatistics statistics() {
        return historyService.statistics();
    }
}
