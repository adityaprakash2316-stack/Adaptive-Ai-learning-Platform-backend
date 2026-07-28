package com.smart.tutor.analytics;

import com.smart.tutor.repository.AnalyticsHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsStatisticsServiceTest {

    @Mock
    private AnalyticsHistoryRepository repository;

    private AnalyticsStatisticsService service;

    @BeforeEach
    void setUp() {
        service = new AnalyticsStatisticsService(repository);
    }

    @Test
    void computeReturnsEmptyStatisticsWhenNoHistoryExists() {
        when(repository.count()).thenReturn(0L);

        AnalyticsStatistics statistics = service.compute();

        assertThat(statistics).isEqualTo(AnalyticsStatistics.empty());
    }

    @Test
    void computeAggregatesAveragesAndMasteryBandDistributionWhenHistoryExists() {
        when(repository.count()).thenReturn(10L);
        when(repository.averageMasteryScore()).thenReturn(0.7);
        when(repository.averageEngagementScore()).thenReturn(0.6);
        when(repository.averageAccuracyScore()).thenReturn(0.8);
        when(repository.averageLearningVelocity()).thenReturn(0.5);
        when(repository.masteryBandDistributionRaw()).thenReturn(
                List.of(new Object[]{"HIGH", 6L}, new Object[]{"MEDIUM", 4L}));

        AnalyticsStatistics statistics = service.compute();

        assertThat(statistics.totalReportsGenerated()).isEqualTo(10);
        assertThat(statistics.averageMasteryScore()).isEqualTo(0.7);
        assertThat(statistics.averageEngagementScore()).isEqualTo(0.6);
        assertThat(statistics.averageAccuracyScore()).isEqualTo(0.8);
        assertThat(statistics.averageLearningVelocity()).isEqualTo(0.5);
        assertThat(statistics.masteryBandDistribution()).containsEntry("HIGH", 6L).containsEntry("MEDIUM", 4L);
    }

    @Test
    void computeTreatsNullAverageQueriesAsZero() {
        when(repository.count()).thenReturn(5L);
        when(repository.averageMasteryScore()).thenReturn(null);
        when(repository.averageEngagementScore()).thenReturn(null);
        when(repository.averageAccuracyScore()).thenReturn(null);
        when(repository.averageLearningVelocity()).thenReturn(null);
        when(repository.masteryBandDistributionRaw()).thenReturn(List.of());

        AnalyticsStatistics statistics = service.compute();

        assertThat(statistics.averageMasteryScore()).isZero();
        assertThat(statistics.averageEngagementScore()).isZero();
        assertThat(statistics.averageAccuracyScore()).isZero();
        assertThat(statistics.averageLearningVelocity()).isZero();
    }
}
