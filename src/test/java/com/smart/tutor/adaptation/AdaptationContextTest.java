package com.smart.tutor.adaptation;

import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.execution.ExecutionConfidence;
import com.smart.tutor.execution.ExecutionExplanation;
import com.smart.tutor.execution.ExecutionPlan;
import com.smart.tutor.execution.ExecutionSummary;
import com.smart.tutor.execution.ExecutionValidation;
import com.smart.tutor.feedback.FeedbackConfidence;
import com.smart.tutor.feedback.FeedbackRecommendation;
import com.smart.tutor.feedback.FeedbackResult;
import com.smart.tutor.feedback.ReflectionSummary;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionResult;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.interaction.InteractionSummary;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AdaptationContextTest {

    private AdaptationContext context() {
        InteractionScore mid = InteractionScore.of(0.6);
        return new AdaptationContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), InteractionEvaluation.CorrectnessLevel.CORRECT,
                "feedback-1", new FeedbackConfidence(0.8, 1.0, 1.0), List.of("strength"), List.of("weakness"),
                10, 5, 0.5, 6, 4, 3, TutorStatus.RUNNING, 15L);
    }

    @Test
    void rejectsNullRequiredFields() {
        assertThatThrownBy(() -> new AdaptationContext(null, 10L, 20L, "interaction-1", InteractionScore.of(0.6),
                InteractionScore.of(0.6), InteractionConfidence.inferred(0.6),
                InteractionEvaluation.CorrectnessLevel.CORRECT, "feedback-1", new FeedbackConfidence(0.8, 1.0, 1.0),
                List.of(), List.of(), 10, 5, 0.5, 6, 4, 3, TutorStatus.RUNNING, 15L))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNegativeCounts() {
        assertThatThrownBy(() -> new AdaptationContext("tutor-1", 10L, 20L, "interaction-1", InteractionScore.of(0.6),
                InteractionScore.of(0.6), InteractionConfidence.inferred(0.6),
                InteractionEvaluation.CorrectnessLevel.CORRECT, "feedback-1", new FeedbackConfidence(0.8, 1.0, 1.0),
                List.of(), List.of(), -1, 5, 0.5, 6, 4, 3, TutorStatus.RUNNING, 15L))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void clampsCompletionFractionIntoZeroToOneRange() {
        InteractionScore mid = InteractionScore.of(0.6);
        AdaptationContext context = new AdaptationContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), InteractionEvaluation.CorrectnessLevel.CORRECT,
                "feedback-1", new FeedbackConfidence(0.8, 1.0, 1.0), List.of(), List.of(),
                10, 5, 1.5, 6, 4, 3, TutorStatus.RUNNING, 15L);

        assertThat(context.completionFraction()).isEqualTo(1.0);
    }

    @Test
    void copiesFeedbackStrengthsAndImprovementAreasDefensively() {
        assertThat(context().feedbackStrengths()).containsExactly("strength");
        assertThat(context().feedbackImprovementAreas()).containsExactly("weakness");
    }

    @Test
    void fromCopiesFieldsFromSourceObjects() {
        LocalDateTime now = LocalDateTime.now();
        ExecutionPlan plan = new ExecutionPlan("plan-1", "blueprint-1", 10L, 20L, List.of(), List.of(),
                new ExecutionConfidence(0.8, 0.8, 0.8), ExecutionSummary.of("headline", List.of()),
                ExecutionExplanation.of(List.of()), ExecutionValidation.validate(List.of()), 30, now);
        TutorContext tutorContext = TutorContext.from(plan);
        TutorSession session = TutorSession.create(tutorContext);

        InteractionResult interactionResult = new InteractionResult("interaction-1", InteractionScore.of(0.6),
                InteractionScore.of(0.6), InteractionConfidence.inferred(0.6), InteractionScore.of(0.6),
                InteractionScore.of(0.6), InteractionScore.of(0.6), InteractionEvaluation.CorrectnessLevel.CORRECT,
                3, null, InteractionSummary.of("headline"), now, 10L, 20L);

        FeedbackResult feedbackResult = FeedbackResult.of("feedback-1", "message",
                FeedbackResult.FeedbackType.CORRECT_ANSWER_FEEDBACK, ReflectionSummary.of("headline", List.of()),
                "motivation", List.of("strength"), List.of("weakness"),
                FeedbackRecommendation.of("recommendation", "rationale", FeedbackRecommendation.Priority.LOW),
                "session summary", new FeedbackConfidence(0.8, 1.0, 1.0), 10L, 20L);

        AdaptationContext context = AdaptationContext.from(session, interactionResult, feedbackResult, plan,
                List.of(), List.of());

        assertThat(context.tutorSessionId()).isEqualTo(session.tutorSessionId());
        assertThat(context.studentId()).isEqualTo(10L);
        assertThat(context.interactionId()).isEqualTo("interaction-1");
        assertThat(context.feedbackId()).isEqualTo("feedback-1");
        assertThat(context.feedbackStrengths()).containsExactly("strength");
        assertThat(context.feedbackImprovementAreas()).containsExactly("weakness");
        assertThat(context.conversationTurnCount()).isZero();
        assertThat(context.lessonDeliveryCount()).isZero();
    }
}
