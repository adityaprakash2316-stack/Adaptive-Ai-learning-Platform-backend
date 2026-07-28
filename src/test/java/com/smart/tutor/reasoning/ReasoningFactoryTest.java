package com.smart.tutor.reasoning;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Reasoning Factory tests (Chapter 9B).
 *
 * Verifies {@link ReasoningFactory#build} assembles confidence, summary,
 * and explanation correctly around a given {@link ReasoningContext}/
 * {@link ReasoningProfile} pair -- using the real {@link ReasoningAnalyzer}
 * to produce realistic profiles rather than hand-rolling every field
 * combination, since the factory's own logic is what's under test here.
 */
class ReasoningFactoryTest {

    private final ReasoningAnalyzer analyzer = new ReasoningAnalyzer();
    private final ReasoningFactory factory = new ReasoningFactory();

    @Test
    void buildOnEmptyContextYieldsLowConfidenceAndWarningFindings() {
        ReasoningContext rc = new ReasoningContext(null, 1L, null, null, null, false, false,
                null, null, null, null, null, null, null, null, null, false, false, false,
                null, null, 0, 0, 0, 0, LocalDateTime.now());
        ReasoningProfile profile = analyzer.analyze(rc);

        ReasoningResult result = factory.build(rc, profile);

        assertNotNull(result.reasoningId());
        assertEquals(1L, result.studentId());
        assertNull(result.sessionId());
        assertTrue(result.confidence().dataCompleteness() < 0.5);
        assertFalse(result.confidence().isReliable());
        assertTrue(result.explanation().findings().stream()
                .anyMatch(f -> f.code().equals("REASONING_NO_LEARNING_PROFILE")));
        assertTrue(result.explanation().findings().stream()
                .anyMatch(f -> f.code().equals("REASONING_NO_MEMORY_CONTEXT")));
        assertTrue(result.explanation().findings().stream()
                .anyMatch(f -> f.code().equals("REASONING_NO_KNOWLEDGE_GRAPH")));
    }

    @Test
    void buildOnFullyPopulatedContextYieldsHigherDataCompleteness() {
        ReasoningContext rc = new ReasoningContext("ctx-1", 2L, 3L, 0.7, 0.8, true, true,
                0.5, 0.6, 0.1, 0.1, 0.2, 0.3, 0.2, 0.65, 0.4, true, true, true,
                7L, "MEDIUM", 5, 4, 1, 2, LocalDateTime.now());
        ReasoningProfile profile = analyzer.analyze(rc);

        ReasoningResult result = factory.build(rc, profile);

        assertEquals(1.0, result.confidence().dataCompleteness(), 1e-9);
        assertEquals(profile.currentLearningState(), result.currentLearningState());
        assertEquals(profile.memoryStatus(), result.memoryStatus());
        assertTrue(result.summary().headline().contains("Student 2"));
        assertFalse(result.summary().highlights().isEmpty());
    }

    @Test
    void buildFlagsHighHintDependencyAsWarning() {
        ReasoningContext rc = new ReasoningContext(null, 1L, 2L, 0.5, 0.8, false, true,
                null, null, null, null, 0.8, null, null, null, null, false, false, false,
                null, null, 0, 0, 0, 0, LocalDateTime.now());
        ReasoningProfile profile = analyzer.analyze(rc);

        ReasoningResult result = factory.build(rc, profile);

        assertTrue(result.explanation().findings().stream()
                .anyMatch(f -> f.code().equals("REASONING_HIGH_HINT_DEPENDENCY")));
    }

    @Test
    void buildFlagsStrugglingStateAsCriticalFinding() {
        ReasoningContext rc = new ReasoningContext(null, 1L, 2L, 0.2, 0.7, false, true,
                null, null, null, null, 0.8, null, null, null, null, false, false, false,
                null, null, 0, 0, 3, 4, LocalDateTime.now());
        ReasoningProfile profile = analyzer.analyze(rc);
        assertEquals(ReasoningProfile.LearningState.STRUGGLING, profile.currentLearningState());

        ReasoningResult result = factory.build(rc, profile);

        assertTrue(result.explanation().findings().stream()
                .anyMatch(f -> f.code().equals("REASONING_STRUGGLING")
                        && f.severity() == com.smart.tutor.decisioncontext.DecisionReason.Severity.CRITICAL));
    }

    @Test
    void buildProducesDistinctReasoningIdsAcrossCalls() {
        ReasoningContext rc = new ReasoningContext(null, 1L, null, null, null, false, false,
                null, null, null, null, null, null, null, null, null, false, false, false,
                null, null, 0, 0, 0, 0, LocalDateTime.now());
        ReasoningProfile profile = analyzer.analyze(rc);

        ReasoningResult first = factory.build(rc, profile);
        ReasoningResult second = factory.build(rc, profile);

        assertNotEquals(first.reasoningId(), second.reasoningId());
    }
}
