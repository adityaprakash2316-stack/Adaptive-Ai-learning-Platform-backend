package com.smart.tutor.planning;

import com.smart.tutor.model.PlanningHistory;
import com.smart.tutor.repository.PlanningHistoryRepository;
import com.smart.tutor.strategy.StrategyType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link PlanningHistoryService}.
 *
 * <p>Verifies {@link PlanningHistoryService#record} maps every {@link PlanningBlueprint} field
 * onto {@link PlanningHistory} correctly, that {@link PlanningHistoryService#statistics()}
 * treats {@code null} repository averages as {@code 0.0} rather than propagating a {@code
 * NullPointerException}, and that an empty repository yields {@link PlanningStatistics#empty()}.
 */
@ExtendWith(MockitoExtension.class)
class PlanningHistoryServiceTest {

    @Mock
    private PlanningHistoryRepository repository;

    private PlanningHistoryService service;

    @BeforeEach
    void setUp() {
        service = new PlanningHistoryService(repository);
    }

    private PlanningBlueprint sampleBlueprint() {
        PlanningSequence flow = new PlanningSequence(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Introduce Concept", "desc"),
                new PlanningStep(2, PlanningStep.StageType.PRACTICE, "Practice", "desc"),
                new PlanningStep(3, PlanningStep.StageType.ASSESSMENT, "Assessment", "desc")));
        return new PlanningBlueprint(
                "plan-1", 10L, 20L, "strategy-1", StrategyType.VISUAL_LEARNING,
                new PlanningConfidence(0.85, 0.9, 1.0), flow, PlanningProfile.DifficultyProgression.GENTLE,
                2, 3, null, PlanningSummary.of("headline", List.of()),
                PlanningExplanation.of(List.of()), LocalDateTime.of(2026, 7, 1, 9, 0));
    }

    @Test
    void recordMapsBlueprintFieldsOntoHistoryEntity() {
        when(repository.save(any(PlanningHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PlanningHistory history = service.record(sampleBlueprint());

        assertThat(history.getBlueprintId()).isEqualTo("plan-1");
        assertThat(history.getStrategyId()).isEqualTo("strategy-1");
        assertThat(history.getStudentId()).isEqualTo(10L);
        assertThat(history.getSessionId()).isEqualTo(20L);
        assertThat(history.getSelectedStrategy()).isEqualTo("VISUAL_LEARNING");
        assertThat(history.getDifficultyProgression()).isEqualTo("GENTLE");
        assertThat(history.getStageCount()).isEqualTo(3);
        assertThat(history.getPracticePosition()).isEqualTo(2);
        assertThat(history.getAssessmentPosition()).isEqualTo(3);
        assertThat(history.getRevisionPosition()).isNull();
        assertThat(history.getHeadline()).isEqualTo("headline");
        assertThat(history.getConfidenceOverall()).isEqualTo(0.85);
        assertThat(history.getSequenceCompleteness()).isEqualTo(1.0);
        assertThat(history.getPlannedAt()).isEqualTo(LocalDateTime.of(2026, 7, 1, 9, 0));

        ArgumentCaptor<PlanningHistory> captor = ArgumentCaptor.forClass(PlanningHistory.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(history);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(new PlanningHistory()));

        List<PlanningHistory> result = service.forStudent(10L);

        assertThat(result).hasSize(1);
    }

    @Test
    void recentDelegatesToRepository() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new PlanningHistory()));

        assertThat(service.recent()).hasSize(1);
    }

    @Test
    void statisticsReturnsEmptyWhenNoHistoryStored() {
        when(repository.count()).thenReturn(0L);

        PlanningStatistics statistics = service.statistics();

        assertThat(statistics).isEqualTo(PlanningStatistics.empty());
    }

    @Test
    void statisticsTreatsNullAveragesAsZero() {
        when(repository.count()).thenReturn(5L);
        when(repository.averageConfidenceOverall()).thenReturn(null);
        when(repository.averageSequenceCompleteness()).thenReturn(null);
        when(repository.selectedStrategyDistributionRaw()).thenReturn(List.of());

        PlanningStatistics statistics = service.statistics();

        assertThat(statistics.averageConfidenceOverall()).isEqualTo(0.0);
        assertThat(statistics.averageSequenceCompleteness()).isEqualTo(0.0);
    }

    @Test
    void statisticsBuildsDistributionFromRawRows() {
        when(repository.count()).thenReturn(2L);
        when(repository.averageConfidenceOverall()).thenReturn(0.75);
        when(repository.averageSequenceCompleteness()).thenReturn(1.0);
        when(repository.selectedStrategyDistributionRaw())
                .thenReturn(List.<Object[]>of(new Object[]{"VISUAL_LEARNING", 2L}));

        PlanningStatistics statistics = service.statistics();

        assertThat(statistics.totalPlans()).isEqualTo(2L);
        assertThat(statistics.averageConfidenceOverall()).isEqualTo(0.75);
        assertThat(statistics.selectedStrategyDistribution()).isEqualTo(Map.of("VISUAL_LEARNING", 2L));
    }
}
