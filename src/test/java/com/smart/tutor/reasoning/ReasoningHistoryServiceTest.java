package com.smart.tutor.reasoning;

import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.model.ReasoningHistory;
import com.smart.tutor.repository.ReasoningHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Reasoning History Service tests (Chapter 9B).
 *
 * Mocks {@link ReasoningHistoryRepository} throughout -- this class's
 * own logic (mapping a ReasoningResult onto a ReasoningHistory row, and
 * turning raw repository aggregates into a {@link ReasoningStatistics})
 * is what's under test, not JPA/Hibernate itself. Mirrors {@code
 * SnapshotServiceTest}'s existing mocking style for this codebase.
 */
class ReasoningHistoryServiceTest {

    private ReasoningHistoryRepository repository;
    private ReasoningHistoryService service;

    @BeforeEach
    void setUp() {
        repository = mock(ReasoningHistoryRepository.class);
        when(repository.save(any(ReasoningHistory.class))).thenAnswer(inv -> inv.getArgument(0));
        service = new ReasoningHistoryService(repository);
    }

    private ReasoningResult sampleResult() {
        ReasoningSummary summary = ReasoningSummary.of("Student 1 is stable.", List.of("Learning stability: 80%."));
        ReasoningConfidence confidence = new ReasoningConfidence(0.75, 0.8, 0.7, 0.7);
        ReasoningExplanation explanation = ReasoningExplanation.of(List.of(
                DecisionReason.info("LEARNING_STATE", "Current learning state assessed as STABLE.")));
        ReasoningProfile profile = new ReasoningProfile(ReasoningProfile.LearningState.STABLE,
                0.8, 0.7, 0.6, 0.6, 0.5, 0.6, 0.5, 0.7, 0.6, 0.3, 0.4,
                ReasoningProfile.MemoryStatus.MODERATE);
        return new ReasoningResult("reasoning-1", 1L, 2L, "ctx-1", summary, confidence,
                ReasoningProfile.LearningState.STABLE, 0.8, 0.5, 0.6,
                ReasoningProfile.MemoryStatus.MODERATE, explanation, profile, LocalDateTime.now());
    }

    @Test
    void recordMapsResultFieldsOntoHistoryRowAndSaves() {
        ReasoningResult result = sampleResult();

        ReasoningHistory history = service.record(result);

        assertEquals("reasoning-1", history.getReasoningId());
        assertEquals("ctx-1", history.getContextId());
        assertEquals(1L, history.getStudentId());
        assertEquals(2L, history.getSessionId());
        assertEquals("Student 1 is stable.", history.getHeadline());
        assertEquals("STABLE", history.getCurrentLearningState());
        assertEquals(0.8, history.getLearningStability(), 1e-9);
        assertEquals(0.5, history.getKnowledgeReadiness(), 1e-9);
        assertEquals(0.6, history.getCognitiveReadiness(), 1e-9);
        assertEquals("MODERATE", history.getMemoryStatus());
        assertEquals(0.75, history.getConfidenceOverall(), 1e-9);
        assertNotNull(history.getReasonedAt());
        verify(repository, times(1)).save(any(ReasoningHistory.class));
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

        ReasoningStatistics stats = service.statistics();

        assertEquals(ReasoningStatistics.empty(), stats);
    }

    @Test
    void statisticsAggregatesRepositoryValuesWhenHistoryExists() {
        when(repository.count()).thenReturn(10L);
        when(repository.averageLearningStability()).thenReturn(0.6);
        when(repository.averageKnowledgeReadiness()).thenReturn(0.5);
        when(repository.averageCognitiveReadiness()).thenReturn(0.55);
        when(repository.averageConfidenceOverall()).thenReturn(0.7);
        when(repository.learningStateDistributionRaw()).thenReturn(
                List.of(new Object[]{"STABLE", 6L}, new Object[]{"IMPROVING", 4L}));

        ReasoningStatistics stats = service.statistics();

        assertEquals(10L, stats.totalReasoningResults());
        assertEquals(0.6, stats.averageLearningStability(), 1e-9);
        assertEquals(0.5, stats.averageKnowledgeReadiness(), 1e-9);
        assertEquals(0.55, stats.averageCognitiveReadiness(), 1e-9);
        assertEquals(0.7, stats.averageConfidenceOverall(), 1e-9);
        assertEquals(Map.of("STABLE", 6L, "IMPROVING", 4L), stats.learningStateDistribution());
    }

    @Test
    void statisticsTreatsNullRepositoryAveragesAsZeroNotNaN() {
        when(repository.count()).thenReturn(3L);
        when(repository.averageLearningStability()).thenReturn(null);
        when(repository.averageKnowledgeReadiness()).thenReturn(null);
        when(repository.averageCognitiveReadiness()).thenReturn(null);
        when(repository.averageConfidenceOverall()).thenReturn(null);
        when(repository.learningStateDistributionRaw()).thenReturn(List.of());

        ReasoningStatistics stats = service.statistics();

        assertEquals(0.0, stats.averageLearningStability());
        assertEquals(0.0, stats.averageKnowledgeReadiness());
        assertEquals(0.0, stats.averageCognitiveReadiness());
        assertEquals(0.0, stats.averageConfidenceOverall());
    }
}
