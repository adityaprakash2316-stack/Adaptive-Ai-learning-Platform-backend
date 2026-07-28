package com.smart.tutor.interaction;

import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.conversation.ConversationResponse;
import com.smart.tutor.lesson.LessonContent;

import java.util.Objects;

/**
 * Interaction Context (Chapter 10D -- Student Interaction Engine).
 *
 * <p>The extraction boundary off {@link TutorSession}, {@link LessonContent}, {@link
 * ConversationResponse}, and {@link StudentResponse} -- mirroring the role {@code LessonContext}
 * played in front of {@link TutorSession} in Chapter 10C, and {@code ConversationContext} played
 * in front of the same {@link TutorSession} in Chapter 10B. {@link #from(TutorSession,
 * StudentResponse, InteractionState)} copies out exactly the structural fields one interaction
 * evaluation needs -- never a live reference back to either source object -- keeping the chapter
 * brief's INPUT boundary ("Receive ONLY TutorSession, LessonContent, ConversationResponse,
 * StudentResponse, ExecutionStep") a mechanical guarantee rather than a convention {@link
 * InteractionAnalyzer} has to remember to honor on every call.
 *
 * <p>Note on {@code ExecutionStep}: exactly like {@code LessonContext} in Chapter 10C, this class
 * never imports {@code com.smart.tutor.execution.ExecutionStep} directly. {@link
 * #currentExecutionStep()} is a structural echo -- an {@code int} step number, already present on
 * both {@link LessonContent#currentExecutionStep()} and {@link
 * ConversationResponse#currentTutorStep()} -- not a live reference into {@code
 * com.smart.tutor.execution}, keeping this chapter strictly beneath the Lesson Delivery Engine and
 * the Conversation Engine in the brief's HIGH LEVEL ARCHITECTURE diagram.
 */
public record InteractionContext(
        String tutorSessionId,
        Long studentId,
        Long sessionId,
        int currentExecutionStep,
        LessonContent.LessonType currentLessonType,
        TutorStatus tutorStatus,
        String responseText,
        boolean skipped,
        long responseTimeMillis,
        int attemptNumber,
        String expectedAnswer,
        Double selfReportedConfidence,
        InteractionState interactionState) {

    public InteractionContext {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(tutorStatus, "tutorStatus");
        Objects.requireNonNull(responseText, "responseText");
        Objects.requireNonNull(interactionState, "interactionState");
        if (currentExecutionStep < 0) {
            throw new IllegalArgumentException("currentExecutionStep must be >= 0, got " + currentExecutionStep);
        }
        if (responseTimeMillis < 0) {
            throw new IllegalArgumentException("responseTimeMillis must be >= 0, got " + responseTimeMillis);
        }
        if (attemptNumber < 0) {
            throw new IllegalArgumentException("attemptNumber must be >= 0, got " + attemptNumber);
        }
        if (selfReportedConfidence != null && (selfReportedConfidence < 0.0 || selfReportedConfidence > 1.0)) {
            throw new IllegalArgumentException(
                    "selfReportedConfidence must be within [0.0, 1.0], got " + selfReportedConfidence);
        }
    }

    /**
     * Builds an {@link InteractionContext} from a {@link TutorSession} and a {@link
     * StudentResponse} -- the factory forecast in this class's own earlier batch, now that {@code
     * StudentResponse} and {@code StudentAnswer} (chapter brief CREATE PACKAGE items 23 and 25)
     * exist. Mirrors {@code LessonContext.from(TutorSession, LessonState)} from Chapter 10C:
     * {@link #studentId()} and {@link #sessionId()} come from {@code session}, {@link
     * #tutorStatus()} from {@code session.state().status()}; {@link #currentExecutionStep()},
     * {@link #currentLessonType()}, {@link #responseText()}, {@link #skipped()}, {@link
     * #responseTimeMillis()}, {@link #attemptNumber()}, and {@link #expectedAnswer()} all come
     * from {@code response} (see {@link StudentResponse}'s own docs on why the lesson-facing
     * fields are echoed onto it rather than re-fetched here); {@link #selfReportedConfidence()}
     * is unwrapped from {@code response.answer()}. Never holds a live reference to {@code
     * session} or {@code response} themselves -- every field is copied out once, the same
     * discipline {@link #of} below already follows for its own already-extracted parameters.
     *
     * <p>Per the brief's INPUT section this package may also receive a {@code LessonContent} and
     * a {@code ConversationResponse} directly; this overload does not accept either, because
     * {@link StudentResponse} already carries everything from both that this chapter's EVALUATE
     * and CALCULATE sections depend on (see {@link StudentResponse}'s class docs). A caller
     * holding a fresher {@code LessonContent} or {@code ConversationResponse} is free to read
     * {@link StudentResponse#currentExecutionStep()}/{@link StudentResponse#currentLessonType()}
     * back out of them before building the {@code StudentResponse} passed in here; this class
     * itself never imports either type as a parameter, keeping the same INPUT-boundary guarantee
     * described in this class's own top-level docs.
     */
    public static InteractionContext from(TutorSession session, StudentResponse response,
                                           InteractionState interactionState) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(response, "response");
        Objects.requireNonNull(interactionState, "interactionState");

        StudentAnswer answer = response.answer();
        return new InteractionContext(
                session.tutorSessionId(),
                session.studentId(),
                session.sessionId(),
                response.currentExecutionStep(),
                response.currentLessonType(),
                session.state().status(),
                answer.text(),
                answer.skipped(),
                response.responseTimeMillis(),
                response.attemptNumber(),
                response.expectedAnswer(),
                answer.selfReportedConfidence(),
                interactionState);
    }

    /**
     * Interim, already-flattened constructor {@link InteractionManager}, {@link
     * InteractionAnalyzer}, {@link InteractionService}, and this batch's tests are written
     * against -- kept alongside {@link #from(TutorSession, StudentResponse, InteractionState)}
     * above (rather than replaced by it) since {@link InteractionService#coordinate} still needs
     * to re-pair an incoming context with its own live {@link InteractionState} field-by-field
     * (see {@code InteractionService#coordinate}'s own docs on never trusting a caller-supplied
     * state).
     */
    public static InteractionContext of(String tutorSessionId, Long studentId, Long sessionId,
                                         int currentExecutionStep, LessonContent.LessonType currentLessonType,
                                         TutorStatus tutorStatus, String responseText, boolean skipped,
                                         long responseTimeMillis, int attemptNumber, String expectedAnswer,
                                         Double selfReportedConfidence, InteractionState interactionState) {
        return new InteractionContext(tutorSessionId, studentId, sessionId, currentExecutionStep,
                currentLessonType, tutorStatus, responseText, skipped, responseTimeMillis, attemptNumber,
                expectedAnswer, selfReportedConfidence, interactionState);
    }
}
