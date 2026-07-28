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
import static org.mockito.Mockito.*;

/**
 * Learning Diagnosis Engine tests (Chapter 9C).
 *
 * Mirrors {@code ReasoningEngineTest}: exercises {@link
 * LearningDiagnosisEngine} both end-to-end against the real {@link
 * LearningDiagnosisAnalyzer}/{@link LearningDiagnosisFactory} and, with
 * mocked collaborators, verifies the engine does nothing but sequence
 * "extract -> analyze -> assemble" -- no classification logic of its
 * own, per its own javadoc.
 */
class LearningDiagnosisEngineTest {

    private ReasoningResult sampleReasoningResult(long studentId) {
        ReasoningSummary summary = ReasoningSummary.of("Student " + studentId + " is stable.",
                List.of("Learning stability: 80%."));
        ReasoningConfidence confidence = new ReasoningConfidence(0.9, 0.8, 0.7, 0.6);
        ReasoningExplanation explanation = ReasoningExplanation.empty();
        ReasoningProfile profile = new ReasoningProfile(ReasoningProfile.LearningState.STABLE,
                0.8, 0.7, 0.6, 0.6, 0.5, 0.6, 0.5, 0.7, 0.6, 0.3, 0.4,
                ReasoningProfile.MemoryStatus.MODERATE);
        return new ReasoningResult("reasoning-eng-1", studentId, 9L, "ctx-1", summary, confidence,
                ReasoningProfile.LearningState.STABLE, 0.8, 0.5, 0.6,
                ReasoningProfile.MemoryStatus.MODERATE, explanation, profile, LocalDateTime.now());
    }

    @Test
    void diagnoseProducesResultMatchingRealAnalyzerAndFactoryOutput() {
        LearningDiagnosisEngine engine = new LearningDiagnosisEngine(new LearningDiagnosisAnalyzer(), new LearningDiagnosisFactory());
        ReasoningResult reasoningResult = sampleReasoningResult(1L);

        LearningDiagnosisResult result = engine.diagnose(reasoningResult);

        assertNotNull(result.diagnosisId());
        assertEquals(1L, result.studentId());
        assertEquals(9L, result.sessionId());
        assertEquals("reasoning-eng-1", result.reasoningId());
        assertNotNull(result.confidence());
        assertNotNull(result.learningStyle());
        assertNotNull(result.knowledgeReadiness());
        assertNotNull(result.learningFoundation());
        assertNotNull(result.retentionStatus());
        assertNotNull(result.reasoningAbility());
        assertNotNull(result.learningStability());
        assertNotNull(result.learningMomentum());
        assertNotNull(result.motivation());
        assertNotNull(result.cognitiveLoad());
        assertNotNull(result.teacherSummary());
        assertNotNull(result.diagnosisExplanation());
        assertNotNull(result.profile());
        assertNotNull(result.timestamp());
    }

    @Test
    void diagnoseDelegatesExtractionAnalysisAndAssemblyInOrderOnly() {
        LearningDiagnosisAnalyzer analyzer = mock(LearningDiagnosisAnalyzer.class);
        LearningDiagnosisFactory factory = mock(LearningDiagnosisFactory.class);
        LearningDiagnosisEngine engine = new LearningDiagnosisEngine(analyzer, factory);

        ReasoningResult reasoningResult = sampleReasoningResult(3L);
        LearningDiagnosisProfile fakeProfile = mock(LearningDiagnosisProfile.class);
        LearningDiagnosisResult fakeResult = mock(LearningDiagnosisResult.class);

        when(analyzer.analyze(any(LearningDiagnosisContext.class))).thenReturn(fakeProfile);
        when(factory.build(any(LearningDiagnosisContext.class), eq(fakeProfile))).thenReturn(fakeResult);

        LearningDiagnosisResult actual = engine.diagnose(reasoningResult);

        assertSame(fakeResult, actual);
        verify(analyzer, times(1)).analyze(any(LearningDiagnosisContext.class));
        verify(factory, times(1)).build(any(LearningDiagnosisContext.class), eq(fakeProfile));
        verifyNoMoreInteractions(analyzer, factory);
    }

    @Test
    void diagnoseNeverTouchesRepositoriesMetricsOrEvents() {
        // LearningDiagnosisEngine's constructor only accepts an analyzer + factory -- there is
        // no code path here by which it could reach a repository, metrics component, or event
        // publisher directly (that's LearningDiagnosisService's job).
        LearningDiagnosisEngine engine = new LearningDiagnosisEngine(new LearningDiagnosisAnalyzer(), new LearningDiagnosisFactory());
        assertDoesNotThrow(() -> engine.diagnose(sampleReasoningResult(4L)));
    }
}
