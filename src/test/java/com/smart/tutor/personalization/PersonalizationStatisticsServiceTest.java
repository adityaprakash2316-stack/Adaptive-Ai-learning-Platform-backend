package com.smart.tutor.personalization;

import com.smart.tutor.repository.PersonalizationHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonalizationStatisticsServiceTest {

    @Mock
    private PersonalizationHistoryRepository repository;

    private PersonalizationStatisticsService service;

    @BeforeEach
    void setUp() {
        service = new PersonalizationStatisticsService(repository);
    }

    @Test
    void computeReturnsEmptyStatisticsWhenNoHistoryExists() {
        when(repository.count()).thenReturn(0L);

        PersonalizationStatistics statistics = service.compute();

        assertThat(statistics).isEqualTo(PersonalizationStatistics.empty());
    }

    @Test
    void computeAggregatesAverageAndDistributionsWhenHistoryExists() {
        when(repository.count()).thenReturn(10L);
        when(repository.averageConfidenceValue()).thenReturn(0.65);
        when(repository.learningStyleDistributionRaw()).thenReturn(
                List.of(new Object[]{"VISUAL", 6L}, new Object[]{"TEXTUAL", 4L}));
        when(repository.preferredPaceDistributionRaw()).thenReturn(
                List.of(new Object[]{"MODERATE", 7L}, new Object[]{"FAST", 3L}));

        PersonalizationStatistics statistics = service.compute();

        assertThat(statistics.totalProfilesGenerated()).isEqualTo(10);
        assertThat(statistics.averageConfidenceValue()).isEqualTo(0.65);
        assertThat(statistics.learningStyleDistribution()).containsEntry("VISUAL", 6L).containsEntry("TEXTUAL", 4L);
        assertThat(statistics.preferredPaceDistribution()).containsEntry("MODERATE", 7L).containsEntry("FAST", 3L);
    }

    @Test
    void computeTreatsNullAverageAsZero() {
        when(repository.count()).thenReturn(5L);
        when(repository.averageConfidenceValue()).thenReturn(null);
        when(repository.learningStyleDistributionRaw()).thenReturn(List.of());
        when(repository.preferredPaceDistributionRaw()).thenReturn(List.of());

        PersonalizationStatistics statistics = service.compute();

        assertThat(statistics.averageConfidenceValue()).isZero();
    }
}
