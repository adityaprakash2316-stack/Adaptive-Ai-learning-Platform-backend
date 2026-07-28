package com.smart.tutor.planning;

import com.smart.tutor.strategy.StrategyType;

import java.util.List;

/**
 * Planning Profile (Chapter 9E -- Execution Planning Engine).
 *
 * <p>{@link PlanningAnalyzer}'s output: a description of how the selected strategy should be
 * delivered -- teaching style, difficulty progression, explanation style, example style, and
 * the stage order {@link ExecutionPlanner} will turn into a {@link PlanningSequence}. Purely
 * descriptive; a {@code PlanningProfile} carries no confidence, findings, or persistence
 * concerns of its own -- those belong to {@link PlanningConfidence}, {@link
 * PlanningExplanation}, and {@link PlanningFactory} respectively.
 *
 * <p>Nested enums mirror the {@code LearningDiagnosisProfile} convention already used
 * elsewhere in this codebase (e.g. {@code LearningDiagnosisProfile.LearningStyle}) rather than
 * scattering top-level enum files across the package.
 */
public record PlanningProfile(
        StrategyType strategy,
        TeachingStyle teachingStyle,
        DifficultyProgression difficultyProgression,
        ExplanationStyle explanationStyle,
        ExampleStyle exampleStyle,
        List<PlanningStep.StageType> stageOrder) {

    public PlanningProfile {
        stageOrder = stageOrder == null ? List.of() : List.copyOf(stageOrder);
    }

    public enum TeachingStyle { VISUAL, CODE_FIRST, REVISION_FOCUSED, NARRATIVE, PRACTICE_HEAVY, STANDARD }

    public enum DifficultyProgression { GENTLE, STANDARD, STEEP }

    public enum ExplanationStyle { ANIMATED, WALKTHROUGH, SOCRATIC, DIRECT }

    public enum ExampleStyle { SIMPLE, REAL_WORLD, CODE_BASED }
}
