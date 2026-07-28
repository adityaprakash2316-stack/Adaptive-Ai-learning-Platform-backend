package com.smart.tutor.recommendation;

import com.smart.tutor.repository.RecommendationHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationStatisticsServiceTest {

    @Mock
    private RecommendationHistoryRepository repository;

    private RecommendationStatisticsService service;

    @BeforeEach
    void setUp() {
        service = new RecommendationStatisticsService(repository);
    }

    @Test
    void computeReturnsEmptyStatisticsWhenNoHistoryExists() {
        when(repository.count()).thenReturn(0L);

        RecommendationStatistics statistics = service.compute();

        assertThat(statistics).isEqualTo(RecommendationStatistics.empty());
    }

    @Test
    void computeAggregatesAverageAndPriorityDistributionWhenHistoryExists() {
        when(repository.count()).thenReturn(10L);
        when(repository.averageScoreValue()).thenReturn(0.6);
        when(repository.averageConfidenceValue()).thenReturn(0.65);
        when(repository.priorityDistributionRaw()).thenReturn(
                List.of(new Object[]{"HIGH", 4L}, new Object[]{"MEDIUM", 6L}));

        RecommendationStatistics statistics = service.compute();

        assertThat(statistics.totalRecommendationsGenerated()).isEqualTo(10);
        assertThat(statistics.averageScoreValue()).isEqualTo(0.6);
        assertThat(statistics.averageConfidenceValue()).isEqualTo(0.65);
        assertThat(statistics.priorityDistribution()).containsEntry("HIGH", 4L).containsEntry("MEDIUM", 6L);
    }

    @Test
    void computeTreatsNullAveragesAsZero() {
        when(repository.count()).thenReturn(5L);
        when(repository.averageScoreValue()).thenReturn(null);
        when(repository.averageConfidenceValue()).thenReturn(null);
        when(repository.priorityDistributionRaw()).thenReturn(List.of());

        RecommendationStatistics statistics = service.compute();

        assertThat(statistics.averageScoreValue()).isZero();
        assertThat(statistics.averageConfidenceValue()).isZero();
    }
}
