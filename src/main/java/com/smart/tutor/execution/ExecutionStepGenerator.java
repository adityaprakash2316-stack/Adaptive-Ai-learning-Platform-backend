package com.smart.tutor.execution;

import com.smart.tutor.planning.PlanningBlueprint;
import com.smart.tutor.planning.PlanningStep;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Execution Step Generator (Chapter 9F -- Execution Plan Generator).
 *
 * <p>"Creates detailed tutoring actions" (chapter brief's RESPONSIBILITIES section). Maps every
 * {@code PlanningStep} in the source {@code PlanningBlueprint#teachingFlow()} onto exactly one
 * {@link ExecutionAction} (see {@link #actionFor(PlanningStep.StageType)} for the mapping
 * table), then appends a trailing {@code CONFIDENCE_CHECK} after the flow's last {@code
 * MINI_ASSESSMENT}-mapped step (if any) and always appends a final {@code SESSION_COMPLETION}
 * step, since neither concept has an equivalent {@code PlanningStep.StageType} to map from --
 * every execution plan needs a closing step regardless of the strategy it was built for.
 *
 * <p>Receives only a {@code PlanningBlueprint}, per the chapter brief's INPUT section -- never
 * touches {@code DecisionContext}, Reasoning, Learning Diagnosis, Strategy Selection, Prediction,
 * Memory, or the Knowledge Graph. Produces steps in blueprint-flow order with provisional
 * sequential numbering and a linear dependency chain (each step depends on the one immediately
 * before it); {@link ExecutionSequenceBuilder} is responsible for the final, defensive ordering
 * and renumbering, so this class's own numbering is a convenience default, not a guarantee.
 */
@Component
public class ExecutionStepGenerator {

    public List<ExecutionStep> generate(PlanningBlueprint blueprint) {
        List<ExecutionStep> steps = new ArrayList<>();
        int number = 1;

        for (PlanningStep planningStep : blueprint.teachingFlow().steps()) {
            ExecutionAction action = actionFor(planningStep.stage());
            steps.add(buildStep(number, action, planningStep, blueprint));
            number++;
        }

        if (containsAction(steps, ExecutionAction.MINI_ASSESSMENT) && !containsAction(steps, ExecutionAction.CONFIDENCE_CHECK)) {
            steps.add(buildTrailingStep(number++, ExecutionAction.CONFIDENCE_CHECK,
                    "Check the student's confidence following the mini assessment.",
                    "Gauge how confident the student feels after being assessed.",
                    "Confidence level recorded for this stage of the lesson.",
                    2, ExecutionStep.Priority.MEDIUM));
        }

        steps.add(buildTrailingStep(number, ExecutionAction.SESSION_COMPLETION,
                "Close out the tutoring session for strategy " + blueprint.selectedStrategy() + ".",
                "Bring the lesson to a clean, explicit close.",
                "Session marked complete and ready for summary.",
                2, ExecutionStep.Priority.HIGH));

        return steps;
    }

    /**
     * One branch per {@code PlanningStep.StageType} constant (no default), so a new stage type
     * introduced upstream in Chapter 9E fails this mapping at compile time rather than silently
     * producing an unmapped step.
     */
    ExecutionAction actionFor(PlanningStep.StageType stage) {
        return switch (stage) {
            case INTRODUCTION -> ExecutionAction.INTRODUCTION;
            case PROBLEM_STATEMENT -> ExecutionAction.CONCEPT_EXPLANATION;
            case VISUAL_AID, ANIMATED_EXPLANATION, CODE_WALKTHROUGH -> ExecutionAction.TEACHING_METHOD;
            case EXAMPLE -> ExecutionAction.EXAMPLE;
            case DEBUGGING_EXERCISE, PRACTICE -> ExecutionAction.PRACTICE;
            case REVISION -> ExecutionAction.REVISION;
            case ASSESSMENT -> ExecutionAction.MINI_ASSESSMENT;
            case FEEDBACK -> ExecutionAction.FEEDBACK_CHECKPOINT;
            case REVIEW -> ExecutionAction.KNOWLEDGE_CHECK;
            case CONCEPT_TRANSITION -> ExecutionAction.DIFFICULTY_PROGRESSION;
        };
    }

    private ExecutionStep buildStep(int number, ExecutionAction action, PlanningStep planningStep, PlanningBlueprint blueprint) {
        return new ExecutionStep(
                number,
                action,
                ExecutionStage.of(action),
                planningStep.description(),
                objectiveFor(action, blueprint),
                expectedOutcomeFor(action),
                durationFor(action),
                number == 1 ? List.of() : List.of(number - 1),
                priorityFor(action));
    }

    private ExecutionStep buildTrailingStep(int number, ExecutionAction action, String description,
                                             String objective, String expectedOutcome, int durationMinutes,
                                             ExecutionStep.Priority priority) {
        return new ExecutionStep(
                number, action, ExecutionStage.of(action), description, objective, expectedOutcome,
                durationMinutes, number == 1 ? List.of() : List.of(number - 1), priority);
    }

    private boolean containsAction(List<ExecutionStep> steps, ExecutionAction action) {
        return steps.stream().anyMatch(step -> step.action() == action);
    }

    private String objectiveFor(ExecutionAction action, PlanningBlueprint blueprint) {
        return switch (action) {
            case INTRODUCTION -> "Orient the student to what this lesson will cover.";
            case CONCEPT_EXPLANATION -> "State the problem or concept the lesson addresses.";
            case TEACHING_METHOD -> "Deliver the concept using a " + blueprint.selectedStrategy() + " teaching method.";
            case EXAMPLE -> "Illustrate the concept with a worked example.";
            case PRACTICE -> "Have the student apply the concept independently.";
            case DIFFICULTY_PROGRESSION -> "Advance the difficulty in line with the planned progression.";
            case KNOWLEDGE_CHECK -> "Confirm retention of what has been covered so far.";
            case REVISION -> "Revisit the concept before moving on.";
            case MINI_ASSESSMENT -> "Assess understanding of the concept.";
            case CONFIDENCE_CHECK -> "Gauge the student's confidence in the material.";
            case FEEDBACK_CHECKPOINT -> "Give the student feedback on their attempt.";
            case SESSION_COMPLETION -> "Bring the tutoring session to a close.";
        };
    }

    private String expectedOutcomeFor(ExecutionAction action) {
        return switch (action) {
            case INTRODUCTION -> "Student understands what the lesson will cover.";
            case CONCEPT_EXPLANATION -> "Student understands the problem being solved.";
            case TEACHING_METHOD -> "Student has been shown the concept via the chosen method.";
            case EXAMPLE -> "Student has seen the concept applied in a concrete example.";
            case PRACTICE -> "Student has attempted the concept independently.";
            case DIFFICULTY_PROGRESSION -> "Difficulty has advanced appropriately for the student.";
            case KNOWLEDGE_CHECK -> "Retention gap, if any, has been identified.";
            case REVISION -> "Concept has been reinforced before continuing.";
            case MINI_ASSESSMENT -> "Understanding of the concept has been measured.";
            case CONFIDENCE_CHECK -> "Confidence level has been recorded.";
            case FEEDBACK_CHECKPOINT -> "Student has received actionable feedback.";
            case SESSION_COMPLETION -> "Session has been explicitly closed out.";
        };
    }

    private int durationFor(ExecutionAction action) {
        return switch (action) {
            case INTRODUCTION -> 3;
            case CONCEPT_EXPLANATION -> 5;
            case TEACHING_METHOD -> 7;
            case EXAMPLE -> 5;
            case PRACTICE -> 10;
            case DIFFICULTY_PROGRESSION -> 5;
            case KNOWLEDGE_CHECK -> 4;
            case REVISION -> 5;
            case MINI_ASSESSMENT -> 8;
            case CONFIDENCE_CHECK -> 2;
            case FEEDBACK_CHECKPOINT -> 3;
            case SESSION_COMPLETION -> 2;
        };
    }

    private ExecutionStep.Priority priorityFor(ExecutionAction action) {
        return switch (action) {
            case MINI_ASSESSMENT, SESSION_COMPLETION -> ExecutionStep.Priority.CRITICAL;
            case PRACTICE, FEEDBACK_CHECKPOINT, KNOWLEDGE_CHECK -> ExecutionStep.Priority.HIGH;
            case INTRODUCTION, CONCEPT_EXPLANATION, TEACHING_METHOD, EXAMPLE, REVISION, DIFFICULTY_PROGRESSION ->
                    ExecutionStep.Priority.MEDIUM;
            case CONFIDENCE_CHECK -> ExecutionStep.Priority.LOW;
        };
    }
}
