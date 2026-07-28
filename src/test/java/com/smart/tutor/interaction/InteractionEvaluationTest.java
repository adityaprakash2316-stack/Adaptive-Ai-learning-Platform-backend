package com.smart.tutor.interaction;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link InteractionEvaluation} (Chapter 10D -- Student Interaction Engine,
 * "Interaction Evaluation Tests" category from the chapter brief's TESTING section).
 *
 * <p>Distinct from {@code InteractionAnalyzerTest}, which verifies the four EVALUATE outcomes are
 * *assigned* correctly by {@link InteractionAnalyzer}. This test verifies the {@link
 * InteractionEvaluation} record itself: its constructor invariants (every component non-null),
 * that it correctly carries the five component scores plus the single rolled-up {@link
 * #overallScore}, and that its nested {@link InteractionEvaluation.CorrectnessLevel} enum exposes
 * exactly the four values named verbatim in the brief's EVALUATE section.
 */
class InteractionEvaluationTest {

    private InteractionScore score(double value) {
        return InteractionScore.of(value);
    }

    private InteractionConfidence confidence(double value) {
        return InteractionConfidence.inferred(value);
    }

    private InteractionEvaluation evaluation() {
        return new InteractionEvaluation(
                InteractionEvaluation.CorrectnessLevel.CORRECT,
                score(1.0),
                confidence(0.8),
                score(0.9),
                score(1.0),
                score(1.0),
                score(0.95));
    }

    @Test
    void correctnessLevelHasExactlyTheFourBriefNamedOutcomes() {
        assertThat(InteractionEvaluation.CorrectnessLevel.values()).containsExactlyInAnyOrder(
                InteractionEvaluation.CorrectnessLevel.CORRECT,
                InteractionEvaluation.CorrectnessLevel.INCORRECT,
                InteractionEvaluation.CorrectnessLevel.PARTIAL,
                InteractionEvaluation.CorrectnessLevel.SKIPPED);
    }

    @Test
    void carriesEveryComponentScoreAndTheOverallScore() {
        InteractionEvaluation evaluation = evaluation();

        assertThat(evaluation.correctness()).isEqualTo(InteractionEvaluation.CorrectnessLevel.CORRECT);
        assertThat(evaluation.accuracyScore().value()).isEqualTo(1.0);
        assertThat(evaluation.confidence().value()).isEqualTo(0.8);
        assertThat(evaluation.engagementScore().value()).isEqualTo(0.9);
        assertThat(evaluation.participationScore().value()).isEqualTo(1.0);
        assertThat(evaluation.completionScore().value()).isEqualTo(1.0);
        assertThat(evaluation.overallScore().value()).isEqualTo(0.95);
    }

    @Test
    void rejectsNullCorrectness() {
        assertThatThrownBy(() -> new InteractionEvaluation(null, score(1.0), confidence(0.8), score(0.9),
                score(1.0), score(1.0), score(0.95)))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNullAccuracyScore() {
        assertThatThrownBy(() -> new InteractionEvaluation(InteractionEvaluation.CorrectnessLevel.CORRECT, null,
                confidence(0.8), score(0.9), score(1.0), score(1.0), score(0.95)))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNullConfidence() {
        assertThatThrownBy(() -> new InteractionEvaluation(InteractionEvaluation.CorrectnessLevel.CORRECT,
                score(1.0), null, score(0.9), score(1.0), score(1.0), score(0.95)))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNullEngagementScore() {
        assertThatThrownBy(() -> new InteractionEvaluation(InteractionEvaluation.CorrectnessLevel.CORRECT,
                score(1.0), confidence(0.8), null, score(1.0), score(1.0), score(0.95)))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNullParticipationScore() {
        assertThatThrownBy(() -> new InteractionEvaluation(InteractionEvaluation.CorrectnessLevel.CORRECT,
                score(1.0), confidence(0.8), score(0.9), null, score(1.0), score(0.95)))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNullCompletionScore() {
        assertThatThrownBy(() -> new InteractionEvaluation(InteractionEvaluation.CorrectnessLevel.CORRECT,
                score(1.0), confidence(0.8), score(0.9), score(1.0), null, score(0.95)))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNullOverallScore() {
        assertThatThrownBy(() -> new InteractionEvaluation(InteractionEvaluation.CorrectnessLevel.CORRECT,
                score(1.0), confidence(0.8), score(0.9), score(1.0), score(1.0), null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void twoEvaluationsWithEqualFieldsAreEqual() {
        assertThat(evaluation()).isEqualTo(evaluation());
    }
}
