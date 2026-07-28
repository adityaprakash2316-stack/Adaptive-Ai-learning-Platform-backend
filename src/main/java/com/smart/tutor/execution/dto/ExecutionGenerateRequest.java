package com.smart.tutor.execution.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Execution Generate Request (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Wire shape for the body of {@code POST /api/v1/execution/generate}. The chapter brief's
 * INPUT section is explicit that this engine receives ONLY a {@code PlanningBlueprint} -- this
 * record is that boundary's wire-level mirror, carrying exactly the fields needed to reconstruct
 * a real {@code PlanningBlueprint} (teaching flow, difficulty progression, confidence, stage
 * positions, teacher summary), the same way {@code PlanningCreateRequest} mirrors {@code
 * StrategyResult} in Chapter 9E.
 *
 * <p>{@code explanationFindings} is deliberately omitted from this shape: {@code
 * PlanningBlueprint#explanation()} carries a list of {@code DecisionReason} findings that are an
 * internal audit trail of how the blueprint was assembled, not something a caller reconstructing
 * a blueprint from the wire is expected to supply. {@code ExecutionController} (this batch)
 * builds a minimal, single-finding {@code PlanningExplanation} instead when converting this
 * request -- see that class's javadoc.
 */
public record ExecutionGenerateRequest(
        @NotBlank String blueprintId,
        @NotNull Long studentId,
        Long sessionId,
        @NotBlank String strategyId,
        @NotBlank String selectedStrategy,
        double confidenceOverall,
        double strategyConfidence,
        double sequenceCompleteness,
        @NotEmpty @Valid List<StepView> teachingFlow,
        @NotBlank String difficultyProgression,
        Integer practicePosition,
        Integer assessmentPosition,
        Integer revisionPosition,
        String headline,
        List<String> highlights,
        LocalDateTime blueprintCreatedAt) {

    public ExecutionGenerateRequest {
        Objects.requireNonNull(blueprintId, "blueprintId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(strategyId, "strategyId");
        Objects.requireNonNull(selectedStrategy, "selectedStrategy");
        Objects.requireNonNull(difficultyProgression, "difficultyProgression");
        teachingFlow = teachingFlow == null ? List.of() : List.copyOf(teachingFlow);
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    /**
     * Wire shape for a single {@code PlanningStep} -- {@code stage} is the {@code
     * PlanningStep.StageType} constant name, mirroring {@code PlanningDTO.StepView}'s own
     * enum-as-string convention.
     */
    public record StepView(int order, @NotBlank String stage, @NotBlank String label, @NotBlank String description) {

        public StepView {
            Objects.requireNonNull(stage, "stage");
            Objects.requireNonNull(label, "label");
            Objects.requireNonNull(description, "description");
        }
    }
}
