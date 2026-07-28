package com.smart.tutor.reasoning;

import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.model.ReasoningAudit;
import com.smart.tutor.repository.ReasoningAuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Reasoning Audit Service tests (Chapter 9B).
 *
 * Mocks {@link ReasoningAuditRepository} -- this class's own logic
 * (deriving critical/warning finding counts from a ReasoningExplanation
 * and mapping confidence fields onto an audit row) is what's under
 * test, not JPA/Hibernate itself.
 */
class ReasoningAuditServiceTest {

    private ReasoningAuditRepository repository;
    private ReasoningAuditService service;

    @BeforeEach
    void setUp() {
        repository = mock(ReasoningAuditRepository.class);
        when(repository.save(any(ReasoningAudit.class))).thenAnswer(inv -> inv.getArgument(0));
        service = new ReasoningAuditService(repository);
    }

    private ReasoningResult resultWithFindings(List<DecisionReason> findings, boolean reliable) {
        ReasoningSummary summary = ReasoningSummary.of("headline", List.of("highlight"));
        ReasoningConfidence confidence = new ReasoningConfidence(reliable ? 0.9 : 0.2, 0.8, 0.7, 0.6);
        ReasoningExplanation explanation = ReasoningExplanation.of(findings);
        ReasoningProfile profile = new ReasoningProfile(ReasoningProfile.LearningState.STABLE,
                0.8, 0.7, 0.6, 0.6, 0.5, 0.6, 0.5, 0.7, 0.6, 0.3, 0.4,
                ReasoningProfile.MemoryStatus.MODERATE);
        return new ReasoningResult("reasoning-2", 1L, 2L, "ctx-2", summary, confidence,
                ReasoningProfile.LearningState.STABLE, 0.8, 0.5, 0.6,
                ReasoningProfile.MemoryStatus.MODERATE, explanation, profile, LocalDateTime.now());
    }

    @Test
    void recordCountsCriticalAndWarningFindingsSeparately() {
        List<DecisionReason> findings = List.of(
                DecisionReason.info("A", "info finding"),
                DecisionReason.warning("B", "warning finding one"),
                DecisionReason.warning("C", "warning finding two"),
                DecisionReason.critical("D", "critical finding"));
        ReasoningResult result = resultWithFindings(findings, true);

        ReasoningAudit audit = service.record(result);

        assertEquals("reasoning-2", audit.getReasoningId());
        assertEquals("ctx-2", audit.getContextId());
        assertEquals(1L, audit.getStudentId());
        assertEquals(2L, audit.getSessionId());
        assertEquals(4, audit.getFindingCount());
        assertEquals(1, audit.getCriticalFindingCount());
        assertEquals(2, audit.getWarningFindingCount());
        assertTrue(audit.isReliable());
        assertEquals(0.9, audit.getConfidenceOverall(), 1e-9);
        assertEquals(0.8, audit.getDataCompleteness(), 1e-9);
        assertEquals(0.7, audit.getSignalConsistency(), 1e-9);
        assertEquals(0.6, audit.getPredictionReliability(), 1e-9);
        verify(repository, times(1)).save(any(ReasoningAudit.class));
    }

    @Test
    void recordOnUnreliableResultMarksAuditNotReliable() {
        ReasoningResult result = resultWithFindings(List.of(), false);

        ReasoningAudit audit = service.record(result);

        assertFalse(audit.isReliable());
        assertEquals(0, audit.getFindingCount());
        assertEquals(0, audit.getCriticalFindingCount());
        assertEquals(0, audit.getWarningFindingCount());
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
