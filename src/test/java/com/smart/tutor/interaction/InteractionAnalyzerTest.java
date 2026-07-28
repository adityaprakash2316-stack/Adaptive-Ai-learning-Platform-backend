package com.smart.tutor.interaction;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.lesson.LessonContent.LessonType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link InteractionAnalyzer} (Chapter 10D -- Student Interaction Engine,
 * "Interaction Analyzer Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies the four {@link InteractionEvaluation.CorrectnessLevel} outcomes named in the
 * brief's EVALUATE section, plus the documented default of {@code PARTIAL} when no {@code
 * expectedAnswer} is supplied, and the timing-based engagement/confidence thresholds documented
 * on {@link InteractionAnalyzer} itself.
 */
class InteractionAnalyzerTest {

    private final InteractionAnalyzer analyzer = new InteractionAnalyzer();

    private InteractionContext contextWith(String responseText, boolean skipped, long responseTimeMillis,
                                            String expectedAnswer, Double selfReportedConfidence) {
        return InteractionContext.of("tutor-1", 10L, 20L, 1, LessonType.PRACTICE_INSTRUCTION,
                TutorStatus.RUNNING, responseText, skipped, responseTimeMillis, 1, expectedAnswer,
                selfReportedConfidence, InteractionState.initial());
    }

    @Test
    void correctAnswerIsGradedCorrect() {
        InteractionContext context = contextWith("42", false, 5000L, "42", null);

        InteractionEvaluation evaluation = analyzer.analyze(context);

        assertThat(evaluation.correctness()).isEqualTo(InteractionEvaluation.CorrectnessLevel.CORRECT);
        assertThat(evaluation.accuracyScore().value()).isEqualTo(1.0);
    }

    @Test
    void correctnessComparisonIsCaseInsensitive() {
        InteractionContext context = contextWith("Paris", false, 5000L, "paris", null);

        InteractionEvaluation evaluation = analyzer.analyze(context);

        assertThat(evaluation.correctness()).isEqualTo(InteractionEvaluation.CorrectnessLevel.CORRECT);
    }

    @Test
    void incorrectAnswerIsGradedIncorrect() {
        InteractionContext context = contextWith("41", false, 5000L, "42", null);

        InteractionEvaluation evaluation = analyzer.analyze(context);

        assertThat(evaluation.correctness()).isEqualTo(InteractionEvaluation.CorrectnessLevel.INCORRECT);
        assertThat(evaluation.accuracyScore().value()).isEqualTo(0.0);
    }

    @Test
    void skippedQuestionIsGradedSkipped() {
        InteractionContext context = contextWith("", true, 0L, "42", null);

        InteractionEvaluation evaluation = analyzer.analyze(context);

        assertThat(evaluation.correctness()).isEqualTo(InteractionEvaluation.CorrectnessLevel.SKIPPED);
        assertThat(evaluation.engagementScore().value()).isEqualTo(0.0);
        assertThat(evaluation.participationScore().value()).isEqualTo(0.0);
    }

    @Test
    void noExpectedAnswerDefaultsToPartialWhenResponseGiven() {
        InteractionContext context = contextWith("some open-ended thoughts", false, 5000L, null, null);

        InteractionEvaluation evaluation = analyzer.analyze(context);

        assertThat(evaluation.correctness()).isEqualTo(InteractionEvaluation.CorrectnessLevel.PARTIAL);
        assertThat(evaluation.accuracyScore().value()).isEqualTo(0.5);
    }

    @Test
    void selfReportedConfidenceIsUsedWhenPresent() {
        InteractionContext context = contextWith("42", false, 5000L, "42", 0.8);

        InteractionEvaluation evaluation = analyzer.analyze(context);

        assertThat(evaluation.confidence().value()).isEqualTo(0.8);
        assertThat(evaluation.confidence().source()).isEqualTo(InteractionConfidence.Source.SELF_REPORTED);
    }

    @Test
    void confidenceIsInferredWhenNoSelfReportSupplied() {
        InteractionContext context = contextWith("42", false, 5000L, "42", null);

        InteractionEvaluation evaluation = analyzer.analyze(context);

        assertThat(evaluation.confidence().source()).isEqualTo(InteractionConfidence.Source.INFERRED);
    }

    @Test
    void rushedResponseLowersEngagementScore() {
        InteractionContext rushed = contextWith("42", false, 500L, "42", null);
        InteractionContext thoughtful = contextWith("42", false, 5000L, "42", null);

        double rushedEngagement = analyzer.analyze(rushed).engagementScore().value();
        double thoughtfulEngagement = analyzer.analyze(thoughtful).engagementScore().value();

        assertThat(rushedEngagement).isLessThan(thoughtfulEngagement);
    }

    @Test
    void overallScoreIsWeightedRollUp() {
        InteractionContext context = contextWith("42", false, 5000L, "42", null);

        InteractionEvaluation evaluation = analyzer.analyze(context);

        assertThat(evaluation.overallScore().value()).isGreaterThan(0.0).isLessThanOrEqualTo(1.0);
    }

    @Test
    void explainProducesNonEmptyReasons() {
        InteractionContext context = contextWith("42", false, 5000L, "42", null);
        InteractionEvaluation evaluation = analyzer.analyze(context);

        InteractionExplanation explanation = analyzer.explain(context, evaluation);

        assertThat(explanation.reasons()).isNotEmpty();
    }
}
