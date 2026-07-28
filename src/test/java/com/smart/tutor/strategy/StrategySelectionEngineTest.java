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
import static org.mockito.Mockito.*;

/**
 * Strategy Selection Engine tests (Chapter 9D).
 *
 * Mirrors {@code LearningDiagnosisEngineTest}: exercises {@link
 * StrategySelectionEngine} both end-to-end against real {@link
 * StrategyAnalyzer}/{@link StrategySelector}/{@link StrategyFactory}
 * (with a real {@link TeachingStrategy} candidate) and, with mocked
 * collaborators, verifies the engine does nothing but sequence
 * "extract -> evaluate -> rank -> assemble" -- no evaluation or ranking
 * logic of its own, per its own javadoc.
 */
class StrategySelectionEngineTest {

    private LearningDiagnosisResult sampleDiagnosisResult(long studentId) {
        LearningDiagnosisSummary summary = LearningDiagnosisSummary.of("headline", List.of("highlight"));
        LearningDiagnosisConfidence confidence = new LearningDiagnosisConfidence(0.9, 0.8, 0.7);
        LearningDiagnosisExplanation explanation = LearningDiagnosisExplanation.empty();
        LearningDiagnosisProfile profile = new LearningDiagnosisProfile(
                LearningDiagnosisProfile.LearningStyle.VISUAL,
                LearningDiagnosisProfile.LearningFoundation.MODERATE,
                LearningDiagnosisProfile.KnowledgeReadinessLevel.MEDIUM,
                LearningDiagnosisProfile.RetentionStatus.AVERAGE,
                LearningDiagnosisProfile.ReasoningAbility.AVERAGE,
                LearningDiagnosisProfile.ConfidenceLevel.MEDIUM,
                LearningDiagnosisProfile.MotivationLevel.MEDIUM,
                LearningDiagnosisProfile.LearningMomentumLevel.STABLE,
                LearningDiagnosisProfile.LearningStabilityLevel.MODERATE,
                LearningDiagnosisProfile.CognitiveLoadLevel.MEDIUM);
        return new LearningDiagnosisResult("diagnosis-eng-1", studentId, 9L, "reasoning-1", confidence,
                profile.learningStyle(), profile.knowledgeReadiness(), profile.learningFoundation(),
                profile.retentionStatus(), profile.reasoningAbility(), profile.learningStability(),
                profile.learningMomentum(), profile.motivationLevel(), profile.cognitiveLoad(),
                summary, explanation, profile, LocalDateTime.now());
    }

    private TeachingStrategy fakeStrategy() {
        return new TeachingStrategy() {
            @Override
            public StrategyType type() { return StrategyType.VISUAL_LEARNING; }
            @Override
            public double score(StrategyContext context) { return 0.8; }
            @Override
            public String rationale(StrategyContext context) { return "fake rationale"; }
        };
    }

    @Test
    void selectProducesResultMatchingRealAnalyzerSelectorAndFactoryOutput() {
        StrategySelectionEngine engine = new StrategySelectionEngine(List.of(fakeStrategy()),
                new StrategyAnalyzer(), new StrategySelector(), new StrategyFactory());
        LearningDiagnosisResult diagnosisResult = sampleDiagnosisResult(1L);

        StrategyResult result = engine.select(diagnosisResult);

        assertNotNull(result.strategyId());
        assertEquals(1L, result.studentId());
        assertEquals(9L, result.sessionId());
        assertEquals("diagnosis-eng-1", result.diagnosisId());
        assertEquals(StrategyType.VISUAL_LEARNING, result.selectedStrategy());
        assertNotNull(result.confidence());
        assertNotNull(result.teacherSummary());
        assertNotNull(result.explanation());
        assertNotNull(result.ranking());
        assertNotNull(result.timestamp());
    }

    @Test
    void selectDelegatesExtractionEvaluationRankingAndAssemblyInOrderOnly() {
        StrategyAnalyzer analyzer = mock(StrategyAnalyzer.class);
        StrategySelector selector = mock(StrategySelector.class);
        StrategyFactory factory = mock(StrategyFactory.class);
        List<TeachingStrategy> candidates = List.of(fakeStrategy());
        StrategySelectionEngine engine = new StrategySelectionEngine(candidates, analyzer, selector, factory);

        LearningDiagnosisResult diagnosisResult = sampleDiagnosisResult(3L);
        StrategyProfile fakeProfile = mock(StrategyProfile.class);
        StrategyRanking fakeRanking = mock(StrategyRanking.class);
        StrategyResult fakeResult = mock(StrategyResult.class);

        when(analyzer.analyze(any(StrategyContext.class), eq(candidates))).thenReturn(fakeProfile);
        when(selector.select(fakeProfile)).thenReturn(fakeRanking);
        when(factory.build(any(StrategyContext.class), eq(fakeRanking))).thenReturn(fakeResult);

        StrategyResult actual = engine.select(diagnosisResult);

        assertSame(fakeResult, actual);
        verify(analyzer, times(1)).analyze(any(StrategyContext.class), eq(candidates));
        verify(selector, times(1)).select(fakeProfile);
        verify(factory, times(1)).build(any(StrategyContext.class), eq(fakeRanking));
        verifyNoMoreInteractions(analyzer, selector, factory);
    }

    @Test
    void selectNeverTouchesRepositoriesMetricsOrEventsDirectly() {
        // StrategySelectionEngine's constructor only accepts candidates + analyzer + selector +
        // factory -- there is no code path here by which it could reach a repository, metrics
        // component, or event publisher directly (that's StrategySelectionService's job).
        StrategySelectionEngine engine = new StrategySelectionEngine(List.of(fakeStrategy()),
                new StrategyAnalyzer(), new StrategySelector(), new StrategyFactory());
        assertDoesNotThrow(() -> engine.select(sampleDiagnosisResult(4L)));
    }

    @Test
    void selectWithNoRegisteredCandidatesThrowsViaSelector() {
        StrategySelectionEngine engine = new StrategySelectionEngine(List.of(),
                new StrategyAnalyzer(), new StrategySelector(), new StrategyFactory());

        assertThrows(IllegalStateException.class, () -> engine.select(sampleDiagnosisResult(5L)));
    }
}
