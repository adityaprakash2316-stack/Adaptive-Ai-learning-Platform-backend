package com.smart.tutor.feedback;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link FeedbackMetricsService} (Chapter 10E -- Feedback &amp; Reflection Engine,
 * "Metrics Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies the facade delegates {@link FeedbackMetricsService#metrics()} to {@link
 * FeedbackMetrics#snapshot()} and {@link FeedbackMetricsService#statistics()} to {@link
 * FeedbackHistoryService#statistics()}, without recomputing either itself and without the two
 * methods touching each other's collaborator -- mirroring {@code ExecutionMetricsServiceTest} in
 * Chapter 9F and {@code PlanningMetricsServiceTest} in Chapter 9E.
 */
@ExtendWith(MockitoExtension.class)
class FeedbackMetricsServiceTest {

    @Mock
    private FeedbackMetrics metrics;

    @Mock
    private FeedbackHistoryService historyService;

    private FeedbackMetricsService service;

    @BeforeEach
    void setUp() {
        service = new FeedbackMetricsService(metrics, historyService);
    }

    @Test
    void metricsDelegatesToFeedbackMetricsSnapshot() {
        FeedbackMetrics.FeedbackMetricsSnapshot snapshot = new FeedbackMetrics.FeedbackMetricsSnapshot(
                10, 4, 2, 1, 1, 1, 1, 1, 0.75, 0.6, 0.8);
        when(metrics.snapshot()).thenReturn(snapshot);

        assertThat(service.metrics()).isSameAs(snapshot);
        verifyNoInteractions(historyService);
    }

    @Test
    void statisticsDelegatesToHistoryServiceStatistics() {
        FeedbackStatistics statistics = new FeedbackStatistics(10, 0.75, 0.6,
                Map.of("CORRECT_ANSWER_FEEDBACK", 6L, "INCORRECT_ANSWER_FEEDBACK", 4L));
        when(historyService.statistics()).thenReturn(statistics);

        assertThat(service.statistics()).isSameAs(statistics);
        verifyNoInteractions(metrics);
    }
}
