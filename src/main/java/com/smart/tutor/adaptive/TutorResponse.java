package com.smart.tutor.adaptive;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Tutor Response (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>"Generate TutorResponse" (chapter brief's SESSION RESPONSIBILITIES section). Deliberately a
 * <em>structural</em> echo of the {@link TutorContext.StepSnapshot} a session is now on -- which
 * action, which stage, which objective -- never generated tutoring content. The brief's IMPORTANT
 * section is explicit that this chapter must not implement conversation, lesson generation,
 * quizzes, hints, or feedback; {@link #description()} and {@link #objective()} below are copied
 * verbatim from the {@link TutorContext.StepSnapshot} the {@code ExecutionPlan} already carries,
 * never composed or rewritten by this class. Chapter 10B's Conversation Engine is the layer
 * responsible for turning this structural response into something a student actually reads.
 *
 * <p>{@link #checkpoint()} and {@link #blockingCheckpoint()} let {@code AdaptiveTutorEngine}
 * signal "this step needs evaluation" without the caller needing to re-derive that from {@link
 * TutorContext#isBlockingCheckpoint(int)} itself.
 */
public record TutorResponse(
        String tutorSessionId,
        int stepNumber,
        String action,
        String stage,
        String objective,
        String description,
        boolean checkpoint,
        boolean blockingCheckpoint,
        TutorStatus resultingStatus,
        LocalDateTime generatedAt) {

    public TutorResponse {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(resultingStatus, "resultingStatus");
        Objects.requireNonNull(generatedAt, "generatedAt");
    }

    /**
     * Builds a response describing {@code step} for {@code tutorSessionId}, at the given
     * resulting status. {@code step} may be {@code null} -- this happens when a session has just
     * moved to {@link TutorStatus#COMPLETED} or {@link TutorStatus#CANCELLED} past its last step
     * -- in which case every step-shaped field falls back to a neutral, explicitly-labeled value
     * rather than throwing, since ending a session is itself a legal, expected outcome.
     */
    public static TutorResponse forStep(String tutorSessionId, TutorContext.StepSnapshot step,
                                         boolean checkpoint, boolean blockingCheckpoint,
                                         TutorStatus resultingStatus) {
        if (step == null) {
            return new TutorResponse(
                    tutorSessionId, 0, "NONE", "NONE", "Session ended.", "No further steps remain.",
                    false, false, resultingStatus, LocalDateTime.now());
        }
        return new TutorResponse(
                tutorSessionId,
                step.stepNumber(),
                step.action(),
                step.stage(),
                step.objective(),
                step.description(),
                checkpoint,
                blockingCheckpoint,
                resultingStatus,
                LocalDateTime.now());
    }
}
