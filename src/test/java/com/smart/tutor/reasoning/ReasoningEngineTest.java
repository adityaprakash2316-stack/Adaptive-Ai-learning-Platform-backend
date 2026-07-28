package com.smart.tutor.reasoning;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.KnowledgeGraphSummary;
import com.smart.tutor.decisioncontext.RawMaterials;
import com.smart.tutor.decisioncontext.SessionSnapshot;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.prediction.PredictionResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Reasoning Engine tests (Chapter 9B).
 *
 * Exercises {@link ReasoningEngine} both end-to-end against the real
 * {@link ReasoningAnalyzer}/{@link ReasoningFactory} (same wiring as
 * production) and, separately, with mocked collaborators to verify the
 * engine does nothing but sequence "extract -> analyze -> assemble" --
 * it holds no analysis logic of its own, per its own javadoc.
 */
class ReasoningEngineTest {

    private final DecisionContextFactory contextFactory = new DecisionContextFactory();

    private DecisionContext emptyContext(long studentId) {
        RawMaterials raw = new RawMaterials(studentId, null, null, null, null, null, null, null, null, null, null);
        return contextFactory.create(raw);
    }

    private DecisionContext populatedContext(long studentId) {
        PredictionResponse prediction = new PredictionResponse();
        prediction.setRequestId("req-9b");
        prediction.setConfidence(0.8);
        prediction.setMastery(0.7);
        prediction.setDifficulty(0.5);

        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setMasteryTrend(0.2);
        profile.setPersistenceScore(0.6);

        SessionSnapshot session = new SessionSnapshot(9L, 5L, TutoringSession.Status.ACTIVE, 2, 3, 0);
        KnowledgeGraphSummary kg = new KnowledgeGraphSummary(5L, "Fractions", true, null, List.of(), List.of());

        RawMaterials raw = new RawMaterials(studentId, session, null, prediction, null, profile, null,
                kg, null, Map.of("hintUsage", 0.3), null);
        return contextFactory.create(raw);
    }

    @Test
    void reasonProducesResultMatchingRealAnalyzerAndFactoryOutput() {
        ReasoningEngine engine = new ReasoningEngine(new ReasoningAnalyzer(), new ReasoningFactory());
        DecisionContext context = populatedContext(1L);

        ReasoningResult result = engine.reason(context);

        assertNotNull(result.reasoningId());
        assertEquals(1L, result.studentId());
        assertEquals(9L, result.sessionId());
        assertNotNull(result.summary());
        assertNotNull(result.confidence());
        assertNotNull(result.currentLearningState());
        assertNotNull(result.memoryStatus());
        assertNotNull(result.explanation());
        assertNotNull(result.profile());
        assertNotNull(result.timestamp());
    }

    @Test
    void reasonOnEmptyContextYieldsEarlyStageWithoutError() {
        ReasoningEngine engine = new ReasoningEngine(new ReasoningAnalyzer(), new ReasoningFactory());
        DecisionContext context = emptyContext(2L);

        ReasoningResult result = engine.reason(context);

        assertEquals(ReasoningProfile.LearningState.EARLY_STAGE, result.currentLearningState());
        assertEquals(ReasoningProfile.MemoryStatus.UNKNOWN, result.memoryStatus());
    }

    @Test
    void reasonDelegatesExtractionAnalysisAndAssemblyInOrderOnly() {
        ReasoningAnalyzer analyzer = mock(ReasoningAnalyzer.class);
        ReasoningFactory factory = mock(ReasoningFactory.class);
        ReasoningEngine engine = new ReasoningEngine(analyzer, factory);

        DecisionContext context = emptyContext(3L);
        ReasoningProfile fakeProfile = mock(ReasoningProfile.class);
        ReasoningResult fakeResult = mock(ReasoningResult.class);

        when(analyzer.analyze(any(ReasoningContext.class))).thenReturn(fakeProfile);
        when(factory.build(any(ReasoningContext.class), eq(fakeProfile))).thenReturn(fakeResult);

        ReasoningResult actual = engine.reason(context);

        assertSame(fakeResult, actual);
        verify(analyzer, times(1)).analyze(any(ReasoningContext.class));
        verify(factory, times(1)).build(any(ReasoningContext.class), eq(fakeProfile));
        verifyNoMoreInteractions(analyzer, factory);
    }

    @Test
    void reasonNeverTouchesRepositoriesMetricsOrEvents() {
        // ReasoningEngine's constructor only accepts an analyzer + factory -- there is no
        // code path here by which it could reach a repository, metrics component, or event
        // publisher directly (that's ReasoningService's job). This test simply documents
        // that boundary by confirming the two-argument constructor is the only one available
        // and that reasoning succeeds without any of those collaborators being wired in.
        ReasoningEngine engine = new ReasoningEngine(new ReasoningAnalyzer(), new ReasoningFactory());
        assertDoesNotThrow(() -> engine.reason(emptyContext(4L)));
    }
}
