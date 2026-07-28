package com.smart.tutor.planning.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Planning DTO (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Wire shape for a {@code PlanningBlueprint}, produced by {@code PlanningMapper#toDto} and
 * returned from {@code POST /api/v1/planning/create}. Deliberately flat and string/primitive
 * typed -- {@code selectedStrategy} and {@code difficultyProgression} are serialized as their
 * enum {@code name()} rather than the domain enum type, the same way every other DTO in this
 * codebase (e.g. {@code StrategyDTO}) avoids leaking domain enums onto the wire.
 *
 * <p>Matches the constructor shape {@code PlanningMapper#toDto} was written against exactly:
 * {@code (String, Long, Long, String, String, double, boolean, String, List<StepView>, Integer,
 * Integer, Integer, String, List<String>, LocalDateTime)}.
 */
public record PlanningDTO(
        String blueprintId,
        Long studentId,
        Long sessionId,
        String strategyId,
        String selectedStrategy,
        double confidenceOverall,
        boolean reliable,
        String difficultyProgression,
        List<StepView> teachingFlow,
        Integer practicePosition,
        Integer assessmentPosition,
        Integer revisionPosition,
        String headline,
        List<String> highlights,
        LocalDateTime createdAt) {

    public PlanningDTO {
        Objects.requireNonNull(blueprintId, "blueprintId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(selectedStrategy, "selectedStrategy");
        teachingFlow = teachingFlow == null ? List.of() : List.copyOf(teachingFlow);
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    /**
     * Wire shape for a single {@code PlanningStep} -- mirrors {@link PlanningDTO}'s own
     * enum-as-string convention: {@code stage} is the {@code PlanningStep.StageType} constant
     * name, not the enum itself.
     */
    public record StepView(int order, String stage, String label, String description) {

        public StepView {
            Objects.requireNonNull(stage, "stage");
            Objects.requireNonNull(label, "label");
            Objects.requireNonNull(description, "description");
        }
    }
}
