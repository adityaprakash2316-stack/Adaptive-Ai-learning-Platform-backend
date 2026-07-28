package com.smart.tutor.lesson;

import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorStatus;

import java.util.Objects;

/**
 * Lesson Context (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>"Stores temporary lesson state" (chapter brief's RESPONSIBILITIES section) -- the extraction
 * boundary off {@link TutorSession}, mirroring the role {@code ConversationContext} played in
 * front of the same {@link TutorSession} in Chapter 10B, and {@code TutorContext} played in front
 * of {@code ExecutionPlan} in Chapter 10A. {@link #from(TutorSession, LessonState)} copies out
 * exactly the structural fields one lesson delivery needs -- never a live reference back to the
 * {@link TutorSession} itself -- keeping the brief's INPUT boundary ("receive ONLY TutorSession,
 * ExecutionPlan, ExecutionStep, ConversationContext") a mechanical guarantee rather than a
 * convention {@link LessonDeliveryEngine} has to remember to honor on every call.
 *
 * <p>Note on {@code ExecutionPlan} / {@code ExecutionStep}: exactly like {@code
 * ConversationContext} in Chapter 10B, this class never imports {@code
 * com.smart.tutor.execution.ExecutionStep} or {@code ExecutionPlan} directly. {@code
 * TutorContext.StepSnapshot} already carries a structurally equivalent, content-free description
 * of whichever step a session is on, and {@link LessonStep#from(TutorContext.StepSnapshot)} is
 * this chapter's own copy of it -- reusing that keeps this chapter strictly beneath the Adaptive
 * Tutor Core and the Conversation Engine in the brief's HIGH LEVEL ARCHITECTURE diagram.
 *
 * <p>Note on {@code ConversationContext}: the brief's INPUT section also names it as an allowed
 * input, but nothing this package renders depends on conversational wording or dialogue phase --
 * only the same structural signals {@code ConversationContext} itself was built from ({@code
 * TutorSession}, step, checkpoint flags, tutor status). Accepting a raw {@code
 * ConversationContext} parameter here would give the {@code lesson} package an importable path to
 * {@code com.smart.tutor.conversation}, which nothing in this chapter's RESPONSIBILITIES or
 * LESSON CONTENT sections requires; this class is therefore built from {@link TutorSession}
 * directly, exactly the way {@code ConversationContext} itself is.
 */
public record LessonContext(
        String tutorSessionId,
        Long studentId,
        Long sessionId,
        LessonStep currentStep,
        int totalSteps,
        TutorStatus tutorStatus,
        boolean checkpoint,
        boolean blockingCheckpoint,
        LessonState lessonState) {

    public LessonContext {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(tutorStatus, "tutorStatus");
        Objects.requireNonNull(lessonState, "lessonState");
        if (totalSteps < 0) {
            throw new IllegalArgumentException("totalSteps must be >= 0, got " + totalSteps);
        }
    }

    /**
     * Copies every field one lesson delivery needs out of {@code session} and pairs it with the
     * caller's already-loaded {@link LessonState} (owned by {@code LessonDeliveryService}, never
     * by this record). {@link #currentStep()}, {@link #checkpoint()}, and {@link
     * #blockingCheckpoint()} are derived exactly the way {@code ConversationContext.from} itself
     * derives them in Chapter 10B -- from {@code session.context()} at {@code
     * session.state().currentStepIndex()} -- so this chapter's view of "where is this session
     * right now" can never drift from Chapters 10A or 10B's own.
     */
    public static LessonContext from(TutorSession session, LessonState lessonState) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(lessonState, "lessonState");

        TutorContext.StepSnapshot snapshot = session.context().stepAt(session.state().currentStepIndex());
        LessonStep step = LessonStep.from(snapshot);
        boolean checkpoint = snapshot != null && session.context().isCheckpoint(snapshot.stepNumber());
        boolean blocking = snapshot != null && session.context().isBlockingCheckpoint(snapshot.stepNumber());

        return new LessonContext(
                session.tutorSessionId(),
                session.studentId(),
                session.sessionId(),
                step,
                session.state().totalSteps(),
                session.state().status(),
                checkpoint,
                blocking,
                lessonState);
    }
}
