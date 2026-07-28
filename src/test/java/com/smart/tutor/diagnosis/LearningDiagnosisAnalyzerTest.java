package com.smart.tutor.diagnosis;

import com.smart.tutor.reasoning.ReasoningProfile;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Learning Diagnosis Analyzer tests (Chapter 9C).
 *
 * Exercises every classification {@link LearningDiagnosisAnalyzer}
 * derives from a {@link LearningDiagnosisContext}, matching the tertile
 * cutoffs (0.34 / 0.67) and the documented heuristics (foundation,
 * retention, motivation, learning style) the analyzer's own javadoc
 * describes.
 */
class LearningDiagnosisAnalyzerTest {

    private final LearningDiagnosisAnalyzer analyzer = new LearningDiagnosisAnalyzer();

    private LearningDiagnosisContext contextWith(
            double learningStability, double learningConsistency, double reasoningStability,
            double confidenceStability, double knowledgeReadiness, double cognitiveReadiness,
            double conceptReadiness, double learningMomentum, double attentionQuality,
            double memoryUtilization, ReasoningProfile.MemoryStatus memoryStatus,
            double currentCognitiveLoad) {
        return new LearningDiagnosisContext("reasoning-1", 1L, 2L, "ctx-1",
                ReasoningProfile.LearningState.STABLE, learningStability, learningConsistency,
                reasoningStability, confidenceStability, knowledgeReadiness, cognitiveReadiness,
                conceptReadiness, learningMomentum, attentionQuality, memoryUtilization, memoryStatus,
                currentCognitiveLoad, 0.8, true, LocalDateTime.now());
    }

    @Test
    void lowScoresAcrossTheBoardYieldLowestTertileForEveryDirectlyMappedAxis() {
        LearningDiagnosisContext dc = contextWith(0.1, 0.1, 0.1, 0.1, 0.1, 0.1, 0.1, 0.1, 0.1,
                0.1, ReasoningProfile.MemoryStatus.WEAK, 0.1);

        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        assertEquals(LearningDiagnosisProfile.KnowledgeReadinessLevel.LOW, profile.knowledgeReadiness());
        assertEquals(LearningDiagnosisProfile.ReasoningAbility.WEAK, profile.reasoningAbility());
        assertEquals(LearningDiagnosisProfile.ConfidenceLevel.LOW, profile.confidenceLevel());
        assertEquals(LearningDiagnosisProfile.LearningMomentumLevel.DECLINING, profile.learningMomentum());
        assertEquals(LearningDiagnosisProfile.LearningStabilityLevel.UNSTABLE, profile.learningStability());
        assertEquals(LearningDiagnosisProfile.CognitiveLoadLevel.LOW, profile.cognitiveLoad());
        assertEquals(LearningDiagnosisProfile.RetentionStatus.POOR, profile.retentionStatus());
    }

    @Test
    void highScoresAcrossTheBoardYieldHighestTertileForEveryDirectlyMappedAxis() {
        LearningDiagnosisContext dc = contextWith(0.9, 0.9, 0.9, 0.9, 0.9, 0.9, 0.9, 0.9, 0.9,
                0.9, ReasoningProfile.MemoryStatus.STRONG, 0.9);

        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        assertEquals(LearningDiagnosisProfile.KnowledgeReadinessLevel.HIGH, profile.knowledgeReadiness());
        assertEquals(LearningDiagnosisProfile.ReasoningAbility.STRONG, profile.reasoningAbility());
        assertEquals(LearningDiagnosisProfile.ConfidenceLevel.HIGH, profile.confidenceLevel());
        assertEquals(LearningDiagnosisProfile.LearningMomentumLevel.IMPROVING, profile.learningMomentum());
        assertEquals(LearningDiagnosisProfile.LearningStabilityLevel.STABLE, profile.learningStability());
        assertEquals(LearningDiagnosisProfile.CognitiveLoadLevel.HIGH, profile.cognitiveLoad());
        assertEquals(LearningDiagnosisProfile.RetentionStatus.EXCELLENT, profile.retentionStatus());
    }

    @Test
    void unknownMemoryStatusDefaultsRetentionToAverageInsteadOfPoor() {
        LearningDiagnosisContext dc = contextWith(0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5,
                0.0, ReasoningProfile.MemoryStatus.UNKNOWN, 0.5);

        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        assertEquals(LearningDiagnosisProfile.RetentionStatus.AVERAGE, profile.retentionStatus());
    }

    @Test
    void foundationBlendsKnowledgeReadinessAndLearningConsistency() {
        // (0.9 + 0.1) / 2 = 0.5 -> MODERATE, neither raw input alone would land here.
        LearningDiagnosisContext dc = contextWith(0.5, 0.1, 0.5, 0.5, 0.9, 0.5, 0.5, 0.5, 0.5,
                0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.5);

        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        assertEquals(LearningDiagnosisProfile.LearningFoundation.MODERATE, profile.learningFoundation());
    }

    @Test
    void motivationBlendsLearningMomentumAndAttentionQuality() {
        // (0.9 + 0.9) / 2 = 0.9 -> HIGH
        LearningDiagnosisContext dc = contextWith(0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.9, 0.9,
                0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.5);

        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        assertEquals(LearningDiagnosisProfile.MotivationLevel.HIGH, profile.motivationLevel());
    }

    @Test
    void lowAttentionWithHighCognitiveLoadYieldsKinestheticLearningStyle() {
        LearningDiagnosisContext dc = contextWith(0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.1,
                0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.9);

        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        assertEquals(LearningDiagnosisProfile.LearningStyle.KINESTHETIC, profile.learningStyle());
    }

    @Test
    void conceptReadinessOutpacingKnowledgeReadinessYieldsCodeOrientedStyle() {
        LearningDiagnosisContext dc = contextWith(0.5, 0.5, 0.5, 0.5, 0.4, 0.5, 0.8, 0.5, 0.9,
                0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.3);

        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        assertEquals(LearningDiagnosisProfile.LearningStyle.CODE_ORIENTED, profile.learningStyle());
    }

    @Test
    void knowledgeReadinessOutpacingConceptReadinessYieldsTheoryOrientedStyle() {
        LearningDiagnosisContext dc = contextWith(0.5, 0.5, 0.5, 0.5, 0.8, 0.5, 0.4, 0.5, 0.9,
                0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.3);

        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        assertEquals(LearningDiagnosisProfile.LearningStyle.THEORY_ORIENTED, profile.learningStyle());
    }

    @Test
    void nearZeroGapWithHighOverallReadinessYieldsReadingStyle() {
        LearningDiagnosisContext dc = contextWith(0.5, 0.5, 0.5, 0.5, 0.8, 0.5, 0.82, 0.5, 0.9,
                0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.3);

        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        assertEquals(LearningDiagnosisProfile.LearningStyle.READING, profile.learningStyle());
    }

    @Test
    void nearZeroGapWithLowOverallReadinessYieldsVisualStyle() {
        LearningDiagnosisContext dc = contextWith(0.5, 0.5, 0.5, 0.5, 0.2, 0.5, 0.22, 0.5, 0.9,
                0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.3);

        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        assertEquals(LearningDiagnosisProfile.LearningStyle.VISUAL, profile.learningStyle());
    }

    @Test
    void allTenClassificationsAreAlwaysPopulatedNeverNull() {
        LearningDiagnosisContext dc = contextWith(0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5,
                0.5, ReasoningProfile.MemoryStatus.MODERATE, 0.5);

        LearningDiagnosisProfile profile = analyzer.analyze(dc);

        assertNotNull(profile.learningStyle());
        assertNotNull(profile.learningFoundation());
        assertNotNull(profile.knowledgeReadiness());
        assertNotNull(profile.retentionStatus());
        assertNotNull(profile.reasoningAbility());
        assertNotNull(profile.confidenceLevel());
        assertNotNull(profile.motivationLevel());
        assertNotNull(profile.learningMomentum());
        assertNotNull(profile.learningStability());
        assertNotNull(profile.cognitiveLoad());
    }
}
