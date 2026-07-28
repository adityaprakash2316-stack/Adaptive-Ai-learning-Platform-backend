package com.smart.tutor.lesson;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link LessonMetricsService} (Chapter 10C -- Lesson Delivery Engine, "Metrics
 * Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies this facade delegates {@link LessonMetricsService#metrics()} to {@link
 * LessonMetrics} (live) and {@link LessonMetricsService#statistics()} to {@link
 * LessonHistoryService} (durable) without any logic of its own -- mirroring {@code
 * ConversationMetricsServiceTest}'s coverage style from Chapter 10B.
 */
@ExtendWith(MockitoExtension.class)
class LessonMetricsServiceTest {

    @Mock
    private LessonMetrics metrics;

    @Mock
    private LessonHistoryService historyService;

    private LessonMetricsService service;

    @BeforeEach
    void setUp() {
        service = new LessonMetricsService(metrics, historyService);
    }

    @Test
    void metricsDelegatesToLessonMetricsSnapshot() {
        LessonMetrics.LessonMetricsSnapshot snapshot =
                new LessonMetrics.LessonMetricsSnapshot(3, 10, 1, 4.0);
        when(metrics.snapshot()).thenReturn(snapshot);

        assertThat(service.metrics()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToHistoryService() {
        LessonStatistics statistics = new LessonStatistics(1, 4.0, Map.of("WORKED_EXAMPLE", 1L));
        when(historyService.statistics()).thenReturn(statistics);

        assertThat(service.statistics()).isSameAs(statistics);
    }
}
