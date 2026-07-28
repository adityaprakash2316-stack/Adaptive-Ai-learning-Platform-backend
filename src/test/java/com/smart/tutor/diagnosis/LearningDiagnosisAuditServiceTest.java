package com.smart.tutor.diagnosis;

import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.model.LearningDiagnosisAudit;
import com.smart.tutor.reasoning.ReasoningProfile;
import com.smart.tutor.repository.LearningDiagnosisAuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Learning Diagnosis Audit Service tests (Chapter 9C).
 *
 * Mocks {@link LearningDiagnosisAuditRepository} -- this class's own
 * logic (deriving critical/warning finding counts from a {@link
 * LearningDiagnosisExplanation} and mapping confidence fields onto an
 * audit row) is what's under test, not JPA/Hibernate itself. Mirrors
 * {@code ReasoningAuditServiceTest}'s own shape.
 */
class LearningDiagnosisAuditServiceTest {

    private LearningDiagnosisAuditRepository repository;
    private LearningDiagnosisAuditService service;

    @BeforeEach
    void setUp() {
        repository = mock(LearningDiagnosisAuditRepository.class);
        when(repository.save(any(LearningDiagnosisAudit.class))).thenAnswer(inv -> inv.getArgument(0));
        service = new LearningDiagnosisAuditService(repository);
    }

    private LearningDiagnosisResult resultWithFindings(List<DecisionReason> findings, boolean reliable) {
        LearningDiagnosisSummary summary = LearningDiagnosisSummary.of("headline", List.of("highlight"));
        LearningDiagnosisConfidence confidence = new LearningDiagnosisConfidence(reliable ? 0.9 : 0.2, 0.8, 0.7);
        LearningDiagnosisExplanation explanation = LearningDiagnosisExplanation.of(findings);
        LearningDiagnosisProfile profile = new LearningDiagnosisProfile(
                LearningDiagnosisProfile.LearningStyle.READING,
                LearningDiagnosisProfile.LearningFoundation.MODERATE,
                LearningDiagnosisProfile.KnowledgeReadinessLevel.MEDIUM,
                LearningDiagnosisProfile.RetentionStatus.AVERAGE,
                LearningDiagnosisProfile.ReasoningAbility.AVERAGE,
                LearningDiagnosisProfile.ConfidenceLevel.MEDIUM,
                LearningDiagnosisProfile.MotivationLevel.MEDIUM,
                LearningDiagnosisProfile.LearningMomentumLevel.STABLE,
                LearningDiagnosisProfile.LearningStabilityLevel.MODERATE,
                LearningDiagnosisProfile.CognitiveLoadLevel.MEDIUM);
        return new LearningDiagnosisResult("diagnosis-2", 1L, 2L, "reasoning-2", confidence,
                profile.learningStyle(), profile.knowledgeReadiness(), profile.learningFoundation(),
                profile.retentionStatus(), profile.reasoningAbility(), profile.learningStability(),
                profile.learningMomentum(), profile.motivationLevel(), profile.cognitiveLoad(),
                summary, explanation, profile, LocalDateTime.now());
    }

    @Test
    void recordCountsCriticalAndWarningFindingsSeparately() {
        List<DecisionReason> findings = List.of(
                DecisionReason.info("A", "info finding"),
                DecisionReason.warning("B", "warning finding one"),
                DecisionReason.warning("C", "warning finding two"),
                DecisionReason.critical("D", "critical finding"));
        LearningDiagnosisResult result = resultWithFindings(findings, true);

        LearningDiagnosisAudit audit = service.record(result);

        assertEquals("diagnosis-2", audit.getDiagnosisId());
        assertEquals("reasoning-2", audit.getReasoningId());
        assertEquals(1L, audit.getStudentId());
        assertEquals(2L, audit.getSessionId());
        assertEquals(4, audit.getFindingCount());
        assertEquals(1, audit.getCriticalFindingCount());
        assertEquals(2, audit.getWarningFindingCount());
        assertTrue(audit.isReliable());
        assertEquals(0.9, audit.getConfidenceOverall(), 1e-9);
        assertEquals(0.8, audit.getSourceReliability(), 1e-9);
        assertEquals(0.7, audit.getClassificationConsistency(), 1e-9);
        verify(repository, times(1)).save(any(LearningDiagnosisAudit.class));
    }

    @Test
    void recordOnUnreliableResultMarksAuditNotReliable() {
        LearningDiagnosisResult result = resultWithFindings(List.of(), false);

        LearningDiagnosisAudit audit = service.record(result);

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
