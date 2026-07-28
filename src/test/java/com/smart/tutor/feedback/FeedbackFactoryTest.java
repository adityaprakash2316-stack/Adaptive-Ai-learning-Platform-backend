package com.smart.tutor.feedback;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.interaction.InteractionSummary;
import com.smart.tutor.lesson.LessonContent.LessonType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link FeedbackFactory} (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Not explicitly named in the chapter brief's TESTING section list, but this class is the
 * single assembly call site {@link FeedbackResult}'s own docs forecast, so it gets the same
 * dedicated coverage {@code ExecutionFactoryTest} and {@code PlanningFactoryTest} give their own
 * chapters' factories. Verifies {@link FeedbackFactory#build} assembles every {@link
 * FeedbackResult} field from the given {@link ReflectionContext}/{@link FeedbackEngine.Outcome},
 * computes {@link FeedbackConfidence} from data completeness and signal agreement, and that
 * {@link FeedbackFactory#buildExplanation} surfaces the {@code FEEDBACK_LOW_DATA_COMPLETENESS}
 * and {@code FEEDBACK_SIGNAL_DISAGREEMENT} findings only when their respective conditions hold.
 */
class FeedbackFactoryTest {

    private final FeedbackFactory factory = new FeedbackFactory();

    private ReflectionContext context(int responsesRecorded) {
        InteractionScore mid = InteractionScore.of(0.6);
        return new ReflectionContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), mid, mid, mid, InteractionEvaluation.CorrectnessLevel.CORRECT,
                InteractionSummary.of("headline"), 3, 10, LessonType.PRACTICE_INSTRUCTION, "lesson-1", null,
                TutorStatus.RUNNING, false, false, responsesRecorded);
    }

    private ReflectionProfile profile(double accuracyValue, double engagementValue, double confidenceValue) {
        InteractionScore accuracy = InteractionScore.of(accuracyValue);
        InteractionScore engagement = InteractionScore.of(engagementValue);
        InteractionConfidence confidence = InteractionConfidence.inferred(confidenceValue);
        InteractionScore mid = InteractionScore.of(0.6);
        return new ReflectionProfile(mid, accuracy, confidence, mid, engagement, 3, 0.5, 0.6,
                ReflectionState.PROGRESSING, List.of("Strong participation"), List.of("Explain base cases"));
    }

    private FeedbackEngine.Outcome outcome(ReflectionProfile profile) {
        FeedbackGenerator.GeneratedFeedback generated = new FeedbackGenerator.GeneratedFeedback(
                FeedbackResult.FeedbackType.CORRECT_ANSWER_FEEDBACK, "message", "motivation",
                FeedbackRecommendation.of("recommendation", "rationale", FeedbackRecommendation.Priority.LOW),
                "session summary");
        ReflectionSummary summary = ReflectionSummary.of("headline", List.of("highlight"));
        return new FeedbackEngine.Outcome(profile, summary, generated);
    }

    @Test
    void buildAssemblesFeedbackResultFromContextAndOutcome() {
        ReflectionContext context = context(5);
        ReflectionProfile profile = profile(0.9, 0.9, 0.9);
        FeedbackEngine.Outcome outcome = outcome(profile);

        FeedbackResult result = factory.build(context, outcome);

        assertThat(result.feedbackId()).isEqualTo("feedback-tutor-1-interaction-1");
        assertThat(result.feedbackMessage()).isEqualTo("message");
        assertThat(result.feedbackType()).isEqualTo(FeedbackResult.FeedbackType.CORRECT_ANSWER_FEEDBACK);
        assertThat(result.reflectionSummary()).isEqualTo(outcome.summary());
        assertThat(result.motivationMessage()).isEqualTo("motivation");
        assertThat(result.strengths()).containsExactly("Strong participation");
        assertThat(result.improvementAreas()).containsExactly("Explain base cases");
        assertThat(result.nextRecommendation().recommendation()).isEqualTo("recommendation");
        assertThat(result.sessionSummary()).isEqualTo("session summary");
        assertThat(result.studentId()).isEqualTo(10L);
        assertThat(result.sessionId()).isEqualTo(20L);
        assertThat(result.timestamp()).isNotNull();
    }

    @Test
    void buildFeedbackIdIsDeterministicPerSessionAndInteraction() {
        ReflectionContext context = context(5);
        ReflectionProfile profile = profile(0.9, 0.9, 0.9);

        FeedbackResult first = factory.build(context, outcome(profile));
        FeedbackResult second = factory.build(context, outcome(profile));

        assertThat(first.feedbackId()).isEqualTo(second.feedbackId());
    }

    @Test
    void buildComputesFullConfidenceWithEnoughResponsesAndAgreeingSignals() {
        ReflectionContext context = context(5);
        ReflectionProfile profile = profile(0.9, 0.9, 0.9);

        FeedbackResult result = factory.build(context, outcome(profile));

        assertThat(result.feedbackConfidence().dataCompleteness()).isEqualTo(1.0);
        assertThat(result.feedbackConfidence().signalAgreement()).isEqualTo(1.0);
        assertThat(result.feedbackConfidence().overall()).isEqualTo(1.0);
        assertThat(result.feedbackConfidence().isReliable()).isTrue();
    }

    @Test
    void buildReducesDataCompletenessBelowMinimumResponseThreshold() {
        ReflectionContext context = context(1);
        ReflectionProfile profile = profile(0.9, 0.9, 0.9);

        FeedbackResult result = factory.build(context, outcome(profile));

        assertThat(result.feedbackConfidence().dataCompleteness()).isEqualTo(1.0 / 3.0);
    }

    @Test
    void buildReducesSignalAgreementWhenBandsDisagree() {
        ReflectionContext context = context(5);
        ReflectionProfile profile = profile(0.9, 0.1, 0.9);

        FeedbackResult result = factory.build(context, outcome(profile));

        assertThat(result.feedbackConfidence().signalAgreement()).isEqualTo(0.5);
    }

    @Test
    void buildRejectsNullContext() {
        assertThatThrownBy(() -> factory.build(null, outcome(profile(0.9, 0.9, 0.9))))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void buildRejectsNullOutcome() {
        assertThatThrownBy(() -> factory.build(context(5), null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void buildExplanationAlwaysIncludesFeedbackGeneratedFinding() {
        ReflectionContext context = context(5);
        ReflectionProfile profile = profile(0.9, 0.9, 0.9);

        FeedbackExplanation explanation = factory.buildExplanation(context, outcome(profile));

        assertThat(explanation.findings())
                .extracting(DecisionReason::code)
                .contains("FEEDBACK_GENERATED");
        assertThat(explanation.warningCount()).isZero();
    }

    @Test
    void buildExplanationFlagsLowDataCompletenessBelowThreshold() {
        ReflectionContext context = context(1);
        ReflectionProfile profile = profile(0.9, 0.9, 0.9);

        FeedbackExplanation explanation = factory.buildExplanation(context, outcome(profile));

        assertThat(explanation.findings())
                .extracting(DecisionReason::code)
                .contains("FEEDBACK_LOW_DATA_COMPLETENESS");
    }

    @Test
    void buildExplanationOmitsLowDataCompletenessAtOrAboveThreshold() {
        ReflectionContext context = context(3);
        ReflectionProfile profile = profile(0.9, 0.9, 0.9);

        FeedbackExplanation explanation = factory.buildExplanation(context, outcome(profile));

        assertThat(explanation.findings())
                .extracting(DecisionReason::code)
                .doesNotContain("FEEDBACK_LOW_DATA_COMPLETENESS");
    }

    @Test
    void buildExplanationFlagsSignalDisagreementWhenBandsDiffer() {
        ReflectionContext context = context(5);
        ReflectionProfile profile = profile(0.9, 0.1, 0.9);

        FeedbackExplanation explanation = factory.buildExplanation(context, outcome(profile));

        assertThat(explanation.findings())
                .extracting(DecisionReason::code)
                .contains("FEEDBACK_SIGNAL_DISAGREEMENT");
        assertThat(explanation.warningCount()).isEqualTo(1);
    }

    @Test
    void buildExplanationOmitsSignalDisagreementWhenBandsAgree() {
        ReflectionContext context = context(5);
        ReflectionProfile profile = profile(0.9, 0.9, 0.9);

        FeedbackExplanation explanation = factory.buildExplanation(context, outcome(profile));

        assertThat(explanation.findings())
                .extracting(DecisionReason::code)
                .doesNotContain("FEEDBACK_SIGNAL_DISAGREEMENT");
    }

    @Test
    void buildExplanationRejectsNullContext() {
        assertThatThrownBy(() -> factory.buildExplanation(null, outcome(profile(0.9, 0.9, 0.9))))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void buildExplanationRejectsNullOutcome() {
        assertThatThrownBy(() -> factory.buildExplanation(context(5), null))
                .isInstanceOf(NullPointerException.class);
    }
}
