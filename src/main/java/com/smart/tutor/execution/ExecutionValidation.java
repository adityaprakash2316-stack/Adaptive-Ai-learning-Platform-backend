package com.smart.tutor.execution;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Execution Validation (Chapter 9F -- Execution Plan Generator).
 *
 * <p>"Validates plan consistency" (chapter brief's RESPONSIBILITIES section) and is, itself,
 * the "Validation Result" the brief's OUTPUT section says {@code ExecutionPlan} must carry --
 * one file covers both, the same way {@code PlanningEvaluation} is both the scoring mechanism
 * and the record type it produces in Chapter 9E. {@link #validate(List)} is a self-contained
 * static factory rather than a separate {@code @Component} validator class, since the chapter
 * brief's own CREATE PACKAGE list names only {@code ExecutionValidation} and not a distinct
 * validator -- {@link ExecutionPlanGenerator} calls {@link #validate(List)} directly on the
 * final ordered step list.
 *
 * <p>Checks four structural properties a well-formed execution plan must satisfy: the step list
 * is non-empty, step numbers are exactly {@code 1..n} with no gaps or duplicates, every
 * dependency references a strictly earlier step number, and the plan ends with a {@code
 * SESSION_COMPLETION} step. Any violation becomes one entry in {@link #issues()}; {@link
 * #valid()} is {@code true} only when {@link #issues()} is empty.
 */
public record ExecutionValidation(boolean valid, List<String> issues, int stepCount) {

    public ExecutionValidation {
        issues = issues == null ? List.of() : List.copyOf(issues);
    }

    public static ExecutionValidation validate(List<ExecutionStep> steps) {
        Objects.requireNonNull(steps, "steps");
        List<String> issues = new ArrayList<>();

        if (steps.isEmpty()) {
            issues.add("Execution plan has no steps.");
            return new ExecutionValidation(false, issues, 0);
        }

        Set<Integer> seenNumbers = new java.util.HashSet<>();
        for (int i = 0; i < steps.size(); i++) {
            ExecutionStep step = steps.get(i);
            int expectedNumber = i + 1;
            if (step.stepNumber() != expectedNumber) {
                issues.add("Step at position " + expectedNumber + " has stepNumber "
                        + step.stepNumber() + " (expected " + expectedNumber + ").");
            }
            if (!seenNumbers.add(step.stepNumber())) {
                issues.add("Duplicate stepNumber " + step.stepNumber() + ".");
            }
            for (Integer dependency : step.dependencies()) {
                if (dependency == null || dependency >= step.stepNumber() || dependency < 1) {
                    issues.add("Step " + step.stepNumber() + " has an invalid dependency: " + dependency + ".");
                }
            }
        }

        ExecutionStep last = steps.get(steps.size() - 1);
        if (last.action() != ExecutionAction.SESSION_COMPLETION) {
            issues.add("Execution plan does not end with a SESSION_COMPLETION step.");
        }

        return new ExecutionValidation(issues.isEmpty(), issues, steps.size());
    }
}
