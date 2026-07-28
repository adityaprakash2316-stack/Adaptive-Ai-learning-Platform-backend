package com.smart.tutor.feedback;

import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorState;
import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.conversation.ConversationContext;
import com.smart.tutor.conversation.ConversationState;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionResult;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.interaction.InteractionSummary;
import com.smart.tutor.lesson.LessonContent;
import com.smart.tutor.lesson.LessonExplanation;
import com.smart.tutor.lesson.LessonModule;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link ReflectionContext} (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Verifies {@link ReflectionContext#from} copies every field it documents off {@link
 * TutorSession}/{@link InteractionResult}/{@link ConversationContext}/{@link LessonContent}
 * correctly, that {@link ReflectionContext#lessonProgressFraction()} clamps and avoids
 * divide-by-zero, and that the compact constructor rejects invalid structural values -- mirroring
 * {@code InteractionContextTest}'s coverage style from Chapter 10D.
 */
class ReflectionContextTest {

    private TutorContext.StepSnapshot step() {
        return new TutorContext.StepSnapshot(1, "PRACTICE", "PRACTICE", "description", "objective", "outcome", 5);
    }

    private TutorSession session() {
        TutorContext context = new TutorContext("exec-1", "plan-1", 10L, 20L, List.of(step(), step(), step(),
                step(), step(), step(), step(), step(), step(), step()), Set.of(), Set.of(),
                10, LocalDateTime.now());
        TutorState state = TutorState.initial(1);
        return new TutorSession("tutor-1", 10L, 20L, context, state, List.of(),
                LocalDateTime.now(), LocalDateTime.now());
    }

    private InteractionResult interactionResult() {
        InteractionEvaluation evaluation = new InteractionEvaluation(
                InteractionEvaluation.CorrectnessLevel.CORRECT,
                InteractionScore.of(1.0),
                InteractionConfidence.inferred(0.8),
                InteractionScore.of(0.9),
                InteractionScore.of(1.0),
                InteractionScore.of(1.0),
                InteractionScore.of(0.95));
        return InteractionResult.of("interaction-tutor-1-1", evaluation, 3, LessonContent.LessonType.PRACTICE_INSTRUCTION,
                InteractionSummary.of("Correct answer, high confidence."), 10L, 20L);
    }

    private ConversationContext conversationContext() {
        return ConversationContext.from(session(), ConversationState.initial());
    }

    private LessonContent lessonContent() {
        LessonModule module = new LessonModule("objective", LessonExplanation.empty(), List.of(), List.of(),
                List.of(), "practice instructions", 5, "MEDIUM", "expected outcome");
        return LessonContent.of("lesson-1", LessonContent.LessonType.PRACTICE_INSTRUCTION, 3, module, 10L, 20L);
    }

    @Test
    void fromCopiesFieldsFromAllFourSourceObjects() {
        ReflectionContext context = ReflectionContext.from(session(), interactionResult(), conversationContext(),
                lessonContent());

        assertThat(context.tutorSessionId()).isEqualTo("tutor-1");
        assertThat(context.studentId()).isEqualTo(10L);
        assertThat(context.sessionId()).isEqualTo(20L);
        assertThat(context.interactionId()).isEqualTo("interaction-tutor-1-1");
        assertThat(context.currentExecutionStep()).isEqualTo(3);
        assertThat(context.totalSteps()).isEqualTo(10);
        assertThat(context.lessonId()).isEqualTo("lesson-1");
        assertThat(context.responsesRecorded()).isEqualTo(session().responses().size());
    }

    @Test
    void lessonProgressFractionIsZeroWhenTotalStepsIsZero() {
        ReflectionContext context = new ReflectionContext("tutor-1", 10L, 20L, "interaction-1",
                InteractionScore.of(0.5), InteractionScore.of(0.5), InteractionConfidence.inferred(0.5),
                InteractionScore.of(0.5), InteractionScore.of(0.5), InteractionScore.of(0.5),
                InteractionEvaluation.CorrectnessLevel.PARTIAL, InteractionSummary.of("headline"),
                0, 0, LessonContent.LessonType.PRACTICE_INSTRUCTION, "lesson-1", null, TutorStatus.RUNNING,
                false, false, 1);

        assertThat(context.lessonProgressFraction()).isEqualTo(0.0);
    }

    @Test
    void lessonProgressFractionIsClampedToOne() {
        ReflectionContext context = new ReflectionContext("tutor-1", 10L, 20L, "interaction-1",
                InteractionScore.of(0.5), InteractionScore.of(0.5), InteractionConfidence.inferred(0.5),
                InteractionScore.of(0.5), InteractionScore.of(0.5), InteractionScore.of(0.5),
                InteractionEvaluation.CorrectnessLevel.PARTIAL, InteractionSummary.of("headline"),
                12, 10, LessonContent.LessonType.PRACTICE_INSTRUCTION, "lesson-1", null, TutorStatus.RUNNING,
                false, false, 1);

        assertThat(context.lessonProgressFraction()).isEqualTo(1.0);
    }

    @Test
    void negativeCurrentExecutionStepIsRejected() {
        assertThatThrownBy(() -> new ReflectionContext("tutor-1", 10L, 20L, "interaction-1",
                InteractionScore.of(0.5), InteractionScore.of(0.5), InteractionConfidence.inferred(0.5),
                InteractionScore.of(0.5), InteractionScore.of(0.5), InteractionScore.of(0.5),
                InteractionEvaluation.CorrectnessLevel.PARTIAL, InteractionSummary.of("headline"),
                -1, 10, LessonContent.LessonType.PRACTICE_INSTRUCTION, "lesson-1", null, TutorStatus.RUNNING,
                false, false, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void negativeResponsesRecordedIsRejected() {
        assertThatThrownBy(() -> new ReflectionContext("tutor-1", 10L, 20L, "interaction-1",
                InteractionScore.of(0.5), InteractionScore.of(0.5), InteractionConfidence.inferred(0.5),
                InteractionScore.of(0.5), InteractionScore.of(0.5), InteractionScore.of(0.5),
                InteractionEvaluation.CorrectnessLevel.PARTIAL, InteractionSummary.of("headline"),
                1, 10, LessonContent.LessonType.PRACTICE_INSTRUCTION, "lesson-1", null, TutorStatus.RUNNING,
                false, false, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
