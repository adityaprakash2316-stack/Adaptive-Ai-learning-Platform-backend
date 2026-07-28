package com.smart.tutor.lesson;

import com.smart.tutor.adaptive.TutorContext;

import java.util.Objects;

/**
 * Lesson Step (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>A structural, content-free description of the {@code ExecutionStep} the Adaptive Tutor Core
 * (Chapter 10A) is currently on -- this package's own copy of {@link
 * TutorContext.StepSnapshot}, not a direct reuse of it. Kept as a distinct type (rather than
 * threading {@code TutorContext.StepSnapshot} straight through {@code lesson} classes, the way
 * {@code ConversationContext} does in Chapter 10B) because the chapter brief's CREATE PACKAGE
 * section names {@code LessonStep} explicitly as a file this chapter owns.
 *
 * <p>Carries exactly the fields {@link LessonManager} and {@link LessonRenderer} need to decide a
 * {@link LessonContent.LessonType} and render a {@link LessonModule} -- never the tutoring
 * content itself (no lesson text, hint, or quiz question lives on this type; see the brief's
 * IMPORTANT section). This class never imports {@code com.smart.tutor.execution.ExecutionStep}
 * directly, keeping the {@code lesson} package as far beneath the Adaptive Tutor Core in the
 * brief's HIGH LEVEL ARCHITECTURE diagram as {@code TutorContext} itself sits beneath {@code
 * ExecutionPlan}.
 */
public record LessonStep(
        int stepNumber,
        String action,
        String stage,
        String description,
        String objective,
        String expectedOutcome,
        int estimatedDurationMinutes) {

    public LessonStep {
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(objective, "objective");
        Objects.requireNonNull(expectedOutcome, "expectedOutcome");
    }

    /**
     * Copies a {@link LessonStep} out of a Chapter 10A {@link TutorContext.StepSnapshot} --
     * mirrors {@code TutorContext.StepSnapshot.of(ExecutionStep)}'s own one-hop extraction, one
     * layer further down the architecture. Returns {@code null} when {@code snapshot} is {@code
     * null} (a session that has advanced past its last step), matching {@code
     * TutorContext#stepAt(int)}'s own null-for-out-of-range contract.
     */
    public static LessonStep from(TutorContext.StepSnapshot snapshot) {
        if (snapshot == null) {
            return null;
        }
        return new LessonStep(
                snapshot.stepNumber(),
                snapshot.action(),
                snapshot.stage(),
                snapshot.description(),
                snapshot.objective(),
                snapshot.expectedOutcome(),
                snapshot.estimatedDurationMinutes());
    }
}
