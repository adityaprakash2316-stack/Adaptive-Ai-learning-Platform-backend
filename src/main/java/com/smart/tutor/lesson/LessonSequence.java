package com.smart.tutor.lesson;

import java.util.Objects;

/**
 * Lesson Sequence (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>A pure, stateless value describing where {@link LessonStep} sits within the overall
 * execution plan -- {@link #firstStep()}, {@link #lastStep()}, and {@link #stageChanged()}
 * relative to the previous step's macro stage. {@link LessonManager} uses this, not raw
 * step-number arithmetic scattered through its own branching, to decide when a {@code
 * LESSON_TRANSITION} applies -- the same separation of concerns {@code TutorLifecycle} draws
 * around session-state transitions in Chapter 10A: exactly one class owns the "did the phase of
 * the session just change" question.
 *
 * <p>Deliberately holds no reference to {@link com.smart.tutor.adaptive.TutorSession} or {@code
 * ExecutionPlan} -- every field is supplied by its caller ({@link LessonManager}), keeping this
 * type as inert as {@link LessonStep} itself.
 */
public record LessonSequence(int stepNumber, int totalSteps, String stage, boolean stageChanged) {

    public LessonSequence {
        Objects.requireNonNull(stage, "stage");
        if (stepNumber < 0) {
            throw new IllegalArgumentException("stepNumber must be >= 0, got " + stepNumber);
        }
        if (totalSteps < 0) {
            throw new IllegalArgumentException("totalSteps must be >= 0, got " + totalSteps);
        }
    }

    /**
     * Builds a {@link LessonSequence} for {@code currentStep} within a plan of {@code totalSteps}
     * steps, comparing {@code currentStep.stage()} against {@code previousStage} (the stage
     * {@link LessonState#lastStage()} recorded on the previous turn, or {@code null} on the very
     * first turn -- never treated as a stage change).
     */
    public static LessonSequence of(LessonStep currentStep, int totalSteps, String previousStage) {
        Objects.requireNonNull(currentStep, "currentStep");
        boolean changed = previousStage != null && !previousStage.equals(currentStep.stage());
        return new LessonSequence(currentStep.stepNumber(), totalSteps, currentStep.stage(), changed);
    }

    public boolean firstStep() {
        return stepNumber <= 1;
    }

    public boolean lastStep() {
        return totalSteps > 0 && stepNumber >= totalSteps;
    }
}
