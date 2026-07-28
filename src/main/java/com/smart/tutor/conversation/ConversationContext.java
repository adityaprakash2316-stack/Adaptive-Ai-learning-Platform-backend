package com.smart.tutor.conversation;

import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorStatus;

import java.util.Objects;

/**
 * Conversation Context (Chapter 10B -- Conversation Engine).
 *
 * <p>"Maintains temporary conversational state" (chapter brief's RESPONSIBILITIES section) -- the
 * extraction boundary off {@code TutorSession}, mirroring the role {@code TutorContext} itself
 * played in front of {@code ExecutionPlan} in Chapter 10A. {@link #from(TutorSession,
 * ConversationState)} copies out exactly the structural fields a conversation turn needs -- never
 * a live reference back to the {@link TutorSession} itself -- keeping the brief's INPUT boundary
 * ("receives ONLY TutorSession, TutorContext, ExecutionStep, Current Tutor State", "do NOT
 * directly access Prediction Engine / Reasoning Engine / Learning Diagnosis / Strategy Selection
 * / Execution Planning / Memory / Knowledge Graph") a mechanical guarantee rather than a
 * convention {@link ConversationEngine} has to remember to honor on every call.
 *
 * <p>Note on {@code ExecutionStep}: although the brief's INPUT section names it as an allowed
 * input type, this class deliberately never imports {@code com.smart.tutor.execution.ExecutionStep}
 * directly. {@code TutorContext.StepSnapshot} (Chapter 10A) already carries a structurally
 * equivalent, content-free description of whichever step a session is on -- action, stage,
 * objective, description -- and reusing it here keeps this chapter strictly beneath the Adaptive
 * Tutor Core in the brief's HIGH LEVEL ARCHITECTURE diagram, exactly the boundary {@code
 * TutorContext} itself was built to enforce one layer up.
 *
 * <p>{@link #studentMessage()} is the one field with no {@code TutorSession} equivalent -- present
 * only once {@link #withStudentMessage(String)} has been applied for a {@code POST
 * /api/v1/conversation/reply} turn, {@code null} for a {@code POST /api/v1/conversation/send}
 * turn. It is carried here, not evaluated -- {@link DialogueManager} only ever asks "is a reply
 * present", never "is this reply correct" (see the brief's IMPORTANT section).
 */
public record ConversationContext(
        String tutorSessionId,
        Long studentId,
        Long sessionId,
        TutorContext.StepSnapshot currentStep,
        TutorStatus tutorStatus,
        boolean checkpoint,
        boolean blockingCheckpoint,
        String studentMessage,
        ConversationState conversationState) {

    public ConversationContext {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(tutorStatus, "tutorStatus");
        Objects.requireNonNull(conversationState, "conversationState");
    }

    /**
     * Copies every field a conversation turn needs out of {@code session} and pairs it with the
     * caller's already-loaded {@link ConversationState} (owned by {@code ConversationService},
     * never by this record). {@link #currentStep()}, {@link #checkpoint()}, and {@link
     * #blockingCheckpoint()} are derived exactly the way {@code AdaptiveTutorEngine#execute}
     * itself derives them in Chapter 10A -- from {@code session.context()} at {@code
     * session.state().currentStepIndex()} -- so this chapter's view of "where is this session
     * right now" can never drift from Chapter 10A's own.
     */
    public static ConversationContext from(TutorSession session, ConversationState conversationState) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(conversationState, "conversationState");

        TutorContext.StepSnapshot step = session.context().stepAt(session.state().currentStepIndex());
        boolean checkpoint = step != null && session.context().isCheckpoint(step.stepNumber());
        boolean blocking = step != null && session.context().isBlockingCheckpoint(step.stepNumber());

        return new ConversationContext(
                session.tutorSessionId(),
                session.studentId(),
                session.sessionId(),
                step,
                session.state().status(),
                checkpoint,
                blocking,
                null,
                conversationState);
    }

    /** Returns a copy with {@link #studentMessage()} set -- the one mutation path {@code
     * ConversationService#reply} uses to turn a {@code POST /api/v1/conversation/send}-shaped
     * context into a {@code POST /api/v1/conversation/reply}-shaped one. */
    public ConversationContext withStudentMessage(String studentMessage) {
        return new ConversationContext(tutorSessionId, studentId, sessionId, currentStep, tutorStatus,
                checkpoint, blockingCheckpoint, studentMessage, conversationState);
    }
}
