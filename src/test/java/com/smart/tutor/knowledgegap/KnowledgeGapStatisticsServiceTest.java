package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KnowledgeGapStatisticsServiceTest {

    @Mock
    private KnowledgeGapHistoryRepository repository;

    private KnowledgeGapStatisticsService service;

    @BeforeEach
    void setUp() {
        service = new KnowledgeGapStatisticsService(repository);
    }

    @Test
    void computeReturnsEmptyStatisticsWhenNoHistory() {
        when(repository.count()).thenReturn(0L);

        KnowledgeGapStatistics statistics = service.compute();

        assertThat(statistics).isEqualTo(KnowledgeGapStatistics.empty());
    }

    @Test
    void computeAggregatesAveragesAndDistribution() {
        when(repository.count()).thenReturn(5L);
        when(repository.averageSeverityValue()).thenReturn(0.5);
        when(repository.averageConfidenceValue()).thenReturn(0.6);
        when(repository.severityDistributionRaw())
                .thenReturn(List.of(new Object[] {"MEDIUM", 3L}, new Object[] {"HIGH", 2L}));

        KnowledgeGapStatistics statistics = service.compute();

        assertThat(statistics.totalReportsGenerated()).isEqualTo(5);
        assertThat(statistics.averageSeverityValue()).isEqualTo(0.5);
        assertThat(statistics.averageConfidenceValue()).isEqualTo(0.6);
        assertThat(statistics.severityDistribution()).containsEntry("MEDIUM", 3L).containsEntry("HIGH", 2L);
    }

    @Test
    void computeTreatsNullAveragesAsZero() {
        when(repository.count()).thenReturn(3L);
        when(repository.averageSeverityValue()).thenReturn(null);
        when(repository.averageConfidenceValue()).thenReturn(null);
        when(repository.severityDistributionRaw()).thenReturn(List.of());

        KnowledgeGapStatistics statistics = service.compute();

        assertThat(statistics.averageSeverityValue()).isZero();
        assertThat(statistics.averageConfidenceValue()).isZero();
    }
}
