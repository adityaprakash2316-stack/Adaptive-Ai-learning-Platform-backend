package com.smart.tutor.execution;

import com.smart.tutor.planning.PlanningBlueprint;
import com.smart.tutor.planning.PlanningProfile;
import com.smart.tutor.strategy.StrategyType;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Execution Context (Chapter 9F -- Execution Plan Generator).
 *
 * <p>The extraction boundary off {@code PlanningBlueprint} -- mirrors the role {@code
 * PlanningContext} played in front of {@code StrategyResult} in Chapter 9E. {@link
 * #from(PlanningBlueprint)} copies out every field this chapter's downstream types could
 * plausibly need into a plain, immutable snapshot with no live reference back to {@code
 * PlanningBlueprint}, {@code PlanningConfidence}, {@code PlanningSequence}, or anything further
 * upstream ({@code StrategyResult}, {@code LearningDiagnosisResult}, {@code ReasoningResult},
 * {@code DecisionContext}). That keeps the chapter brief's "receives ONLY PlanningBlueprint,
 * never directly access DecisionContext / Reasoning Engine / Learning Diagnosis / Strategy
 * Selection / Prediction Engine / Memory / Knowledge Graph" boundary available as a mechanical
 * guarantee for any future consumer that wants a decoupled snapshot rather than the live
 * blueprint.
 *
 * <p><b>Note on current wiring:</b> {@link ExecutionPlanGenerator}, {@link
 * ExecutionStepGenerator}, and {@link ExecutionFactory} shipped in Batch 1 and already take
 * {@code PlanningBlueprint} directly rather than an {@code ExecutionContext} -- unlike Chapter
 * 9E, where {@code PlanningContext} was the very first type introduced and every other class in
 * the {@code planning} package was written against it from the start. Per this project's
 * standing instruction to never rewrite a completed module, those three classes are left as
 * they are. This type is therefore provided as a ready-to-use extraction boundary for future
 * consumers -- e.g. Chapter 10A's Adaptive Tutor, or a future audit/analytics path -- that want
 * a snapshot of the blueprint without holding a live reference to it, rather than as something
 * currently sitting on the Batch 1 generation call path.
 */
public record ExecutionContext(
        String blueprintId,
        Long studentId,
        Long sessionId,
        String strategyId,
        StrategyType selectedStrategy,
        double planningConfidenceOverall,
        boolean planningReliable,
        double sequenceCompleteness,
        PlanningProfile.DifficultyProgression difficultyProgression,
        int stepCount,
        Integer practicePosition,
        Integer assessmentPosition,
        Integer revisionPosition,
        LocalDateTime blueprintCreatedAt) {

    public ExecutionContext {
        Objects.requireNonNull(blueprintId, "blueprintId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(selectedStrategy, "selectedStrategy");
        Objects.requireNonNull(difficultyProgression, "difficultyProgression");
    }

    /**
     * Copies every field this chapter needs out of a {@code PlanningBlueprint}. Intended to be
     * called exactly once per blueprint, at the top of whatever future call path adopts it --
     * nothing below that call should ever see the {@code PlanningBlueprint} itself again, the
     * same discipline {@code PlanningContext.from(StrategyResult)} enforces in Chapter 9E.
     */
    public static ExecutionContext from(PlanningBlueprint blueprint) {
        Objects.requireNonNull(blueprint, "blueprint");
        return new ExecutionContext(
                blueprint.blueprintId(),
                blueprint.studentId(),
                blueprint.sessionId(),
                blueprint.strategyId(),
                blueprint.selectedStrategy(),
                blueprint.confidence().overall(),
                blueprint.confidence().isReliable(),
                blueprint.confidence().sequenceCompleteness(),
                blueprint.difficultyProgression(),
                blueprint.teachingFlow().size(),
                blueprint.practicePosition(),
                blueprint.assessmentPosition(),
                blueprint.revisionPosition(),
                blueprint.createdAt());
    }

    public boolean hasRevisionStage() {
        return revisionPosition != null;
    }
}
