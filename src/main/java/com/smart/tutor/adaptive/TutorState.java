package com.smart.tutor.adaptive;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Tutor State (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>"Maintains current tutoring state" (chapter brief's RESPONSIBILITIES section, describing
 * {@code TutorState}) -- the immutable snapshot a {@code TutorSession} carries forward after
 * every {@link TutorLifecycleManager} transition. Distinct from {@link TutorStatus}: {@code
 * TutorStatus} is a single enum constant, {@code TutorState} is that constant plus everything the
 * brief's OUTPUT section needs to answer "where is this session right now" -- {@link
 * #currentStepIndex()}, {@link #totalSteps()}, {@link #completionPercentage()}, and {@link
 * #currentObjective()}.
 *
 * <p>{@link #currentStepIndex()} is zero-based and counts completed-or-current steps, distinct
 * from {@code ExecutionStep#stepNumber()} which is one-based; {@link TutorFactory} is responsible
 * for converting between the two when it builds the one-based {@code currentStep} field the
 * brief's OUTPUT section names on {@code TutorResult}.
 */
public record TutorState(
        TutorStatus status,
        int currentStepIndex,
        int totalSteps,
        double completionPercentage,
        String currentObjective,
        LocalDateTime updatedAt) {

    public TutorState {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(updatedAt, "updatedAt");
        if (currentStepIndex < 0) {
            throw new IllegalArgumentException("currentStepIndex must be >= 0, got " + currentStepIndex);
        }
        if (totalSteps < 0) {
            throw new IllegalArgumentException("totalSteps must be >= 0, got " + totalSteps);
        }
        completionPercentage = Math.max(0.0, Math.min(100.0, completionPercentage));
    }

    /** The zero-progress {@link TutorStatus#CREATED} state a brand-new {@code TutorSession}
     * starts in, before {@code TutorContext} has even been attached to it in the strict sense of
     * "steps known" -- {@code totalSteps} is supplied up front regardless, since it comes from
     * the already-loaded {@code ExecutionPlan}, not from a later step. */
    public static TutorState initial(int totalSteps) {
        return new TutorState(TutorStatus.CREATED, 0, totalSteps, 0.0, null, LocalDateTime.now());
    }

    /** Delegates to {@link TutorLifecycle#isTerminal(TutorStatus)} so callers never need to
     * import {@link TutorLifecycle} just to ask this question about a {@code TutorState} they
     * already have in hand. */
    public boolean isTerminal() {
        return TutorLifecycle.isTerminal(status);
    }
}
