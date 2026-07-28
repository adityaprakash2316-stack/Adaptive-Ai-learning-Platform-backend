package com.smart.tutor.feedback;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.interaction.InteractionSummary;
import com.smart.tutor.lesson.LessonContent.LessonType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link FeedbackEngine} (Chapter 10E -- Feedback &amp; Reflection Engine,
 * "Feedback Engine Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies {@link FeedbackEngine#generate(ReflectionContext)} delegates the entire
 * reflect-and-generate pass to {@link FeedbackManager} and returns exactly the triple {@link
 * FeedbackManager.FeedbackDecision} produced, rejecting a {@code null} context -- mirroring
 * {@code StudentInteractionEngineTest}'s coverage style from Chapter 10D.
 */
@ExtendWith(MockitoExtension.class)
class FeedbackEngineTest {

    @Mock
    private FeedbackManager feedbackManager;

    private FeedbackEngine engine;

    @BeforeEach
    void setUp() {
        engine = new FeedbackEngine(feedbackManager);
    }

    private ReflectionContext context() {
        InteractionScore mid = InteractionScore.of(0.6);
        return new ReflectionContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), mid, mid, mid, InteractionEvaluation.CorrectnessLevel.CORRECT,
                InteractionSummary.of("headline"), 3, 10, LessonType.PRACTICE_INSTRUCTION, "lesson-1", null,
                TutorStatus.RUNNING, false, false, 3);
    }

    private ReflectionProfile profile() {
        InteractionScore mid = InteractionScore.of(0.6);
        return new ReflectionProfile(mid, mid, InteractionConfidence.inferred(0.6), mid, mid, 3, 0.5, 0.6,
                ReflectionState.PROGRESSING, List.of(), List.of());
    }

    private FeedbackGenerator.GeneratedFeedback generated() {
        return new FeedbackGenerator.GeneratedFeedback(FeedbackResult.FeedbackType.CORRECT_ANSWER_FEEDBACK,
                "message", "motivation", FeedbackRecommendation.of("recommendation", "rationale",
                FeedbackRecommendation.Priority.LOW), "session summary");
    }

    @Test
    void generateDelegatesToFeedbackManagerAndReturnsOutcome() {
        ReflectionSummary summary = ReflectionSummary.of("headline", List.of());
        when(feedbackManager.process(context()))
                .thenReturn(new FeedbackManager.FeedbackDecision(profile(), summary, generated()));

        FeedbackEngine.Outcome outcome = engine.generate(context());

        assertThat(outcome.profile()).isEqualTo(profile());
        assertThat(outcome.summary()).isEqualTo(summary);
        assertThat(outcome.generated()).isEqualTo(generated());
    }

    @Test
    void generateRejectsNullContext() {
        assertThatThrownBy(() -> engine.generate(null)).isInstanceOf(NullPointerException.class);
    }
}
