package com.smart.tutor.execution;

import com.smart.tutor.execution.dto.ExecutionDTO;
import org.springframework.stereotype.Component;

/**
 * Execution Mapper (Chapter 9F -- Execution Plan Generator).
 *
 * <p>{@link ExecutionPlan} -> {@link ExecutionDTO}, mirroring {@code PlanningMapper#toDto}.
 * {@code ExecutionController} (next batch) will call this directly, the same way {@code
 * PlanningController#create} calls {@code PlanningMapper#toDto} itself rather than having
 * {@code ExecutionPlanService} return a DTO.
 */
@Component
public class ExecutionMapper {

    public ExecutionDTO toDto(ExecutionPlan plan) {
        return new ExecutionDTO(
                plan.executionPlanId(),
                plan.blueprintId(),
                plan.studentId(),
                plan.sessionId(),
                plan.steps().stream().map(this::toStepView).toList(),
                plan.checkpoints().stream().map(this::toCheckpointView).toList(),
                plan.confidence().overall(),
                plan.confidence().isReliable(),
                plan.confidence().stageCoverage(),
                plan.validation().valid(),
                plan.validation().issues(),
                plan.summary().headline(),
                plan.summary().highlights(),
                plan.estimatedSessionDurationMinutes(),
                plan.generatedAt());
    }

    private ExecutionDTO.StepView toStepView(ExecutionStep step) {
        return new ExecutionDTO.StepView(
                step.stepNumber(),
                step.action().name(),
                step.stage().name(),
                step.description(),
                step.objective(),
                step.expectedOutcome(),
                step.estimatedDurationMinutes(),
                step.dependencies(),
                step.priority().name());
    }

    private ExecutionDTO.CheckpointView toCheckpointView(ExecutionCheckpoint checkpoint) {
        return new ExecutionDTO.CheckpointView(
                checkpoint.stepNumber(), checkpoint.type().name(), checkpoint.description(), checkpoint.blocking());
    }
}
