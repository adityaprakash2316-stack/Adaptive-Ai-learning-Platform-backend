package com.smart.tutor.execution.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Execution DTO (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Wire shape for an {@code ExecutionPlan}, produced by {@code ExecutionMapper#toDto} and
 * returned from {@code POST /api/v1/execution/generate}. Deliberately flat and
 * string/primitive typed -- {@code action}, {@code stage}, and {@code priority} on {@link
 * StepView} are serialized as their enum {@code name()} rather than the domain enum type, the
 * same way {@code PlanningDTO} avoids leaking domain enums onto the wire.
 */
public record ExecutionDTO(
        String executionPlanId,
        String blueprintId,
        Long studentId,
        Long sessionId,
        List<StepView> steps,
        List<CheckpointView> checkpoints,
        double confidenceOverall,
        boolean reliable,
        double stageCoverage,
        boolean valid,
        List<String> validationIssues,
        String headline,
        List<String> highlights,
        int estimatedSessionDurationMinutes,
        LocalDateTime generatedAt) {

    public ExecutionDTO {
        Objects.requireNonNull(executionPlanId, "executionPlanId");
        Objects.requireNonNull(blueprintId, "blueprintId");
        Objects.requireNonNull(studentId, "studentId");
        steps = steps == null ? List.of() : List.copyOf(steps);
        checkpoints = checkpoints == null ? List.of() : List.copyOf(checkpoints);
        validationIssues = validationIssues == null ? List.of() : List.copyOf(validationIssues);
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    /** Wire shape for a single {@code ExecutionStep}. */
    public record StepView(
            int stepNumber,
            String action,
            String stage,
            String description,
            String objective,
            String expectedOutcome,
            int estimatedDurationMinutes,
            List<Integer> dependencies,
            String priority) {

        public StepView {
            Objects.requireNonNull(action, "action");
            Objects.requireNonNull(stage, "stage");
            Objects.requireNonNull(description, "description");
            Objects.requireNonNull(priority, "priority");
            dependencies = dependencies == null ? List.of() : List.copyOf(dependencies);
        }
    }

    /** Wire shape for a single {@code ExecutionCheckpoint}. */
    public record CheckpointView(int stepNumber, String type, String description, boolean blocking) {

        public CheckpointView {
            Objects.requireNonNull(type, "type");
            Objects.requireNonNull(description, "description");
        }
    }
}
