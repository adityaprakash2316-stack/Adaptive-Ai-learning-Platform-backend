package com.smart.tutor.planning;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Execution Planner (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Turns a {@link PlanningProfile}'s stage order into the finished {@link PlanningSequence}:
 * one {@link PlanningStep} per stage, each carrying a teacher-facing label and description.
 * Pure function of a {@code PlanningProfile} -- no persistence, no confidence, no findings;
 * those are {@link PlanningFactory}'s job once this sequence is handed back to it.
 */
@Component
public class ExecutionPlanner {

    public PlanningSequence plan(PlanningProfile profile) {
        List<PlanningStep> steps = new ArrayList<>();
        int order = 1;
        for (PlanningStep.StageType stage : profile.stageOrder()) {
            steps.add(new PlanningStep(order++, stage, label(stage), description(stage, profile)));
        }
        return new PlanningSequence(steps);
    }

    private String label(PlanningStep.StageType stage) {
        return switch (stage) {
            case INTRODUCTION -> "Introduce Concept";
            case PROBLEM_STATEMENT -> "Problem Statement";
            case VISUAL_AID -> "Show Diagram";
            case ANIMATED_EXPLANATION -> "Animated Explanation";
            case CODE_WALKTHROUGH -> "Code Walkthrough";
            case EXAMPLE -> "Example";
            case DEBUGGING_EXERCISE -> "Debugging Exercise";
            case PRACTICE -> "Practice";
            case REVISION -> "Revision";
            case ASSESSMENT -> "Assessment";
            case FEEDBACK -> "Feedback";
            case REVIEW -> "Review";
            case CONCEPT_TRANSITION -> "Concept Transition";
        };
    }

    private String description(PlanningStep.StageType stage, PlanningProfile profile) {
        return switch (stage) {
            case INTRODUCTION -> "Introduce the concept using a " + profile.teachingStyle() + " teaching style.";
            case PROBLEM_STATEMENT -> "State the problem the lesson will solve.";
            case VISUAL_AID -> "Show a diagram illustrating the concept.";
            case ANIMATED_EXPLANATION -> "Walk through an animated explanation of the concept.";
            case CODE_WALKTHROUGH -> "Walk through a code example that demonstrates the concept.";
            case EXAMPLE -> "Work through a " + profile.exampleStyle() + " example.";
            case DEBUGGING_EXERCISE -> "Debug a small piece of broken code to reinforce the concept.";
            case PRACTICE -> "Practice applying the concept independently.";
            case REVISION -> "Revisit the concept before moving on.";
            case ASSESSMENT -> "Assess understanding of the concept.";
            case FEEDBACK -> "Give feedback on the student's attempt.";
            case REVIEW -> "Review what was covered in this lesson.";
            case CONCEPT_TRANSITION -> "Transition to the next concept.";
        };
    }
}
