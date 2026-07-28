package com.smart.tutor.planning;

import com.smart.tutor.planning.dto.PlanningDTO;
import org.springframework.stereotype.Component;

/**
 * Planning Mapper (Chapter 9E -- Execution Planning Engine).
 *
 * <p>{@link PlanningBlueprint} -> {@link PlanningDTO}, mirroring {@code StrategyMapper#toDto}.
 * {@code PlanningController} (next batch) will call this directly, the same way {@code
 * StrategyController#select} calls {@code StrategyMapper#toDto} itself rather than having
 * {@code StrategySelectionService} return a DTO.
 *
 * <p><b>Forward dependency:</b> {@link PlanningDTO} ships in the next batch (planning/dto/).
 * Its expected shape is documented on {@link #toDto(PlanningBlueprint)} below so the two stay
 * in sync when that file is generated.
 */
@Component
public class PlanningMapper {

    /**
     * Expected {@code PlanningDTO} constructor shape:
     * {@code (String blueprintId, Long studentId, Long sessionId, String strategyId, String
     * selectedStrategy, double confidenceOverall, boolean reliable, String
     * difficultyProgression, List<PlanningDTO.StepView> teachingFlow, Integer
     * practicePosition, Integer assessmentPosition, Integer revisionPosition, String headline,
     * List<String> highlights, LocalDateTime createdAt)} with a nested {@code
     * PlanningDTO.StepView(int order, String stage, String label, String description)} record
     * for {@link PlanningStep}.
     */
    public PlanningDTO toDto(PlanningBlueprint blueprint) {
        return new PlanningDTO(
                blueprint.blueprintId(),
                blueprint.studentId(),
                blueprint.sessionId(),
                blueprint.strategyId(),
                blueprint.selectedStrategy().name(),
                blueprint.confidence().overall(),
                blueprint.confidence().isReliable(),
                blueprint.difficultyProgression().name(),
                blueprint.teachingFlow().steps().stream().map(this::toStepView).toList(),
                blueprint.practicePosition(),
                blueprint.assessmentPosition(),
                blueprint.revisionPosition(),
                blueprint.teacherSummary().headline(),
                blueprint.teacherSummary().highlights(),
                blueprint.createdAt());
    }

    private PlanningDTO.StepView toStepView(PlanningStep step) {
        return new PlanningDTO.StepView(step.order(), step.stage().name(), step.label(), step.description());
    }
}
