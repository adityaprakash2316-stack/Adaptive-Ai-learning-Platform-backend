package com.smart.tutor.execution;

import com.smart.tutor.planning.PlanningBlueprint;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Execution Plan Generator (Chapter 9F -- Execution Plan Generator).
 *
 * <p>"Coordinates execution plan generation" (chapter brief's RESPONSIBILITIES section) --
 * generates the raw steps via {@link ExecutionStepGenerator}, orders and renumbers them via
 * {@link ExecutionSequenceBuilder}, extracts checkpoints from the ordered list, validates the
 * result via {@link ExecutionValidation#validate(List)}, and hands everything to {@link
 * ExecutionFactory} for the finished {@link ExecutionPlan}. Pure and stateless, mirroring {@code
 * ExecutionPlanningEngine} in Chapter 9E: no persistence, no metrics, no events. Those belong to
 * {@link ExecutionPlanService}, which wraps this generator.
 *
 * <p>Receives only a {@code PlanningBlueprint}, per the chapter brief's INPUT section -- this is
 * the top-level entry point that enforces that boundary for the whole {@code execution}
 * package, mirroring {@code ExecutionPlanningEngine.plan(StrategyResult)}'s own role for {@code
 * StrategyResult} in Chapter 9E.
 */
@Component
public class ExecutionPlanGenerator {

    private final ExecutionStepGenerator stepGenerator;
    private final ExecutionSequenceBuilder sequenceBuilder;
    private final ExecutionFactory factory;

    public ExecutionPlanGenerator(ExecutionStepGenerator stepGenerator, ExecutionSequenceBuilder sequenceBuilder,
                                   ExecutionFactory factory) {
        this.stepGenerator = stepGenerator;
        this.sequenceBuilder = sequenceBuilder;
        this.factory = factory;
    }

    public ExecutionPlan generate(PlanningBlueprint blueprint) {
        List<ExecutionStep> rawSteps = stepGenerator.generate(blueprint);
        List<ExecutionStep> orderedSteps = sequenceBuilder.order(rawSteps);
        List<ExecutionCheckpoint> checkpoints = sequenceBuilder.checkpoints(orderedSteps);
        ExecutionValidation validation = ExecutionValidation.validate(orderedSteps);
        return factory.build(blueprint, orderedSteps, checkpoints, validation);
    }
}
