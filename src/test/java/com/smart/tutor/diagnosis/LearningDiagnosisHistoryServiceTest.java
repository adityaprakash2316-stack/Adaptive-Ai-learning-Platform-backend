package com.smart.tutor.diagnosis;

import com.smart.tutor.model.LearningDiagnosisHistory;
import com.smart.tutor.reasoning.ReasoningProfile;
import com.smart.tutor.repository.LearningDiagnosisHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Learning Diagnosis History Service tests (Chapter 9C).
 *
 * Mocks {@link LearningDiagnosisHistoryRepository} throughout -- this
 * class's own logic (mapping a LearningDiagnosisResult onto a
 * LearningDiagnosisHistory row, and turning raw repository aggregates
 * into a {@link LearningDiagnosisStatistics}) is what's under test,
 * mirroring {@code ReasoningHistoryServiceTest}'s own shape.
 */
class LearningDiagnosisHistoryServiceTest {

    private LearningDiagnosisHistoryRepository repository;
    private LearningDiagnosisHistoryService service;

    @BeforeEach
    void setUp() {
        repository = mock(LearningDiagnosisHistoryRepository.class);
        when(repository.save(any(LearningDiagnosisHistory.class))).thenAnswer(inv -> inv.getArgument(0));
        service = new LearningDiagnosisHistoryService(repository);
    }

    private LearningDiagnosisContext sampleContext() {
        return new LearningDiagnosisContext("reasoning-1", 1L, 2L, "ctx-1",
                ReasoningProfile.LearningState.STABLE, 0.8, 0.7, 0.6, 0.6, 0.5, 0.6,
                0.5, 0.5, 0.7, 0.6, ReasoningProfile.MemoryStatus.MODERATE, 0.3,
                0.8, true, LocalDateTime.now());
    }

    private LearningDiagnosisResult sampleResult() {
        LearningDiagnosisAnalyzer analyzer = new LearningDiagnosisAnalyzer();
        LearningDiagnosisFactory factory = new LearningDiagnosisFactory();
        LearningDiagnosisContext dc = sampleContext();
        LearningDiagnosisProfile profile = analyzer.analyze(dc);
        return factory.build(dc, profile);
    }

    @Test
    void recordMapsResultFieldsOntoHistoryRowAndSaves() {
        LearningDiagnosisResult result = sampleResult();

        LearningDiagnosisHistory history = service.record(result);

        assertEquals(result.diagnosisId(), history.getDiagnosisId());
        assertEquals(result.reasoningId(), history.getReasoningId());
        assertEquals(1L, history.getStudentId());
        assertEquals(2L, history.getSessionId());
        assertEquals(result.teacherSummary().headline(), history.getHeadline());
        assertEquals(result.learningStyle().name(), history.getLearningStyle());
        assertEquals(result.learningFoundation().name(), history.getLearningFoundation());
        assertEquals(result.knowledgeReadiness().name(), history.getKnowledgeReadiness());
        assertEquals(result.retentionStatus().name(), history.getRetentionStatus());
        assertEquals(result.reasoningAbility().name(), history.getReasoningAbility());
        assertEquals(result.learningStability().name(), history.getLearningStability());
        assertEquals(result.learningMomentum().name(), history.getLearningMomentum());
        assertEquals(result.motivation().name(), history.getMotivation());
        assertEquals(result.cognitiveLoad().name(), history.getCognitiveLoad());
        assertEquals(result.confidence().overall(), history.getConfidenceOverall(), 1e-9);
        assertEquals(result.confidence().sourceReliability(), history.getSourceReliability(), 1e-9);
        assertEquals(result.confidence().classificationConsistency(), history.getClassificationConsistency(), 1e-9);
        assertNotNull(history.getDiagnosedAt());
        verify(repository, times(1)).save(any(LearningDiagnosisHistory.class));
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

        LearningDiagnosisStatistics stats = service.statistics();

        assertEquals(LearningDiagnosisStatistics.empty(), stats);
    }

    @Test
    void statisticsAggregatesRepositoryValuesWhenHistoryExists() {
        when(repository.count()).thenReturn(10L);
        when(repository.averageConfidenceOverall()).thenReturn(0.7);
        when(repository.averageSourceReliability()).thenReturn(0.6);
        when(repository.averageClassificationConsistency()).thenReturn(0.8);
        when(repository.learningStyleDistributionRaw()).thenReturn(
                List.of(new Object[]{"VISUAL", 6L}, new Object[]{"READING", 4L}));
        when(repository.learningFoundationDistributionRaw()).thenReturn(
                List.of(new Object[]{"STRONG", 7L}, new Object[]{"MODERATE", 3L}));

        LearningDiagnosisStatistics stats = service.statistics();

        assertEquals(10L, stats.totalDiagnoses());
        assertEquals(0.7, stats.averageConfidenceOverall(), 1e-9);
        assertEquals(0.6, stats.averageSourceReliability(), 1e-9);
        assertEquals(0.8, stats.averageClassificationConsistency(), 1e-9);
        assertEquals(Map.of("VISUAL", 6L, "READING", 4L), stats.learningStyleDistribution());
        assertEquals(Map.of("STRONG", 7L, "MODERATE", 3L), stats.learningFoundationDistribution());
    }

    @Test
    void statisticsTreatsNullRepositoryAveragesAsZeroNotNaN() {
        when(repository.count()).thenReturn(3L);
        when(repository.averageConfidenceOverall()).thenReturn(null);
        when(repository.averageSourceReliability()).thenReturn(null);
        when(repository.averageClassificationConsistency()).thenReturn(null);
        when(repository.learningStyleDistributionRaw()).thenReturn(List.of());
        when(repository.learningFoundationDistributionRaw()).thenReturn(List.of());

        LearningDiagnosisStatistics stats = service.statistics();

        assertEquals(0.0, stats.averageConfidenceOverall());
        assertEquals(0.0, stats.averageSourceReliability());
        assertEquals(0.0, stats.averageClassificationConsistency());
    }
}
