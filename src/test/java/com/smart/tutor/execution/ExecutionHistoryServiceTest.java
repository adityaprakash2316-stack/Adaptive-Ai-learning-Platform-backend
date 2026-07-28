package com.smart.tutor.execution;

import com.smart.tutor.model.ExecutionHistory;
import com.smart.tutor.repository.ExecutionHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ExecutionHistoryService}.
 *
 * <p>Verifies {@link ExecutionHistoryService#record} maps every {@link ExecutionPlan} field
 * onto {@link ExecutionHistory} correctly, that {@link ExecutionHistoryService#statistics()}
 * treats {@code null} repository averages as {@code 0.0} rather than propagating a {@code
 * NullPointerException}, and that an empty repository yields {@link ExecutionStatistics#empty()},
 * mirroring {@code PlanningHistoryServiceTest} in Chapter 9E.
 */
@ExtendWith(MockitoExtension.class)
class ExecutionHistoryServiceTest {

    @Mock
    private ExecutionHistoryRepository repository;

    private ExecutionHistoryService service;

    @BeforeEach
    void setUp() {
        service = new ExecutionHistoryService(repository);
    }

    private ExecutionPlan samplePlan() {
        List<ExecutionStep> steps = List.of(
                new ExecutionStep(1, ExecutionAction.INTRODUCTION, ExecutionStage.OPENING, "desc", "obj", "outcome",
                        3, List.of(), ExecutionStep.Priority.MEDIUM),
                new ExecutionStep(2, ExecutionAction.SESSION_COMPLETION, ExecutionStage.CLOSING, "desc", "obj", "outcome",
                        2, List.of(1), ExecutionStep.Priority.CRITICAL));
        List<ExecutionCheckpoint> checkpoints = List.of();
        return new ExecutionPlan(
                "exec-1", "plan-1", 10L, 20L, steps, checkpoints,
                new ExecutionConfidence(0.9, 0.85, 0.4), ExecutionSummary.of("headline", List.of()),
                ExecutionExplanation.of(List.of()), new ExecutionValidation(true, List.of(), 2),
                5, LocalDateTime.of(2026, 7, 1, 9, 0));
    }

    @Test
    void recordMapsPlanFieldsOntoHistoryEntity() {
        when(repository.save(any(ExecutionHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ExecutionHistory history = service.record(samplePlan());

        assertThat(history.getExecutionPlanId()).isEqualTo("exec-1");
        assertThat(history.getBlueprintId()).isEqualTo("plan-1");
        assertThat(history.getStudentId()).isEqualTo(10L);
        assertThat(history.getSessionId()).isEqualTo(20L);
        assertThat(history.getStepCount()).isEqualTo(2);
        assertThat(history.getCheckpointCount()).isZero();
        assertThat(history.isValid()).isTrue();
        assertThat(history.getConfidenceOverall()).isEqualTo(0.9);
        assertThat(history.getStageCoverage()).isEqualTo(0.4);
        assertThat(history.getEstimatedSessionDurationMinutes()).isEqualTo(5);
        assertThat(history.getHeadline()).isEqualTo("headline");
        assertThat(history.getGeneratedAt()).isEqualTo(LocalDateTime.of(2026, 7, 1, 9, 0));

        ArgumentCaptor<ExecutionHistory> captor = ArgumentCaptor.forClass(ExecutionHistory.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(history);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(new ExecutionHistory()));

        assertThat(service.forStudent(10L)).hasSize(1);
    }

    @Test
    void recentDelegatesToRepository() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new ExecutionHistory()));

        assertThat(service.recent()).hasSize(1);
    }

    @Test
    void statisticsReturnsEmptyWhenNoHistoryStored() {
        when(repository.count()).thenReturn(0L);

        ExecutionStatistics statistics = service.statistics();

        assertThat(statistics).isEqualTo(ExecutionStatistics.empty());
    }

    @Test
    void statisticsTreatsNullAveragesAsZero() {
        when(repository.count()).thenReturn(5L);
        when(repository.averageConfidenceOverall()).thenReturn(null);
        when(repository.averageStageCoverage()).thenReturn(null);
        when(repository.countByValid(true)).thenReturn(3L);
        when(repository.countByValid(false)).thenReturn(2L);

        ExecutionStatistics statistics = service.statistics();

        assertThat(statistics.averageConfidenceOverall()).isEqualTo(0.0);
        assertThat(statistics.averageStageCoverage()).isEqualTo(0.0);
    }

    @Test
    void statisticsBuildsValidationDistribution() {
        when(repository.count()).thenReturn(5L);
        when(repository.averageConfidenceOverall()).thenReturn(0.8);
        when(repository.averageStageCoverage()).thenReturn(0.9);
        when(repository.countByValid(true)).thenReturn(4L);
        when(repository.countByValid(false)).thenReturn(1L);

        ExecutionStatistics statistics = service.statistics();

        assertThat(statistics.totalPlans()).isEqualTo(5L);
        assertThat(statistics.averageConfidenceOverall()).isEqualTo(0.8);
        assertThat(statistics.averageStageCoverage()).isEqualTo(0.9);
        assertThat(statistics.validationDistribution())
                .containsEntry("VALID", 4L)
                .containsEntry("INVALID", 1L);
    }
}
