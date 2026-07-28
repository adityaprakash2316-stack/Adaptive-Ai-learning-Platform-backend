package com.smart.tutor.execution;

import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.planning.PlanningBlueprint;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Execution Factory (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Assembles the final {@link ExecutionPlan} from the source {@code PlanningBlueprint}, the
 * ordered {@link ExecutionStep} list {@link ExecutionSequenceBuilder} produced, the {@link
 * ExecutionCheckpoint} list extracted from it, and the {@link ExecutionValidation} result.
 * Mirrors {@code PlanningFactory}'s role as the final assembly step: it's the only class in
 * this package that computes {@link ExecutionConfidence}, builds the {@link
 * ExecutionExplanation} findings, and writes the {@link ExecutionSummary}.
 */
@Component
public class ExecutionFactory {

    public ExecutionPlan build(PlanningBlueprint blueprint, List<ExecutionStep> steps,
                                List<ExecutionCheckpoint> checkpoints, ExecutionValidation validation) {
        double stageCoverage = stageCoverage(steps);
        ExecutionConfidence confidence = buildConfidence(blueprint, validation, stageCoverage);
        ExecutionExplanation explanation = buildExplanation(blueprint, validation, stageCoverage);
        ExecutionSummary summary = buildSummary(blueprint, steps, checkpoints, stageCoverage);
        int estimatedDuration = steps.stream().mapToInt(ExecutionStep::estimatedDurationMinutes).sum();

        return new ExecutionPlan(
                "exec-" + UUID.randomUUID(),
                blueprint.blueprintId(),
                blueprint.studentId(),
                blueprint.sessionId(),
                steps,
                checkpoints,
                confidence,
                summary,
                explanation,
                validation,
                estimatedDuration,
                LocalDateTime.now());
    }

    /** Fraction of the five {@link ExecutionStage} constants represented among {@code steps}. */
    private double stageCoverage(List<ExecutionStep> steps) {
        Set<ExecutionStage> present = steps.stream().map(ExecutionStep::stage).collect(Collectors.toSet());
        return present.size() / (double) ExecutionStage.values().length;
    }

    private ExecutionConfidence buildConfidence(PlanningBlueprint blueprint, ExecutionValidation validation,
                                                 double stageCoverage) {
        double validationScore = validation.valid() ? 1.0 : 0.0;
        double overall = (validationScore + stageCoverage) / 2.0;
        return new ExecutionConfidence(overall, blueprint.confidence().overall(), stageCoverage);
    }

    private ExecutionExplanation buildExplanation(PlanningBlueprint blueprint, ExecutionValidation validation,
                                                   double stageCoverage) {
        List<DecisionReason> findings = new ArrayList<>();
        findings.add(DecisionReason.info("EXECUTION_PLAN_CREATED",
                "Execution plan generated from blueprint " + blueprint.blueprintId() + "."));

        if (!validation.valid()) {
            findings.add(DecisionReason.warning("EXECUTION_PLAN_VALIDATION_FAILED",
                    "Execution plan failed validation: " + validation.issues() + "."));
        }
        if (stageCoverage < 1.0) {
            findings.add(DecisionReason.warning("EXECUTION_PLAN_LOW_STAGE_COVERAGE",
                    "Execution plan does not cover every session stage (coverage=" + stageCoverage + ")."));
        }
        return ExecutionExplanation.of(findings);
    }

    private ExecutionSummary buildSummary(PlanningBlueprint blueprint, List<ExecutionStep> steps,
                                           List<ExecutionCheckpoint> checkpoints, double stageCoverage) {
        int totalMinutes = steps.stream().mapToInt(ExecutionStep::estimatedDurationMinutes).sum();
        String headline = "Student " + blueprint.studentId() + " will follow a " + steps.size()
                + "-step execution plan (" + totalMinutes + " min) built from strategy " + blueprint.selectedStrategy() + ".";

        List<String> highlights = new ArrayList<>();
        highlights.add("Total steps: " + steps.size());
        highlights.add("Checkpoints: " + checkpoints.size());
        highlights.add("Estimated duration: " + totalMinutes + " minutes");
        highlights.add("Stage coverage: " + Math.round(stageCoverage * 100) + "%");
        return ExecutionSummary.of(headline, highlights);
    }
}
