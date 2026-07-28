package com.smart.tutor.feedback;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.interaction.InteractionSummary;
import com.smart.tutor.lesson.LessonContent.LessonType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link FeedbackGenerator} (Chapter 10E -- Feedback &amp; Reflection Engine,
 * "Feedback Generator Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies {@link FeedbackGenerator#generate(ReflectionContext, ReflectionProfile)} picks the
 * right {@link FeedbackResult.FeedbackType} for each correctness outcome (and the session-summary
 * / achievement-recognition overrides), and that the worded content it returns is non-blank for
 * every combination -- mirroring {@code LessonRendererTest}'s coverage style from Chapter 10C.
 */
class FeedbackGeneratorTest {

    private final FeedbackGenerator generator = new FeedbackGenerator();

    private ReflectionContext contextWith(InteractionEvaluation.CorrectnessLevel correctness,
                                           int currentExecutionStep, int totalSteps) {
        InteractionScore mid = InteractionScore.of(0.6);
        return new ReflectionContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), mid, mid, mid, correctness, InteractionSummary.of("headline"),
                currentExecutionStep, totalSteps, LessonType.PRACTICE_INSTRUCTION, "lesson-1", null,
                TutorStatus.RUNNING, false, false, 3);
    }

    private ReflectionProfile profileWith(ReflectionState state, List<String> improvementAreas) {
        InteractionScore mid = InteractionScore.of(0.6);
        return new ReflectionProfile(mid, mid, InteractionConfidence.inferred(0.6), mid, mid, 3, 0.5, 0.6, state,
                List.of(), improvementAreas);
    }

    @Test
    void correctAnswerProducesCorrectAnswerFeedbackType() {
        ReflectionContext context = contextWith(InteractionEvaluation.CorrectnessLevel.CORRECT, 3, 10);
        ReflectionProfile profile = profileWith(ReflectionState.PROGRESSING, List.of());

        FeedbackGenerator.GeneratedFeedback generated = generator.generate(context, profile);

        assertThat(generated.type()).isEqualTo(FeedbackResult.FeedbackType.CORRECT_ANSWER_FEEDBACK);
        assertThat(generated.feedbackMessage()).isNotBlank();
        assertThat(generated.motivationMessage()).isNotBlank();
        assertThat(generated.sessionSummary()).isNotBlank();
    }

    @Test
    void incorrectAnswerProducesIncorrectAnswerFeedbackTypeAndHighPriorityRecommendation() {
        ReflectionContext context = contextWith(InteractionEvaluation.CorrectnessLevel.INCORRECT, 3, 10);
        ReflectionProfile profile = profileWith(ReflectionState.DEVELOPING, List.of());

        FeedbackGenerator.GeneratedFeedback generated = generator.generate(context, profile);

        assertThat(generated.type()).isEqualTo(FeedbackResult.FeedbackType.INCORRECT_ANSWER_FEEDBACK);
        assertThat(generated.recommendation().priority()).isEqualTo(FeedbackRecommendation.Priority.HIGH);
    }

    @Test
    void partialAnswerProducesPartialUnderstandingFeedbackTypeAndMediumPriorityRecommendation() {
        ReflectionContext context = contextWith(InteractionEvaluation.CorrectnessLevel.PARTIAL, 3, 10);
        ReflectionProfile profile = profileWith(ReflectionState.PROGRESSING, List.of());

        FeedbackGenerator.GeneratedFeedback generated = generator.generate(context, profile);

        assertThat(generated.type()).isEqualTo(FeedbackResult.FeedbackType.PARTIAL_UNDERSTANDING_FEEDBACK);
        assertThat(generated.recommendation().priority()).isEqualTo(FeedbackRecommendation.Priority.MEDIUM);
    }

    @Test
    void skippedResponseProducesConfidenceFeedbackType() {
        ReflectionContext context = contextWith(InteractionEvaluation.CorrectnessLevel.SKIPPED, 3, 10);
        ReflectionProfile profile = profileWith(ReflectionState.DEVELOPING, List.of());

        FeedbackGenerator.GeneratedFeedback generated = generator.generate(context, profile);

        assertThat(generated.type()).isEqualTo(FeedbackResult.FeedbackType.CONFIDENCE_FEEDBACK);
    }

    @Test
    void completedLessonProducesSessionSummaryTypeRegardlessOfCorrectness() {
        ReflectionContext context = contextWith(InteractionEvaluation.CorrectnessLevel.CORRECT, 10, 10);
        ReflectionProfile profile = profileWith(ReflectionState.PROGRESSING, List.of());

        FeedbackGenerator.GeneratedFeedback generated = generator.generate(context, profile);

        assertThat(generated.type()).isEqualTo(FeedbackResult.FeedbackType.SESSION_SUMMARY);
    }

    @Test
    void excellingStateProducesAchievementRecognitionWhenLessonNotYetComplete() {
        ReflectionContext context = contextWith(InteractionEvaluation.CorrectnessLevel.CORRECT, 3, 10);
        ReflectionProfile profile = profileWith(ReflectionState.EXCELLING, List.of());

        FeedbackGenerator.GeneratedFeedback generated = generator.generate(context, profile);

        assertThat(generated.type()).isEqualTo(FeedbackResult.FeedbackType.ACHIEVEMENT_RECOGNITION);
        assertThat(generated.recommendation().priority()).isEqualTo(FeedbackRecommendation.Priority.LOW);
    }

    @Test
    void feedbackMessageAppendsFirstImprovementAreaWhenPresent() {
        ReflectionContext context = contextWith(InteractionEvaluation.CorrectnessLevel.CORRECT, 3, 10);
        ReflectionProfile profile = profileWith(ReflectionState.PROGRESSING,
                List.of("Review the underlying fundamentals before attempting further practice"));

        FeedbackGenerator.GeneratedFeedback generated = generator.generate(context, profile);

        assertThat(generated.feedbackMessage())
                .contains("Review the underlying fundamentals before attempting further practice");
    }

    @Test
    void sessionSummaryReportsCompletedStepsOutOfTotal() {
        ReflectionContext context = contextWith(InteractionEvaluation.CorrectnessLevel.CORRECT, 4, 10);
        ReflectionProfile profile = profileWith(ReflectionState.PROGRESSING, List.of());

        FeedbackGenerator.GeneratedFeedback generated = generator.generate(context, profile);

        assertThat(generated.sessionSummary()).contains("4").contains("10");
    }
}
