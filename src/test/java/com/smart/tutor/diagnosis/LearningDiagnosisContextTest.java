package com.smart.tutor.diagnosis;

import com.smart.tutor.reasoning.ReasoningConfidence;
import com.smart.tutor.reasoning.ReasoningExplanation;
import com.smart.tutor.reasoning.ReasoningProfile;
import com.smart.tutor.reasoning.ReasoningResult;
import com.smart.tutor.reasoning.ReasoningSummary;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Learning Diagnosis Context tests (Chapter 9C).
 *
 * Mirrors {@code ReasoningContextTest}'s own shape: confirms {@link
 * LearningDiagnosisContext#from(ReasoningResult)} copies every field
 * off a {@link ReasoningResult} (including its embedded {@link
 * ReasoningProfile}) faithfully, and that this is the class's only
 * construction path.
 */
class LearningDiagnosisContextTest {

    private ReasoningResult sampleResult(ReasoningProfile.LearningState state,
                                          ReasoningProfile.MemoryStatus memoryStatus,
                                          boolean reliable) {
        ReasoningSummary summary = ReasoningSummary.of("headline", List.of("highlight"));
        ReasoningConfidence confidence = new ReasoningConfidence(reliable ? 0.9 : 0.2, 0.8, 0.7, 0.6);
        ReasoningExplanation explanation = ReasoningExplanation.empty();
        ReasoningProfile profile = new ReasoningProfile(state,
                0.81, 0.72, 0.63, 0.54, 0.45, 0.36, 0.27, 0.18, 0.09, 0.91, 0.82, memoryStatus);
        return new ReasoningResult("reasoning-ctx-1", 1L, 2L, "ctx-1", summary, confidence,
                state, 0.81, 0.45, 0.36, memoryStatus, explanation, profile, LocalDateTime.now());
    }

    @Test
    void fromCopiesTopLevelReasoningResultFields() {
        ReasoningResult result = sampleResult(ReasoningProfile.LearningState.STABLE,
                ReasoningProfile.MemoryStatus.MODERATE, true);

        LearningDiagnosisContext dc = LearningDiagnosisContext.from(result);

        assertEquals("reasoning-ctx-1", dc.reasoningId());
        assertEquals(1L, dc.studentId());
        assertEquals(2L, dc.sessionId());
        assertEquals("ctx-1", dc.contextId());
        assertEquals(ReasoningProfile.LearningState.STABLE, dc.currentLearningState());
        assertEquals(0.9, dc.reasoningConfidenceOverall(), 1e-9);
        assertTrue(dc.reasoningReliable());
        assertNotNull(dc.generatedAt());
    }

    @Test
    void fromCopiesEveryReasoningProfileFieldOntoContext() {
        ReasoningResult result = sampleResult(ReasoningProfile.LearningState.IMPROVING,
                ReasoningProfile.MemoryStatus.STRONG, true);

        LearningDiagnosisContext dc = LearningDiagnosisContext.from(result);

        assertEquals(0.81, dc.learningStability(), 1e-9);
        assertEquals(0.72, dc.learningConsistency(), 1e-9);
        assertEquals(0.63, dc.reasoningStability(), 1e-9);
        assertEquals(0.54, dc.confidenceStability(), 1e-9);
        assertEquals(0.45, dc.knowledgeReadiness(), 1e-9);
        assertEquals(0.36, dc.cognitiveReadiness(), 1e-9);
        assertEquals(0.82, dc.conceptReadiness(), 1e-9);
        assertEquals(0.27, dc.learningMomentum(), 1e-9);
        assertEquals(0.18, dc.attentionQuality(), 1e-9);
        assertEquals(0.09, dc.memoryUtilization(), 1e-9);
        assertEquals(ReasoningProfile.MemoryStatus.STRONG, dc.memoryStatus());
        assertEquals(0.91, dc.currentCognitiveLoad(), 1e-9);
    }

    @Test
    void fromMarksReasoningUnreliableWhenConfidenceBelowThreshold() {
        ReasoningResult result = sampleResult(ReasoningProfile.LearningState.STRUGGLING,
                ReasoningProfile.MemoryStatus.UNKNOWN, false);

        LearningDiagnosisContext dc = LearningDiagnosisContext.from(result);

        assertFalse(dc.reasoningReliable());
        assertEquals(0.2, dc.reasoningConfidenceOverall(), 1e-9);
        assertEquals(ReasoningProfile.MemoryStatus.UNKNOWN, dc.memoryStatus());
    }
}
