package com.smart.tutor.adaptive;

/**
 * Tutor Status (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>The eight session states named verbatim in the chapter brief's SESSION STATES section, in
 * the order listed there. This is the {@code currentState} the brief's OUTPUT section requires
 * every {@code TutorResult} to carry, and the value type {@link TutorLifecycle} validates every
 * transition between.
 *
 * <p>Two states are terminal -- {@link #COMPLETED} and {@link #CANCELLED} -- meaning no further
 * transition is legal once a {@code TutorSession} reaches either one; see {@link
 * TutorLifecycle#isTerminal(TutorStatus)}. The remaining six are all reachable from each other
 * through the transition graph {@link TutorLifecycle} defines, never through ad-hoc checks
 * scattered across {@code TutorSessionManager} or {@code AdaptiveTutorEngine}.
 */
public enum TutorStatus {

    /** A {@code TutorSession} has been allocated an ID but has not yet loaded its {@code
     * TutorContext}. The very first state {@code TutorSession#create} produces. */
    CREATED,

    /** The session's {@code TutorContext} (its snapshot of the source {@code ExecutionPlan}) has
     * been loaded, but tutoring has not yet started. */
    INITIALIZED,

    /** The session is actively stepping through its {@code ExecutionPlan}. */
    RUNNING,

    /** The session has produced a {@code TutorResponse} at a checkpoint step and is holding for
     * student input before continuing -- never entered by this chapter's own logic (no
     * conversation or evaluation is implemented here), but reserved for Chapter 10B, which will
     * drive a session into and out of this state as it evaluates real student responses. */
    WAITING_FOR_STUDENT,

    /** The session is at an evaluative checkpoint step (see {@code ExecutionCheckpoint}). Like
     * {@link #WAITING_FOR_STUDENT}, this chapter never assigns this state itself -- it exists so
     * {@link TutorLifecycle}'s transition graph is already correct once Chapter 10B starts using
     * it. */
    EVALUATING,

    /** The session has been paused by an explicit {@code POST /api/v1/tutor/pause} call and is
     * not advancing. */
    PAUSED,

    /** Terminal. The session reached its final {@code ExecutionStep} (a {@code
     * SESSION_COMPLETION} action) or was explicitly ended. */
    COMPLETED,

    /** Terminal. The session was stopped before completion. */
    CANCELLED
}
