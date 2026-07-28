package com.smart.tutor.conversation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ConversationMetricsService}.
 *
 * <p>Verifies this facade delegates {@link ConversationMetricsService#metrics()} to {@link
 * ConversationMetrics} (live) and {@link ConversationMetricsService#statistics()} to {@link
 * ConversationHistoryService} (durable) without any logic of its own -- mirroring {@code
 * TutorMetricsServiceTest}'s coverage style from Chapter 10A.
 */
@ExtendWith(MockitoExtension.class)
class ConversationMetricsServiceTest {

    @Mock
    private ConversationMetrics metrics;

    @Mock
    private ConversationHistoryService historyService;

    private ConversationMetricsService service;

    @BeforeEach
    void setUp() {
        service = new ConversationMetricsService(metrics, historyService);
    }

    @Test
    void metricsDelegatesToConversationMetricsSnapshot() {
        ConversationMetrics.ConversationMetricsSnapshot snapshot =
                new ConversationMetrics.ConversationMetricsSnapshot(3, 10, 1, 4.0);
        when(metrics.snapshot()).thenReturn(snapshot);

        assertThat(service.metrics()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToHistoryService() {
        ConversationStatistics statistics = new ConversationStatistics(1, 4.0, Map.of("ACTIVE", 1L));
        when(historyService.statistics()).thenReturn(statistics);

        assertThat(service.statistics()).isSameAs(statistics);
    }
}
