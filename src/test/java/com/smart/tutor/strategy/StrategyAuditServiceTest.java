package com.smart.tutor.strategy;

import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.model.StrategyAudit;
import com.smart.tutor.repository.StrategyAuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Strategy Audit Service tests (Chapter 9D).
 *
 * Mocks {@link StrategyAuditRepository} -- this class's own logic
 * (deriving warning finding counts from a {@link StrategyExplanation}
 * and mapping confidence fields onto an audit row) is what's under
 * test, not JPA/Hibernate itself. Mirrors {@code
 * LearningDiagnosisAuditServiceTest}'s own shape.
 */
class StrategyAuditServiceTest {

    private StrategyAuditRepository repository;
    private StrategyAuditService service;

    @BeforeEach
    void setUp() {
        repository = mock(StrategyAuditRepository.class);
        when(repository.save(any(StrategyAudit.class))).thenAnswer(inv -> inv.getArgument(0));
        service = new StrategyAuditService(repository);
    }

    private StrategyResult resultWithFindings(List<DecisionReason> findings, boolean reliable, int candidateCount) {
        StrategyConfidence confidence = new StrategyConfidence(reliable ? 0.9 : 0.2, 0.8, 0.7);
        StrategyExplanation explanation = StrategyExplanation.of(findings);
        StrategySummary summary = StrategySummary.of("headline", List.of("highlight"));
        List<StrategyEvaluation> ranked = candidateCount == 1
                ? List.of(new StrategyEvaluation(StrategyType.VISUAL_LEARNING,
                        new StrategyScore(0.9, 0.9, 0.5, 0.5), "r1"))
                : List.of(new StrategyEvaluation(StrategyType.VISUAL_LEARNING,
                        new StrategyScore(0.9, 0.9, 0.5, 0.5), "r1"),
                        new StrategyEvaluation(StrategyType.CODE_FIRST,
                                new StrategyScore(0.5, 0.5, 0.5, 0.5), "r2"));
        StrategyRanking ranking = new StrategyRanking(ranked);
        return new StrategyResult("strategy-2", 1L, 2L, "diagnosis-2", confidence,
                StrategyType.VISUAL_LEARNING, 0.9, "reason", List.of(), summary, explanation, ranking,
                LocalDateTime.now());
    }

    @Test
    void recordCountsWarningFindingsAndMapsConfidenceFields() {
        List<DecisionReason> findings = List.of(
                DecisionReason.info("A", "info finding"),
                DecisionReason.warning("B", "warning finding one"),
                DecisionReason.warning("C", "warning finding two"));
        StrategyResult result = resultWithFindings(findings, true, 2);

        StrategyAudit audit = service.record(result);

        assertEquals("strategy-2", audit.getStrategyId());
        assertEquals("diagnosis-2", audit.getDiagnosisId());
        assertEquals(1L, audit.getStudentId());
        assertEquals(2L, audit.getSessionId());
        assertEquals(3, audit.getFindingCount());
        assertEquals(2, audit.getWarningFindingCount());
        assertTrue(audit.isReliable());
        assertEquals(0.9, audit.getConfidenceOverall(), 1e-9);
        assertEquals(0.8, audit.getDiagnosisReliability(), 1e-9);
        assertEquals(0.7, audit.getRankingMargin(), 1e-9);
        assertEquals(2, audit.getCandidateCount());
        verify(repository, times(1)).save(any(StrategyAudit.class));
    }

    @Test
    void recordOnUnreliableResultMarksAuditNotReliable() {
        StrategyResult result = resultWithFindings(List.of(), false, 1);

        StrategyAudit audit = service.record(result);

        assertFalse(audit.isReliable());
        assertEquals(0, audit.getFindingCount());
        assertEquals(0, audit.getWarningFindingCount());
        assertEquals(1, audit.getCandidateCount());
    }

    @Test
    void forStudentDelegatesToRepositoryOrderedQuery() {
        service.forStudent(11L);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(11L);
    }

    @Test
    void forSessionDelegatesToRepositoryOrderedQuery() {
        service.forSession(22L);
        verify(repository).findBySessionIdOrderByCreatedAtDesc(22L);
    }

    @Test
    void recentDelegatesToTop50Query() {
        service.recent();
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }
}
