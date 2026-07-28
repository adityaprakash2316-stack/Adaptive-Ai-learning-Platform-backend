package com.smart.tutor.execution;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Execution Sequence Builder (Chapter 9F -- Execution Plan Generator).
 *
 * <p>"Orders execution steps" (chapter brief's RESPONSIBILITIES section). Takes the raw steps
 * {@link ExecutionStepGenerator} produced and performs the final, defensive ordering pass:
 * stable-sorts by {@link ExecutionStage}'s declaration order ({@code OPENING} before {@code
 * INSTRUCTION} before {@code PRACTICE} before {@code ASSESSMENT} before {@code CLOSING}) so the
 * plan is guaranteed stage-ordered even on the rare occasion the upstream {@code
 * PlanningSequence} wasn't, then renumbers every step {@code 1..n} in the resulting order and
 * rewires each step's {@link ExecutionStep#dependencies()} to a linear chain against the new
 * numbering. {@link #checkpoints(List)} extracts the {@link ExecutionCheckpoint} subset from the
 * final ordered list via {@link ExecutionCheckpoint#forStep(ExecutionStep)}.
 */
@Component
public class ExecutionSequenceBuilder {

    public List<ExecutionStep> order(List<ExecutionStep> steps) {
        List<ExecutionStep> sorted = new ArrayList<>(steps);
        sorted.sort(Comparator.comparingInt(step -> step.stage().ordinal()));

        List<ExecutionStep> renumbered = new ArrayList<>(sorted.size());
        for (int i = 0; i < sorted.size(); i++) {
            ExecutionStep original = sorted.get(i);
            int newNumber = i + 1;
            renumbered.add(new ExecutionStep(
                    newNumber,
                    original.action(),
                    original.stage(),
                    original.description(),
                    original.objective(),
                    original.expectedOutcome(),
                    original.estimatedDurationMinutes(),
                    newNumber == 1 ? List.of() : List.of(newNumber - 1),
                    original.priority()));
        }
        return renumbered;
    }

    public List<ExecutionCheckpoint> checkpoints(List<ExecutionStep> orderedSteps) {
        List<ExecutionCheckpoint> checkpoints = new ArrayList<>();
        for (ExecutionStep step : orderedSteps) {
            ExecutionCheckpoint.forStep(step).ifPresent(checkpoints::add);
        }
        return checkpoints;
    }
}
