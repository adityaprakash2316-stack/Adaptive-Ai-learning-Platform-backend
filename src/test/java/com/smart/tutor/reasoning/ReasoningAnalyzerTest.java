package com.smart.tutor.reasoning;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReasoningAnalyzerTest {

    private final ReasoningAnalyzer analyzer = new ReasoningAnalyzer();

    @Test
    void emptyContextYieldsEarlyStageAndUnknownMemory() {
        ReasoningContext rc = new ReasoningContext(null, 1L, null, null, null, false, false,
                null, null, null, null, null, null, null, null, null, false, false, false,
                null, null, 0, 0, 0, 0, LocalDateTime.now());

        ReasoningProfile profile = analyzer.analyze(rc);

        assertEquals(ReasoningProfile.LearningState.EARLY_STAGE, profile.currentLearningState());
        assertEquals(ReasoningProfile.MemoryStatus.UNKNOWN, profile.memoryStatus());
        assertEquals(0.0, profile.memoryUtilization(), 1e-9);
    }

    @Test
    void lowMasteryWithHighHintDependencyIsStruggling() {
        ReasoningContext rc = new ReasoningContext(null, 1L, 2L, 0.2, 0.7, false, true,
                null, null, null, null, 0.8, null, null, null, null, false, false, false,
                null, null, 0, 0, 3, 4, LocalDateTime.now());

        ReasoningProfile profile = analyzer.analyze(rc);

        assertEquals(ReasoningProfile.LearningState.STRUGGLING, profile.currentLearningState());
        assertTrue(profile.currentCognitiveLoad() > 0.5);
    }

    @Test
    void positiveMasteryTrendIsImproving() {
        ReasoningContext rc = new ReasoningContext(null, 1L, 2L, 0.6, 0.8, false, true,
                null, null, null, null, null, null, 0.5, null, null, false, false, false,
                null, null, 0, 0, 0, 0, LocalDateTime.now());

        ReasoningProfile profile = analyzer.analyze(rc);
        assertEquals(ReasoningProfile.LearningState.IMPROVING, profile.currentLearningState());
    }

    @Test
    void negativeMasteryTrendIsDeclining() {
        ReasoningContext rc = new ReasoningContext(null, 1L, 2L, 0.6, 0.8, false, true,
                null, null, null, null, null, null, -0.5, null, null, false, false, false,
                null, null, 0, 0, 0, 0, LocalDateTime.now());

        ReasoningProfile profile = analyzer.analyze(rc);
        assertEquals(ReasoningProfile.LearningState.DECLINING, profile.currentLearningState());
    }

    @Test
    void smallTrendNoiseIsTreatedAsStable() {
        ReasoningContext rc = new ReasoningContext(null, 1L, 2L, 0.6, 0.8, false, true,
                null, null, null, null, null, null, 0.05, null, null, false, false, false,
                null, null, 0, 0, 0, 0, LocalDateTime.now());

        ReasoningProfile profile = analyzer.analyze(rc);
        assertEquals(ReasoningProfile.LearningState.STABLE, profile.currentLearningState());
    }

    @Test
    void memoryUtilizationZeroWhenNoMemoryContextEvenWithRetentionScore() {
        ReasoningContext rc = new ReasoningContext(null, 1L, null, null, null, false, false,
                null, 0.9, null, null, null, null, null, null, null, false, false, false,
                null, null, 0, 0, 0, 0, LocalDateTime.now());

        ReasoningProfile profile = analyzer.analyze(rc);
        assertEquals(0.0, profile.memoryUtilization(), 1e-9);
        assertEquals(ReasoningProfile.MemoryStatus.UNKNOWN, profile.memoryStatus());
    }

    @Test
    void highRetentionWithMemoryContextIsStrongMemoryStatus() {
        ReasoningContext rc = new ReasoningContext(null, 1L, null, null, null, false, false,
                null, 0.9, null, null, null, null, null, null, null, true, false, false,
                null, null, 0, 0, 0, 0, LocalDateTime.now());

        ReasoningProfile profile = analyzer.analyze(rc);
        assertEquals(0.9, profile.memoryUtilization(), 1e-9);
        assertEquals(ReasoningProfile.MemoryStatus.STRONG, profile.memoryStatus());
    }

    @Test
    void satisfiedPrerequisitesAndHighMasteryYieldHighKnowledgeReadiness() {
        ReasoningContext rc = new ReasoningContext(null, 1L, null, 0.9, null, false, false,
                null, null, null, null, null, null, null, null, null, false, true, true,
                5L, null, 0, 0, 0, 0, LocalDateTime.now());

        ReasoningProfile profile = analyzer.analyze(rc);
        assertTrue(profile.knowledgeReadiness() > 0.9);
        assertTrue(profile.conceptReadiness() > 0.9);
    }

    @Test
    void missingKnowledgeGraphYieldsZeroPrerequisiteComponent() {
        ReasoningContext rc = new ReasoningContext(null, 1L, null, 0.9, null, false, false,
                null, null, null, null, null, null, null, null, null, false, false, false,
                null, null, 0, 0, 0, 0, LocalDateTime.now());

        ReasoningProfile profile = analyzer.analyze(rc);
        // knowledgeReadiness = average(prerequisiteComponent=0.0, masteryComponent=0.9) = 0.45
        assertEquals(0.45, profile.knowledgeReadiness(), 1e-9);
        // conceptReadiness = 0.0 since currentConceptId is null
        assertEquals(0.0, profile.conceptReadiness(), 1e-9);
    }

    @Test
    void allScoresStayWithinZeroToOneBounds() {
        ReasoningContext rc = new ReasoningContext(null, 1L, 2L, 1.0, 1.0, true, true,
                1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, true, true, true,
                5L, "HARD", 10, 100, 3, 20, LocalDateTime.now());

        ReasoningProfile profile = analyzer.analyze(rc);

        assertBounded(profile.learningStability());
        assertBounded(profile.learningConsistency());
        assertBounded(profile.reasoningStability());
        assertBounded(profile.confidenceStability());
        assertBounded(profile.knowledgeReadiness());
        assertBounded(profile.cognitiveReadiness());
        assertBounded(profile.learningMomentum());
        assertBounded(profile.attentionQuality());
        assertBounded(profile.memoryUtilization());
        assertBounded(profile.currentCognitiveLoad());
        assertBounded(profile.conceptReadiness());
    }

    private void assertBounded(double v) {
        assertTrue(v >= 0.0 && v <= 1.0, "value " + v + " out of [0,1] bounds");
    }
}
