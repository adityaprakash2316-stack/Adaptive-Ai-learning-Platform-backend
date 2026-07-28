package com.smart.tutor.planning;

import com.smart.tutor.strategy.StrategyType;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.smart.tutor.planning.PlanningStep.StageType.*;

/**
 * Planning Analyzer (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Determines how the selected strategy should be delivered: teaching style, difficulty
 * progression, explanation style, example style, and stage order. Pure function of a {@link
 * PlanningContext} -- no repository access, no calls back to Strategy Selection, Learning
 * Diagnosis, Reasoning, DecisionContext, or Memory (see the brief's INPUT section). The two
 * worked examples in the brief (Visual Learning, Code First) are implemented as their own
 * branches below; every other {@link StrategyType} constant -- including ones not present in
 * this batch's visible source -- falls through to {@link #defaultProfile(PlanningContext)} so
 * the analyzer never throws on an unrecognized strategy.
 */
@Component
public class PlanningAnalyzer {

    public PlanningProfile analyze(PlanningContext context) {
        return switch (context.selectedStrategy()) {
            case VISUAL_LEARNING -> visualLearningProfile(context);
            case CODE_FIRST -> codeFirstProfile(context);
            case REVISION -> revisionProfile(context);
            default -> defaultProfile(context);
        };
    }

    /**
     * Introduce Concept -> Show Diagram -> Animated Explanation -> Simple Example -> Practice
     * -> Assessment, exactly as given in the brief's EXAMPLES section.
     */
    private PlanningProfile visualLearningProfile(PlanningContext context) {
        return new PlanningProfile(
                context.selectedStrategy(),
                PlanningProfile.TeachingStyle.VISUAL,
                PlanningProfile.DifficultyProgression.GENTLE,
                PlanningProfile.ExplanationStyle.ANIMATED,
                PlanningProfile.ExampleStyle.SIMPLE,
                List.of(INTRODUCTION, VISUAL_AID, ANIMATED_EXPLANATION, EXAMPLE, PRACTICE, ASSESSMENT));
    }

    /**
     * Problem Statement -> Code Walkthrough -> Debugging Exercise -> Practice Problem ->
     * Assessment, exactly as given in the brief's EXAMPLES section.
     */
    private PlanningProfile codeFirstProfile(PlanningContext context) {
        return new PlanningProfile(
                context.selectedStrategy(),
                PlanningProfile.TeachingStyle.CODE_FIRST,
                PlanningProfile.DifficultyProgression.STANDARD,
                PlanningProfile.ExplanationStyle.WALKTHROUGH,
                PlanningProfile.ExampleStyle.CODE_BASED,
                List.of(PROBLEM_STATEMENT, CODE_WALKTHROUGH, DEBUGGING_EXERCISE, PRACTICE, ASSESSMENT));
    }

    /**
     * Not one of the brief's two worked examples -- a reasonable extrapolation of the same
     * pattern for a revision-oriented strategy: re-introduce the concept, re-practice it, give
     * feedback, then assess and review.
     */
    private PlanningProfile revisionProfile(PlanningContext context) {
        return new PlanningProfile(
                context.selectedStrategy(),
                PlanningProfile.TeachingStyle.REVISION_FOCUSED,
                PlanningProfile.DifficultyProgression.GENTLE,
                PlanningProfile.ExplanationStyle.DIRECT,
                PlanningProfile.ExampleStyle.SIMPLE,
                List.of(REVISION, EXAMPLE, PRACTICE, FEEDBACK, ASSESSMENT, REVIEW));
    }

    /**
     * Generic fallback for any {@link StrategyType} constant this analyzer doesn't recognize by
     * name -- keeps the engine total rather than throwing when Chapter 9D introduces strategy
     * types this chapter hasn't been taught about yet.
     */
    private PlanningProfile defaultProfile(PlanningContext context) {
        return new PlanningProfile(
                context.selectedStrategy(),
                PlanningProfile.TeachingStyle.STANDARD,
                PlanningProfile.DifficultyProgression.STANDARD,
                PlanningProfile.ExplanationStyle.DIRECT,
                PlanningProfile.ExampleStyle.SIMPLE,
                List.of(INTRODUCTION, EXAMPLE, PRACTICE, ASSESSMENT, REVIEW));
    }
}
