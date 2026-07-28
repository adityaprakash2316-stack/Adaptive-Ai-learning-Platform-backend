package com.smart.tutor.difficulty;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DifficultyStatisticsServiceTest {

    @Mock
    private DifficultyHistoryRepository repository;

    private DifficultyStatisticsService service;

    @BeforeEach
    void setUp() {
        service = new DifficultyStatisticsService(repository);
    }

    @Test
    void computeReturnsEmptyStatisticsWhenNoHistory() {
        when(repository.count()).thenReturn(0L);

        DifficultyStatistics statistics = service.compute();

        assertThat(statistics).isEqualTo(DifficultyStatistics.empty());
    }

    @Test
    void computeAggregatesAveragesAndDistributions() {
        when(repository.count()).thenReturn(5L);
        when(repository.averageChallengeScoreValue()).thenReturn(0.5);
        when(repository.averageConfidenceValue()).thenReturn(0.6);
        when(repository.difficultyDistributionRaw())
                .thenReturn(List.of(new Object[] {"MODERATE", 3L}, new Object[] {"CHALLENGING", 2L}));
        when(repository.challengeScoreDistributionRaw())
                .thenReturn(List.of(new Object[] {"MEDIUM", 3L}, new Object[] {"HIGH", 2L}));

        DifficultyStatistics statistics = service.compute();

        assertThat(statistics.totalProfilesGenerated()).isEqualTo(5);
        assertThat(statistics.averageChallengeScoreValue()).isEqualTo(0.5);
        assertThat(statistics.averageConfidenceValue()).isEqualTo(0.6);
        assertThat(statistics.difficultyDistribution()).containsEntry("MODERATE", 3L).containsEntry("CHALLENGING",
                2L);
        assertThat(statistics.challengeScoreDistribution()).containsEntry("MEDIUM", 3L).containsEntry("HIGH", 2L);
    }

    @Test
    void computeTreatsNullAveragesAsZero() {
        when(repository.count()).thenReturn(3L);
        when(repository.averageChallengeScoreValue()).thenReturn(null);
        when(repository.averageConfidenceValue()).thenReturn(null);
        when(repository.difficultyDistributionRaw()).thenReturn(List.of());
        when(repository.challengeScoreDistributionRaw()).thenReturn(List.of());

        DifficultyStatistics statistics = service.compute();

        assertThat(statistics.averageChallengeScoreValue()).isZero();
        assertThat(statistics.averageConfidenceValue()).isZero();
    }
}
