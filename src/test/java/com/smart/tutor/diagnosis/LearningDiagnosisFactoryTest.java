package com.smart.tutor.diagnosis;

import com.smart.tutor.reasoning.ReasoningProfile;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Learning Diagnosis Factory tests (Chapter 9C).
 *
 * Verifies {@link LearningDiagnosisFactory#build} assembles confidence,
 * summary, and explanation correctly around a given {@link
 * LearningDiagnosisContext}/{@link LearningDiagnosisProfile} pair --
 * using the real {@link LearningDiagnosisAnalyzer} to produce realistic
 * profiles rather than hand-rolling every field combination.
 */
class LearningDiagnosisFactoryTest {

    private final LearningDiagnosisAnalyzer analyzer = new LearningDiagnosisAnalyzer();
    private final LearningDiagnosisFactory factory = new LearningDiagnosisFactory();

    private LearningDiagnosisContext contextWith(double reasoningConfidenceOverall, boolean reliable,
                                                  double learningMomentum, double learningStability,
                                                  double memoryUtilization, ReasoningProfile.MemoryStatus memoryStatus,
                                                  double currentCognitiveLoad) {
        return new LearningDiagnosisContext("reasoning-fac-1", 2L, 3L, "ctx-1",
                ReasoningProfile.LearningState.STABLE, learningStability, 0.5, 0.5, 0.5, 0.5, 0.5,
                0.5, learningMomentum, 0.5, memoryUtilization, memoryStatus, currentCognitiveLoad,
                reasoningConfidenceOverall, reliable, LocalDateTime.now());
    }

    @Test
    void buildProducesDiagnosisIdAndCopiesAllProfileClassificationsOntoResult() {
        LearningDiagnosisContext dc = contextWith(0.8, true, 0.5, 0.5, 0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.5);
        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        LearningDiagnosisResult result = factory.build(dc, profile);

        assertNotNull(result.diagnosisId());
        assertEquals(2L, result.studentId());
        assertEquals(3L, result.sessionId());
        assertEquals("reasoning-fac-1", result.reasoningId());
        assertEquals(profile.learningStyle(), result.learningStyle());
        assertEquals(profile.knowledgeReadiness(), result.knowledgeReadiness());
        assertEquals(profile.learningFoundation(), result.learningFoundation());
        assertEquals(profile.retentionStatus(), result.retentionStatus());
        assertEquals(profile.reasoningAbility(), result.reasoningAbility());
        assertEquals(profile.learningStability(), result.learningStability());
        assertEquals(profile.learningMomentum(), result.learningMomentum());
        assertEquals(profile.motivationLevel(), result.motivation());
        assertEquals(profile.cognitiveLoad(), result.cognitiveLoad());
        assertSame(profile, result.profile());
    }

    @Test
    void buildFlagsUnreliableSourceAsWarningFinding() {
        LearningDiagnosisContext dc = contextWith(0.2, false, 0.5, 0.5, 0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.5);
        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        LearningDiagnosisResult result = factory.build(dc, profile);

        assertTrue(result.diagnosisExplanation().findings().stream()
                .anyMatch(f -> f.code().equals("DIAGNOSIS_UNRELIABLE_SOURCE")));
    }

    @Test
    void buildFlagsRetentionDefaultedWhenMemoryStatusUnknown() {
        LearningDiagnosisContext dc = contextWith(0.8, true, 0.5, 0.5, 0.0, ReasoningProfile.MemoryStatus.UNKNOWN, 0.5);
        LearningDiagnosisProfile profile = analyzer.analyze(dc);
        assertEquals(LearningDiagnosisProfile.RetentionStatus.AVERAGE, profile.retentionStatus());

        LearningDiagnosisResult result = factory.build(dc, profile);

        assertTrue(result.diagnosisExplanation().findings().stream()
                .anyMatch(f -> f.code().equals("DIAGNOSIS_RETENTION_DEFAULTED")));
    }

    @Test
    void buildFlagsHighCognitiveLoadAsWarning() {
        LearningDiagnosisContext dc = contextWith(0.8, true, 0.5, 0.5, 0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.9);
        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        LearningDiagnosisResult result = factory.build(dc, profile);

        assertTrue(result.diagnosisExplanation().findings().stream()
                .anyMatch(f -> f.code().equals("DIAGNOSIS_HIGH_COGNITIVE_LOAD")));
    }

    @Test
    void buildFlagsWeakFoundationWithDecliningMomentumAsCritical() {
        // knowledgeReadiness=0.1, learningConsistency=0.1 -> foundation WEAK; momentum=0.1 -> DECLINING
        LearningDiagnosisContext dc = new LearningDiagnosisContext("reasoning-fac-2", 5L, 6L, "ctx-2",
                ReasoningProfile.LearningState.STRUGGLING, 0.5, 0.1, 0.5, 0.5, 0.1, 0.5,
                0.5, 0.1, 0.5, 0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.5,
                0.8, true, LocalDateTime.now());
        LearningDiagnosisProfile profile = analyzer.analyze(dc);
        assertEquals(LearningDiagnosisProfile.LearningFoundation.WEAK, profile.learningFoundation());
        assertEquals(LearningDiagnosisProfile.LearningMomentumLevel.DECLINING, profile.learningMomentum());

        LearningDiagnosisResult result = factory.build(dc, profile);

        assertTrue(result.diagnosisExplanation().findings().stream()
                .anyMatch(f -> f.code().equals("DIAGNOSIS_WEAK_FOUNDATION_DECLINING")
                        && f.severity() == com.smart.tutor.decisioncontext.DecisionReason.Severity.CRITICAL));
    }

    @Test
    void buildAlwaysIncludesFoundationMotivationAndLearningStyleHeuristicFindings() {
        LearningDiagnosisContext dc = contextWith(0.8, true, 0.5, 0.5, 0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.5);
        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        LearningDiagnosisResult result = factory.build(dc, profile);

        assertTrue(result.diagnosisExplanation().findings().stream()
                .anyMatch(f -> f.code().equals("DIAGNOSIS_FOUNDATION")));
        assertTrue(result.diagnosisExplanation().findings().stream()
                .anyMatch(f -> f.code().equals("DIAGNOSIS_MOTIVATION_HEURISTIC")));
        assertTrue(result.diagnosisExplanation().findings().stream()
                .anyMatch(f -> f.code().equals("DIAGNOSIS_LEARNING_STYLE_HEURISTIC")));
    }

    @Test
    void buildProducesDistinctDiagnosisIdsAcrossCalls() {
        LearningDiagnosisContext dc = contextWith(0.8, true, 0.5, 0.5, 0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.5);
        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        LearningDiagnosisResult first = factory.build(dc, profile);
        LearningDiagnosisResult second = factory.build(dc, profile);

        assertNotEquals(first.diagnosisId(), second.diagnosisId());
    }

    @Test
    void buildTeacherSummaryHeadlineMentionsStudentId() {
        LearningDiagnosisContext dc = contextWith(0.8, true, 0.5, 0.5, 0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.5);
        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        LearningDiagnosisResult result = factory.build(dc, profile);

        assertTrue(result.teacherSummary().headline().contains("Student 2"));
        assertFalse(result.teacherSummary().highlights().isEmpty());
    }

    @Test
    void buildConfidenceOverallStaysWithinZeroToOneBounds() {
        LearningDiagnosisContext dc = contextWith(1.0, true, 0.0, 1.0, 0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.5);
        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        LearningDiagnosisResult result = factory.build(dc, profile);

        assertTrue(result.confidence().overall() >= 0.0 && result.confidence().overall() <= 1.0);
        assertTrue(result.confidence().sourceReliability() >= 0.0 && result.confidence().sourceReliability() <= 1.0);
    }
}
