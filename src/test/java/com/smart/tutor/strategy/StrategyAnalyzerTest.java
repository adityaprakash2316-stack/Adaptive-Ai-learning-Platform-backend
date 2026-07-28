package com.smart.tutor.strategy;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Strategy Analyzer tests (Chapter 9D).
 *
 * Exercises {@link StrategyAnalyzer#analyze} against fake {@link
 * TeachingStrategy} candidates with known, fixed scores -- confirming
 * the 0.6/0.25/0.15 diagnosisFit/confidenceFactor/consistencyFactor
 * blend documented on the analyzer, that every candidate is evaluated
 * (not just the first/best), and that scores are clamped to [0.0, 1.0].
 */
class StrategyAnalyzerTest {

    private final StrategyAnalyzer analyzer = new StrategyAnalyzer();

    private StrategyContext contextWith(double diagnosisConfidenceOverall, boolean reliable,
                                         double classificationConsistency) {
        return new StrategyContext("diagnosis-1", 1L, 2L, "reasoning-1",
                LearningDiagnosisProfile.LearningStyle.VISUAL,
                LearningDiagnosisProfile.KnowledgeReadinessLevel.MEDIUM,
                LearningDiagnosisProfile.LearningFoundation.MODERATE,
                LearningDiagnosisProfile.RetentionStatus.AVERAGE,
                LearningDiagnosisProfile.ReasoningAbility.AVERAGE,
                LearningDiagnosisProfile.ConfidenceLevel.MEDIUM,
                LearningDiagnosisProfile.MotivationLevel.MEDIUM,
                LearningDiagnosisProfile.LearningMomentumLevel.STABLE,
                LearningDiagnosisProfile.LearningStabilityLevel.MODERATE,
                LearningDiagnosisProfile.CognitiveLoadLevel.MEDIUM,
                diagnosisConfidenceOverall, reliable, classificationConsistency, LocalDateTime.now());
    }

    private TeachingStrategy fakeStrategy(StrategyType type, double score, String rationale) {
        return new TeachingStrategy() {
            @Override
            public StrategyType type() { return type; }
            @Override
            public double score(StrategyContext context) { return score; }
            @Override
            public String rationale(StrategyContext context) { return rationale; }
        };
    }

    @Test
    void analyzeProducesOneEvaluationPerCandidate() {
        StrategyContext context = contextWith(0.8, true, 0.7);
        List<TeachingStrategy> candidates = List.of(
                fakeStrategy(StrategyType.VISUAL_LEARNING, 0.9, "visual rationale"),
                fakeStrategy(StrategyType.CODE_FIRST, 0.4, "code rationale"),
                fakeStrategy(StrategyType.REVISION, 0.1, "revision rationale"));

        StrategyProfile profile = analyzer.analyze(context, candidates);

        assertEquals(3, profile.evaluations().size());
    }

    @Test
    void overallBlendsFitConfidenceAndConsistencyWithDocumentedWeights() {
        // diagnosisFit=0.8, confidenceFactor=0.8, consistencyFactor=0.7
        // overall = 0.6*0.8 + 0.25*0.8 + 0.15*0.7 = 0.48 + 0.2 + 0.105 = 0.785
        StrategyContext context = contextWith(0.8, true, 0.7);
        List<TeachingStrategy> candidates = List.of(fakeStrategy(StrategyType.VISUAL_LEARNING, 0.8, "r"));

        StrategyProfile profile = analyzer.analyze(context, candidates);

        StrategyEvaluation evaluation = profile.evaluations().get(0);
        assertEquals(0.785, evaluation.score().overall(), 1e-9);
        assertEquals(0.8, evaluation.score().diagnosisFit(), 1e-9);
        assertEquals(0.8, evaluation.score().confidenceFactor(), 1e-9);
        assertEquals(0.7, evaluation.score().consistencyFactor(), 1e-9);
    }

    @Test
    void everyCandidateSharesTheSameDiagnosisWideConfidenceAndConsistency() {
        StrategyContext context = contextWith(0.5, true, 0.9);
        List<TeachingStrategy> candidates = List.of(
                fakeStrategy(StrategyType.VISUAL_LEARNING, 0.9, "a"),
                fakeStrategy(StrategyType.THEORY_FIRST, 0.2, "b"));

        StrategyProfile profile = analyzer.analyze(context, candidates);

        for (StrategyEvaluation evaluation : profile.evaluations()) {
            assertEquals(0.5, evaluation.score().confidenceFactor(), 1e-9);
            assertEquals(0.9, evaluation.score().consistencyFactor(), 1e-9);
        }
    }

    @Test
    void scoreAboveOneIsClampedToOne() {
        StrategyContext context = contextWith(1.0, true, 1.0);
        List<TeachingStrategy> candidates = List.of(fakeStrategy(StrategyType.VISUAL_LEARNING, 1.5, "r"));

        StrategyProfile profile = analyzer.analyze(context, candidates);

        StrategyEvaluation evaluation = profile.evaluations().get(0);
        assertEquals(1.0, evaluation.score().diagnosisFit(), 1e-9);
        assertTrue(evaluation.score().overall() <= 1.0);
    }

    @Test
    void scoreBelowZeroIsClampedToZero() {
        StrategyContext context = contextWith(0.0, false, 0.0);
        List<TeachingStrategy> candidates = List.of(fakeStrategy(StrategyType.VISUAL_LEARNING, -0.5, "r"));

        StrategyProfile profile = analyzer.analyze(context, candidates);

        StrategyEvaluation evaluation = profile.evaluations().get(0);
        assertEquals(0.0, evaluation.score().diagnosisFit(), 1e-9);
        assertEquals(0.0, evaluation.score().overall(), 1e-9);
    }

    @Test
    void analyzePreservesEachCandidatesTypeAndRationale() {
        StrategyContext context = contextWith(0.5, true, 0.5);
        List<TeachingStrategy> candidates = List.of(
                fakeStrategy(StrategyType.PRACTICE_FIRST, 0.6, "practice rationale"));

        StrategyProfile profile = analyzer.analyze(context, candidates);

        StrategyEvaluation evaluation = profile.evaluations().get(0);
        assertEquals(StrategyType.PRACTICE_FIRST, evaluation.strategyType());
        assertEquals("practice rationale", evaluation.rationale());
    }

    @Test
    void analyzeWithNoCandidatesReturnsEmptyProfile() {
        StrategyContext context = contextWith(0.5, true, 0.5);

        StrategyProfile profile = analyzer.analyze(context, List.of());

        assertTrue(profile.evaluations().isEmpty());
    }
}
