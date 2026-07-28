package com.smart.tutor.strategy;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile;
import com.smart.tutor.model.StrategyHistory;
import com.smart.tutor.repository.StrategyHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Strategy History Service tests (Chapter 9D).
 *
 * Mocks {@link StrategyHistoryRepository} throughout -- this class's
 * own logic (mapping a StrategyResult onto a StrategyHistory row, and
 * turning raw repository aggregates into a {@link StrategyStatistics})
 * is what's under test, mirroring {@code
 * LearningDiagnosisHistoryServiceTest}'s own shape.
 */
class StrategyHistoryServiceTest {

    private StrategyHistoryRepository repository;
    private StrategyHistoryService service;

    @BeforeEach
    void setUp() {
        repository = mock(StrategyHistoryRepository.class);
        when(repository.save(any(StrategyHistory.class))).thenAnswer(inv -> inv.getArgument(0));
        service = new StrategyHistoryService(repository);
    }

    private StrategyContext sampleContext() {
        return new StrategyContext("diagnosis-1", 1L, 2L, "reasoning-1",
                LearningDiagnosisProfile.LearningStyle.VISUAL,
                LearningDiagnosisProfile.KnowledgeReadinessLevel.MEDIUM,
                LearningDiagnosisProfile.LearningFoundation.MODERATE,
                LearningDiagnosisProfile.RetentionStatus.AVERAGE,
                LearningDiagnosisProfile.ReasoningAbility.AVERAGE,
                LearningDiagnosisProfile.ConfidenceLevel.MEDIUM,
                LearningDiagnosisProfile.MotivationLevel.MEDIUM,
                LearningDiagnosisProfile.LearningMomentumLevel.STABLE,
                LearningDiagnosisProfile.LearningStabilityLevel.MODERATE,
                LearningDiagnosisProfile.CognitiveLoadLevel.MEDIUM,
                0.8, true, 0.7, LocalDateTime.now());
    }

    private StrategyResult sampleResult() {
        StrategyFactory factory = new StrategyFactory();
        StrategyContext context = sampleContext();
        StrategyEvaluation evaluation = new StrategyEvaluation(StrategyType.VISUAL_LEARNING,
                new StrategyScore(0.9, 0.9, 0.5, 0.5), "visual rationale");
        StrategyRanking ranking = new StrategyRanking(List.of(evaluation));
        return factory.build(context, ranking);
    }

    @Test
    void recordMapsResultFieldsOntoHistoryRowAndSaves() {
        StrategyResult result = sampleResult();

        StrategyHistory history = service.record(result);

        assertEquals(result.strategyId(), history.getStrategyId());
        assertEquals(result.diagnosisId(), history.getDiagnosisId());
        assertEquals(1L, history.getStudentId());
        assertEquals(2L, history.getSessionId());
        assertEquals(result.selectedStrategy().name(), history.getSelectedStrategy());
        assertEquals(result.rankingScore(), history.getRankingScore(), 1e-9);
        assertEquals(result.selectionReason(), history.getSelectionReason());
        assertEquals(result.teacherSummary().headline(), history.getHeadline());
        assertEquals(result.confidence().overall(), history.getConfidenceOverall(), 1e-9);
        assertEquals(result.confidence().diagnosisReliability(), history.getDiagnosisReliability(), 1e-9);
        assertEquals(result.confidence().rankingMargin(), history.getRankingMargin(), 1e-9);
        assertNotNull(history.getSelectedAt());
        verify(repository, times(1)).save(any(StrategyHistory.class));
    }

    @Test
    void forStudentDelegatesToRepositoryOrderedQuery() {
        service.forStudent(42L);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(42L);
    }

    @Test
    void forSessionDelegatesToRepositoryOrderedQuery() {
        service.forSession(7L);
        verify(repository).findBySessionIdOrderByCreatedAtDesc(7L);
    }

    @Test
    void recentDelegatesToTop50Query() {
        service.recent();
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }

    @Test
    void statisticsReturnsEmptyWhenNoHistoryStored() {
        when(repository.count()).thenReturn(0L);

        StrategyStatistics stats = service.statistics();

        assertEquals(StrategyStatistics.empty(), stats);
    }

    @Test
    void statisticsAggregatesRepositoryValuesWhenHistoryExists() {
        when(repository.count()).thenReturn(10L);
        when(repository.averageConfidenceOverall()).thenReturn(0.7);
        when(repository.averageRankingScore()).thenReturn(0.65);
        when(repository.averageRankingMargin()).thenReturn(0.2);
        when(repository.selectedStrategyDistributionRaw()).thenReturn(
                List.of(new Object[]{"VISUAL_LEARNING", 6L}, new Object[]{"CODE_FIRST", 4L}));

        StrategyStatistics stats = service.statistics();

        assertEquals(10L, stats.totalSelections());
        assertEquals(0.7, stats.averageConfidenceOverall(), 1e-9);
        assertEquals(0.65, stats.averageRankingScore(), 1e-9);
        assertEquals(0.2, stats.averageRankingMargin(), 1e-9);
        assertEquals(Map.of("VISUAL_LEARNING", 6L, "CODE_FIRST", 4L), stats.selectedStrategyDistribution());
    }

    @Test
    void statisticsTreatsNullRepositoryAveragesAsZeroNotNaN() {
        when(repository.count()).thenReturn(3L);
        when(repository.averageConfidenceOverall()).thenReturn(null);
        when(repository.averageRankingScore()).thenReturn(null);
        when(repository.averageRankingMargin()).thenReturn(null);
        when(repository.selectedStrategyDistributionRaw()).thenReturn(List.of());

        StrategyStatistics stats = service.statistics();

        assertEquals(0.0, stats.averageConfidenceOverall());
        assertEquals(0.0, stats.averageRankingScore());
        assertEquals(0.0, stats.averageRankingMargin());
    }
}
