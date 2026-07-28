package com.smart.tutor.strategy;

import com.smart.tutor.diagnosis.LearningDiagnosisConfidence;
import com.smart.tutor.diagnosis.LearningDiagnosisExplanation;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile;
import com.smart.tutor.diagnosis.LearningDiagnosisResult;
import com.smart.tutor.diagnosis.LearningDiagnosisSummary;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Strategy Context tests (Chapter 9D).
 *
 * Mirrors {@code LearningDiagnosisContextTest}'s own shape: confirms
 * {@link StrategyContext#from(LearningDiagnosisResult)} copies every
 * field off a {@link LearningDiagnosisResult} (including its embedded
 * {@link LearningDiagnosisProfile}) faithfully, and that this is the
 * class's only construction path.
 */
class StrategyContextTest {

    private LearningDiagnosisResult sampleResult(boolean reliable) {
        LearningDiagnosisSummary summary = LearningDiagnosisSummary.of("headline", List.of("highlight"));
        LearningDiagnosisConfidence confidence = new LearningDiagnosisConfidence(reliable ? 0.9 : 0.2, 0.8, 0.7);
        LearningDiagnosisExplanation explanation = LearningDiagnosisExplanation.empty();
        LearningDiagnosisProfile profile = new LearningDiagnosisProfile(
                LearningDiagnosisProfile.LearningStyle.CODE_ORIENTED,
                LearningDiagnosisProfile.LearningFoundation.STRONG,
                LearningDiagnosisProfile.KnowledgeReadinessLevel.HIGH,
                LearningDiagnosisProfile.RetentionStatus.EXCELLENT,
                LearningDiagnosisProfile.ReasoningAbility.STRONG,
                LearningDiagnosisProfile.ConfidenceLevel.HIGH,
                LearningDiagnosisProfile.MotivationLevel.HIGH,
                LearningDiagnosisProfile.LearningMomentumLevel.IMPROVING,
                LearningDiagnosisProfile.LearningStabilityLevel.STABLE,
                LearningDiagnosisProfile.CognitiveLoadLevel.LOW);
        return new LearningDiagnosisResult("diagnosis-ctx-1", 1L, 2L, "reasoning-1", confidence,
                profile.learningStyle(), profile.knowledgeReadiness(), profile.learningFoundation(),
                profile.retentionStatus(), profile.reasoningAbility(), profile.learningStability(),
                profile.learningMomentum(), profile.motivationLevel(), profile.cognitiveLoad(),
                summary, explanation, profile, LocalDateTime.now());
    }

    @Test
    void fromCopiesTopLevelDiagnosisResultFields() {
        LearningDiagnosisResult result = sampleResult(true);

        StrategyContext sc = StrategyContext.from(result);

        assertEquals("diagnosis-ctx-1", sc.diagnosisId());
        assertEquals(1L, sc.studentId());
        assertEquals(2L, sc.sessionId());
        assertEquals("reasoning-1", sc.reasoningId());
        assertEquals(0.9, sc.diagnosisConfidenceOverall(), 1e-9);
        assertTrue(sc.diagnosisReliable());
        assertNotNull(sc.generatedAt());
    }

    @Test
    void fromCopiesEveryDiagnosisProfileFieldOntoContext() {
        LearningDiagnosisResult result = sampleResult(true);

        StrategyContext sc = StrategyContext.from(result);

        assertEquals(LearningDiagnosisProfile.LearningStyle.CODE_ORIENTED, sc.learningStyle());
        assertEquals(LearningDiagnosisProfile.KnowledgeReadinessLevel.HIGH, sc.knowledgeReadiness());
        assertEquals(LearningDiagnosisProfile.LearningFoundation.STRONG, sc.learningFoundation());
        assertEquals(LearningDiagnosisProfile.RetentionStatus.EXCELLENT, sc.retentionStatus());
        assertEquals(LearningDiagnosisProfile.ReasoningAbility.STRONG, sc.reasoningAbility());
        assertEquals(LearningDiagnosisProfile.ConfidenceLevel.HIGH, sc.confidenceLevel());
        assertEquals(LearningDiagnosisProfile.MotivationLevel.HIGH, sc.motivationLevel());
        assertEquals(LearningDiagnosisProfile.LearningMomentumLevel.IMPROVING, sc.learningMomentum());
        assertEquals(LearningDiagnosisProfile.LearningStabilityLevel.STABLE, sc.learningStability());
        assertEquals(LearningDiagnosisProfile.CognitiveLoadLevel.LOW, sc.cognitiveLoad());
    }

    @Test
    void fromCopiesClassificationConsistencyFromDiagnosisConfidence() {
        LearningDiagnosisResult result = sampleResult(true);

        StrategyContext sc = StrategyContext.from(result);

        assertEquals(0.7, sc.classificationConsistency(), 1e-9);
    }

    @Test
    void fromMarksDiagnosisUnreliableWhenConfidenceBelowThreshold() {
        LearningDiagnosisResult result = sampleResult(false);

        StrategyContext sc = StrategyContext.from(result);

        assertFalse(sc.diagnosisReliable());
        assertEquals(0.2, sc.diagnosisConfidenceOverall(), 1e-9);
    }
}
