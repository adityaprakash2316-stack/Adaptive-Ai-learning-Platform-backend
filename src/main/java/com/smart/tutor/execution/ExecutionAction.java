package com.smart.tutor.execution;

/**
 * Execution Action (Chapter 9F -- Execution Plan Generator).
 *
 * <p>The vocabulary of tutoring actions an {@link ExecutionStep} can represent -- one constant
 * per item in the chapter brief's "EXECUTION PLAN SHOULD CONTAIN" section, in the same order.
 * This is the {@code stepType} referred to by that section's "Every execution step should
 * have... Step Type" line: {@link ExecutionStep#action()} carries the value, named {@code
 * action} rather than {@code stepType} because that's what the constant actually describes --
 * the tutoring action the Adaptive Tutor (Chapter 10A) will perform at that step, never the
 * action itself.
 *
 * <p>Deliberately a closed, flat catalog -- unlike {@code PlanningStep.StageType} (13 lesson
 * stages a strategy's teaching flow can draw from), this enum describes the finite set of
 * concrete instructions an execution plan is built out of. {@link ExecutionStepGenerator} maps
 * every upstream {@code PlanningStep.StageType} onto exactly one of these twelve constants; see
 * that class's javadoc for the mapping table.
 */
public enum ExecutionAction {
    INTRODUCTION,
    CONCEPT_EXPLANATION,
    TEACHING_METHOD,
    EXAMPLE,
    PRACTICE,
    DIFFICULTY_PROGRESSION,
    KNOWLEDGE_CHECK,
    REVISION,
    MINI_ASSESSMENT,
    CONFIDENCE_CHECK,
    FEEDBACK_CHECKPOINT,
    SESSION_COMPLETION
}
