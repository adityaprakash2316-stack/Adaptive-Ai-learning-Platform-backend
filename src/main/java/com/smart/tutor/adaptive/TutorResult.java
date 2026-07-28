package com.smart.tutor.adaptive;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Tutor Result (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>The one and only output of this chapter's per-action call path (see the brief's OUTPUT
 * section), returned from every {@code AdaptiveTutorService} method the future {@code
 * TutorController} will expose. Carries every field the OUTPUT section names, in the order
 * listed there: {@link #tutorSessionId()} (Tutor Session ID), {@link #currentStep()} (one-based,
 * matching {@code ExecutionStep#stepNumber()} -- see {@link TutorFactory}'s javadoc for the
 * conversion from {@link TutorState}'s zero-based {@code currentStepIndex}), {@link
 * #currentState()} (Current State), {@link #tutorResponse()} (Tutor Response), {@link
 * #executionProgress()} (Execution Progress, a fraction in {@code [0, 1]}), {@link
 * #completionPercentage()} (a percentage in {@code [0, 100]} -- deliberately a distinct field
 * from {@link #executionProgress()} rather than the same value at two scales, since the brief
 * lists them as two separate OUTPUT items), {@link #currentObjective()} (Current Objective),
 * {@link #timestamp()} (Timestamp), and {@link #studentId()} (Student ID).
 */
public record TutorResult(
        String tutorSessionId,
        int currentStep,
        TutorStatus currentState,
        TutorResponse tutorResponse,
        double executionProgress,
        double completionPercentage,
        String currentObjective,
        LocalDateTime timestamp,
        Long studentId) {

    public TutorResult {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(currentState, "currentState");
        Objects.requireNonNull(tutorResponse, "tutorResponse");
        Objects.requireNonNull(timestamp, "timestamp");
        Objects.requireNonNull(studentId, "studentId");
        if (currentStep < 0) {
            throw new IllegalArgumentException("currentStep must be >= 0, got " + currentStep);
        }
        executionProgress = Math.max(0.0, Math.min(1.0, executionProgress));
        completionPercentage = Math.max(0.0, Math.min(100.0, completionPercentage));
    }
}
