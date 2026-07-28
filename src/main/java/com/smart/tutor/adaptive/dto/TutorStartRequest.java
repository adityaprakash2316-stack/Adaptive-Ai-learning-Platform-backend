package com.smart.tutor.adaptive.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Tutor Start Request (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Wire shape for the body of {@code POST /api/v1/tutor/start}. The chapter brief's INPUT
 * section is explicit that the Adaptive Tutor Core receives ONLY an {@code ExecutionPlan} -- this
 * record is that boundary's wire-level mirror, carrying exactly the fields {@code
 * TutorContext.from(ExecutionPlan)} reads (plan identity, ordered steps, checkpoints, estimated
 * duration, generation timestamp) plus {@code studentId} accepted explicitly so {@code
 * TutorController} can cross-check it against the reconstructed plan's own {@code studentId}
 * before ever calling {@code AdaptiveTutorService#start}, mirroring {@code
 * AdaptiveTutorService#start}'s own javadoc note on that parameter. Modeled directly on {@code
 * ExecutionGenerateRequest}, which plays the identical wire-boundary role one chapter upstream.
 *
 * <p>Deliberately omits every field {@link com.smart.tutor.adaptive.TutorContext} never reads
 * off the source {@code ExecutionPlan} -- {@code ExecutionStep#dependencies()} and {@code
 * ExecutionStep#priority()} are still carried on {@link StepView} (since a caller assembling a
 * real plan needs to supply a well-formed one), but {@code ExecutionStep#stage()} is not: {@code
 * TutorController} derives it the same way {@code ExecutionStepGenerator} originally did, via
 * {@code ExecutionStage.of(ExecutionAction)}, rather than trusting a value that must already be
 * a pure function of {@code action} on the wire. {@code confidence}, {@code summary}, and {@code
 * explanation} are reconstructed minimally by {@code TutorController} rather than carried in
 * full, the same simplification {@code ExecutionController#toPlanningBlueprint} applies to
 * {@code PlanningExplanation} -- this chapter's engine never reads any of those three fields off
 * {@code ExecutionPlan} (only {@code TutorContext.from} does, and it ignores them), so their
 * wire-level fidelity does not affect tutoring behavior.
 */
public record TutorStartRequest(
        @NotBlank String executionPlanId,
        @NotBlank String blueprintId,
        @NotNull Long studentId,
        Long sessionId,
        @NotEmpty @Valid List<StepView> steps,
        @Valid List<CheckpointView> checkpoints,
        int estimatedSessionDurationMinutes,
        LocalDateTime generatedAt) {

    public TutorStartRequest {
        Objects.requireNonNull(executionPlanId, "executionPlanId");
        Objects.requireNonNull(blueprintId, "blueprintId");
        Objects.requireNonNull(studentId, "studentId");
        steps = steps == null ? List.of() : List.copyOf(steps);
        checkpoints = checkpoints == null ? List.of() : List.copyOf(checkpoints);
    }

    /**
     * Wire shape for one {@code ExecutionStep}. {@code action} is the {@code ExecutionAction}
     * constant name, mirroring {@code ExecutionGenerateRequest.StepView}'s own
     * enum-as-string convention for {@code PlanningStep.StageType}.
     */
    public record StepView(
            int stepNumber,
            @NotBlank String action,
            @NotBlank String description,
            @NotBlank String objective,
            @NotBlank String expectedOutcome,
            int estimatedDurationMinutes,
            List<Integer> dependencies,
            @NotBlank String priority) {

        public StepView {
            Objects.requireNonNull(action, "action");
            Objects.requireNonNull(description, "description");
            Objects.requireNonNull(objective, "objective");
            Objects.requireNonNull(expectedOutcome, "expectedOutcome");
            Objects.requireNonNull(priority, "priority");
            dependencies = dependencies == null ? List.of() : List.copyOf(dependencies);
        }
    }

    /**
     * Wire shape for one {@code ExecutionCheckpoint}. {@code type} is the {@code
     * ExecutionCheckpoint.CheckpointType} constant name; {@code blocking} is carried explicitly
     * (rather than re-derived from {@code type}) since {@link
     * com.smart.tutor.adaptive.TutorContext#isBlockingCheckpoint(int)} reads it directly and this
     * shape should not have to re-encode {@code ExecutionCheckpoint.forStep}'s own blocking rule.
     */
    public record CheckpointView(int stepNumber, @NotBlank String type, String description, boolean blocking) {

        public CheckpointView {
            Objects.requireNonNull(type, "type");
        }
    }
}
