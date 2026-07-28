package com.smart.tutor.planning.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Planning Create Request (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Wire shape for the body of {@code POST /api/v1/planning/create}. The chapter brief's
 * INPUT section is explicit that this engine receives ONLY a {@code StrategyResult} -- this
 * record is that boundary's wire-level mirror, carrying exactly the fields {@link
 * com.smart.tutor.planning.PlanningContext#from} copies out of a real {@code StrategyResult},
 * nothing more (no diagnosis payloads, no reasoning payloads, no decision context).
 *
 * <p><b>Forward dependency:</b> {@code PlanningController} (next batch) is the only class that
 * turns this request into a real {@code StrategyResult} before calling {@code
 * ExecutionPlanningService#plan(StrategyResult)}. That conversion is deliberately kept out of
 * this DTO -- {@code StrategyResult}'s exact constructor and its nested {@code
 * StrategyConfidence} type live in the {@code strategy} package (Chapter 9D), which this batch
 * does not have source access to. The field names and types below are taken directly from
 * {@link com.smart.tutor.planning.PlanningContext}'s own accessors, which were themselves
 * copied from the real {@code StrategyResult}, so the conversion the controller performs is a
 * straight one-to-one mapping.
 */
public record PlanningCreateRequest(
        @NotBlank String strategyId,
        @NotNull Long studentId,
        Long sessionId,
        String diagnosisId,
        @NotBlank String selectedStrategy,
        double strategyConfidenceOverall,
        boolean strategyReliable,
        double rankingScore,
        String selectionReason,
        List<String> alternativeStrategies,
        LocalDateTime strategySelectedAt) {

    public PlanningCreateRequest {
        Objects.requireNonNull(strategyId, "strategyId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(selectedStrategy, "selectedStrategy");
        alternativeStrategies = alternativeStrategies == null ? List.of() : List.copyOf(alternativeStrategies);
    }
}
