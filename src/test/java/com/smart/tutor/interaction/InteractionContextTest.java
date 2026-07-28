package com.smart.tutor.interaction;

import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorState;
import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.execution.ExecutionConfidence;
import com.smart.tutor.execution.ExecutionExplanation;
import com.smart.tutor.execution.ExecutionPlan;
import com.smart.tutor.execution.ExecutionSummary;
import com.smart.tutor.execution.ExecutionValidation;
import com.smart.tutor.lesson.LessonContent.LessonType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link InteractionContext#from(TutorSession, StudentResponse, InteractionState)}
 * (Chapter 10D -- Student Interaction Engine), plus {@link StudentAnswer} and {@link
 * StudentResponse} themselves. Not one of the chapter brief's named TESTING categories on its
 * own, but the natural home for verifying the {@code from} factory this batch delivers -- the one
 * piece of this chapter's INPUT boundary that turns a {@link TutorSession} and {@link
 * StudentResponse} into an {@link InteractionContext} without ever holding a live reference to
 * either source object (see {@link InteractionContext}'s own class docs).
 */
class InteractionContextTest {

    private TutorSession sampleSession(TutorStatus status) {
        TutorContext tutorContext = sampleTutorContext();
        TutorSession created = TutorSession.create(tutorContext);
        if (status == TutorStatus.CREATED) {
            return created;
        }
        TutorState updatedState = new TutorState(status, created.state().currentStepIndex(),
                created.state().totalSteps(), created.state().completionPercentage(),
                created.state().currentObjective(), LocalDateTime.now());
        return created.withState(updatedState, sampleTutorResponse(created));
    }

    private TutorContext sampleTutorContext() {
        ExecutionPlan plan = new ExecutionPlan("plan-1", "blueprint-1", 10L, 20L, List.of(), List.of(),
                new ExecutionConfidence(0.8, 0.8, 0.8), ExecutionSummary.of("headline", List.of()),
                ExecutionExplanation.of(List.of()), ExecutionValidation.validate(List.of()), 30,
                LocalDateTime.now());
        return TutorContext.from(plan);
    }

    private com.smart.tutor.adaptive.TutorResponse sampleTutorResponse(TutorSession session) {
        return com.smart.tutor.adaptive.TutorResponse.forStep(session.tutorSessionId(), null,
                false, false, TutorStatus.RUNNING);
    }

    @Test
    void studentAnswerOfBuildsANonSkippedAnswer() {
        StudentAnswer answer = StudentAnswer.of("42", 0.7);

        assertThat(answer.text()).isEqualTo("42");
        assertThat(answer.skipped()).isFalse();
        assertThat(answer.selfReportedConfidence()).isEqualTo(0.7);
    }

    @Test
    void studentAnswerSkippedCarriesBlankText() {
        StudentAnswer answer = StudentAnswer.skippedAnswer();

        assertThat(answer.text()).isEmpty();
        assertThat(answer.skipped()).isTrue();
        assertThat(answer.selfReportedConfidence()).isNull();
    }

    @Test
    void studentAnswerRejectsNonBlankTextWhenSkipped() {
        assertThatThrownBy(() -> new StudentAnswer("not blank", true, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void studentAnswerRejectsOutOfRangeConfidence() {
        assertThatThrownBy(() -> StudentAnswer.of("42", 1.5))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void studentResponseOfStampsSubmittedAt() {
        StudentResponse response = StudentResponse.of("tutor-1", 2, LessonType.PRACTICE_INSTRUCTION,
                StudentAnswer.of("42", null), 4000L, 1, "42");

        assertThat(response.submittedAt()).isNotNull();
        assertThat(response.tutorSessionId()).isEqualTo("tutor-1");
        assertThat(response.currentExecutionStep()).isEqualTo(2);
    }

    @Test
    void studentResponseRejectsAttemptNumberBelowOne() {
        assertThatThrownBy(() -> StudentResponse.of("tutor-1", 2, LessonType.PRACTICE_INSTRUCTION,
                StudentAnswer.of("42", null), 4000L, 0, "42"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void fromCopiesFieldsOutOfSessionAndResponse() {
        TutorSession session = sampleSession(TutorStatus.CREATED);
        StudentResponse response = StudentResponse.of(session.tutorSessionId(), 3, LessonType.WORKED_EXAMPLE,
                StudentAnswer.of("42", 0.6), 4200L, 2, "42");

        InteractionContext context = InteractionContext.from(session, response, InteractionState.initial());

        assertThat(context.tutorSessionId()).isEqualTo(session.tutorSessionId());
        assertThat(context.studentId()).isEqualTo(session.studentId());
        assertThat(context.sessionId()).isEqualTo(session.sessionId());
        assertThat(context.currentExecutionStep()).isEqualTo(3);
        assertThat(context.currentLessonType()).isEqualTo(LessonType.WORKED_EXAMPLE);
        assertThat(context.responseText()).isEqualTo("42");
        assertThat(context.skipped()).isFalse();
        assertThat(context.responseTimeMillis()).isEqualTo(4200L);
        assertThat(context.attemptNumber()).isEqualTo(2);
        assertThat(context.expectedAnswer()).isEqualTo("42");
        assertThat(context.selfReportedConfidence()).isEqualTo(0.6);
        assertThat(context.tutorStatus()).isEqualTo(session.state().status());
    }

    @Test
    void fromHandlesSkippedAnswer() {
        TutorSession session = sampleSession(TutorStatus.CREATED);
        StudentResponse response = StudentResponse.of(session.tutorSessionId(), 3, LessonType.WORKED_EXAMPLE,
                StudentAnswer.skippedAnswer(), 0L, 1, "42");

        InteractionContext context = InteractionContext.from(session, response, InteractionState.initial());

        assertThat(context.skipped()).isTrue();
        assertThat(context.responseText()).isEmpty();
        assertThat(context.selfReportedConfidence()).isNull();
    }

    @Test
    void fromRejectsNullSession() {
        StudentResponse response = StudentResponse.of("tutor-1", 1, LessonType.WORKED_EXAMPLE,
                StudentAnswer.of("42", null), 1000L, 1, "42");

        assertThatThrownBy(() -> InteractionContext.from(null, response, InteractionState.initial()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void fromRejectsNullResponse() {
        TutorSession session = sampleSession(TutorStatus.CREATED);

        assertThatThrownBy(() -> InteractionContext.from(session, null, InteractionState.initial()))
                .isInstanceOf(NullPointerException.class);
    }
}
