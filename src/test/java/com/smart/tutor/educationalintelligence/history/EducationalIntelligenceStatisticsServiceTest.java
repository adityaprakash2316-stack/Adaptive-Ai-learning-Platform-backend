package com.smart.tutor.educationalintelligence.history;

import com.smart.tutor.educationalintelligence.repository.EducationalIntelligenceHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EducationalIntelligenceStatisticsServiceTest {

    @Mock
    private EducationalIntelligenceHistoryRepository repository;

    @Test
    void returnsEmptyStatisticsWhenNoHistoryExists() {
        when(repository.count()).thenReturn(0L);
        EducationalIntelligenceStatisticsService service = new EducationalIntelligenceStatisticsService(repository);

        EducationalIntelligenceStatistics stats = service.compute();

        assertThat(stats).isEqualTo(EducationalIntelligenceStatistics.empty());
    }

    @Test
    void computesAggregatesFromRepositoryQueries() {
        when(repository.count()).thenReturn(2L);
        when(repository.averageEducationalScoreValue()).thenReturn(0.55);
        when(repository.averageConfidenceCompletenessRatio()).thenReturn(0.7);
        when(repository.educationalScoreBandDistributionRaw())
                .thenReturn(List.of(new Object[] {"HIGH", 1L}, new Object[] {"LOW", 1L}));
        when(repository.learningReadinessDistributionRaw())
                .thenReturn(List.<Object[]>of(new Object[] {"READY", 2L}));

        EducationalIntelligenceStatisticsService service = new EducationalIntelligenceStatisticsService(repository);

        EducationalIntelligenceStatistics stats = service.compute();

        assertThat(stats.totalProfilesBuilt()).isEqualTo(2);
        assertThat(stats.averageEducationalScoreValue()).isEqualTo(0.55);
        assertThat(stats.averageConfidenceCompletenessRatio()).isEqualTo(0.7);
        assertThat(stats.educationalScoreBandDistribution()).containsEntry("HIGH", 1L).containsEntry("LOW", 1L);
        assertThat(stats.learningReadinessDistribution()).containsEntry("READY", 2L);
    }
}
