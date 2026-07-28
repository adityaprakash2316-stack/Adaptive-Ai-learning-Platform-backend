package com.smart.tutor.adaptive.dto;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Tutor DTO (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Wire shape for a {@code TutorResult}, produced by {@code TutorMapper#toDto} and returned
 * from every endpoint in the brief's GENERATE APIs section that reports live session state --
 * {@code /start}, {@code /pause}, {@code /resume}, {@code /end}, and {@code
 * /session/{sessionId}}. Field-for-field the same shape as {@code TutorResult} plus its nested
 * {@code TutorResponse}, flattened -- deliberately not a superset carrying fields (such as a raw
 * step count) that {@code TutorResult} itself does not surface, the same discipline {@code
 * ExecutionDTO} follows relative to {@code ExecutionPlan}. {@code currentState} is serialized as
 * {@code TutorStatus#name()} rather than the domain enum type, the same way {@code ExecutionDTO}
 * avoids leaking {@code ExecutionAction}/{@code ExecutionStage} enums onto the wire.
 */
public record TutorDTO(
        String tutorSessionId,
        Long studentId,
        int currentStep,
        String currentState,
        String action,
        String stage,
        String objective,
        String description,
        boolean checkpoint,
        boolean blockingCheckpoint,
        double executionProgress,
        double completionPercentage,
        LocalDateTime timestamp) {

    public TutorDTO {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(currentState, "currentState");
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(description, "description");
    }
}
