package com.smart.tutor.planning;

import com.smart.tutor.decisioncontext.DecisionReason;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Planning Factory (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Assembles the final {@link PlanningBlueprint} from a {@link PlanningContext}, the {@link
 * PlanningProfile} {@link PlanningAnalyzer} produced, and the {@link PlanningSequence} {@link
 * ExecutionPlanner} built from it. Mirrors {@code StrategyFactory}'s role as the final assembly
 * step: it's the only class in this package that computes {@link PlanningConfidence}, builds
 * the {@link PlanningExplanation} findings, and writes the {@link PlanningSummary}.
 */
@Component
public class PlanningFactory {

    public PlanningBlueprint build(PlanningContext context, PlanningProfile profile, PlanningSequence sequence) {
        List<PlanningEvaluation> evaluations = evaluate(context, sequence);
        PlanningConfidence confidence = buildConfidence(context, sequence, evaluations);
        PlanningExplanation explanation = buildExplanation(context, evaluations);
        PlanningSummary summary = buildSummary(context, profile, sequence);

        return new PlanningBlueprint(
                "plan-" + UUID.randomUUID(),
                context.studentId(),
                context.sessionId(),
                context.strategyId(),
                context.selectedStrategy(),
                confidence,
                sequence,
                profile.difficultyProgression(),
                sequence.positionOf(PlanningStep.StageType.PRACTICE).orElse(null),
                sequence.positionOf(PlanningStep.StageType.ASSESSMENT).orElse(null),
                sequence.positionOf(PlanningStep.StageType.REVISION).orElse(null),
                summary,
                explanation,
                LocalDateTime.now());
    }

    /**
     * Scores each criterion this factory checks the candidate blueprint against. Not part of
     * {@code PlanningBlueprint}'s output shape -- feeds {@link #buildConfidence} and {@link
     * #buildExplanation} only.
     */
    List<PlanningEvaluation> evaluate(PlanningContext context, PlanningSequence sequence) {
        List<PlanningEvaluation> evaluations = new ArrayList<>();
        evaluations.add(new PlanningEvaluation(
                "STRATEGY_CONFIDENCE",
                context.strategyConfidenceOverall(),
                context.strategyReliable(),
                "Confidence carried over from the upstream StrategyResult."));

        double completeness = sequenceCompleteness(sequence);
        evaluations.add(new PlanningEvaluation(
                "SEQUENCE_COMPLETENESS",
                completeness,
                completeness >= 1.0,
                "Whether the teaching flow includes both a practice stage and an assessment stage."));

        double stageCoverage = Math.min(1.0, sequence.size() / 4.0);
        evaluations.add(new PlanningEvaluation(
                "STAGE_COVERAGE",
                stageCoverage,
                sequence.size() >= 3,
                "Number of distinct lesson stages produced for this strategy."));

        return evaluations;
    }

    private double sequenceCompleteness(PlanningSequence sequence) {
        int present = 0;
        if (sequence.positionOf(PlanningStep.StageType.PRACTICE).isPresent()) present++;
        if (sequence.positionOf(PlanningStep.StageType.ASSESSMENT).isPresent()) present++;
        return present / 2.0;
    }

    private PlanningConfidence buildConfidence(PlanningContext context, PlanningSequence sequence,
                                                List<PlanningEvaluation> evaluations) {
        double overall = evaluations.stream().mapToDouble(PlanningEvaluation::score).average().orElse(0.0);
        return new PlanningConfidence(overall, context.strategyConfidenceOverall(), sequenceCompleteness(sequence));
    }

    private PlanningExplanation buildExplanation(PlanningContext context, List<PlanningEvaluation> evaluations) {
        List<DecisionReason> findings = new ArrayList<>();
        findings.add(DecisionReason.info("PLAN_CREATED",
                "Execution blueprint created for strategy " + context.selectedStrategy() + "."));

        if (!context.strategyReliable()) {
            findings.add(DecisionReason.warning("PLAN_UNRELIABLE_STRATEGY",
                    "Upstream StrategyResult was not marked reliable; blueprint confidence is capped accordingly."));
        }
        if (context.hasAlternatives()) {
            findings.add(DecisionReason.info("PLAN_ALTERNATIVES_AVAILABLE",
                    "Alternative strategies were available: " + context.alternativeStrategies() + "."));
        }
        for (PlanningEvaluation evaluation : evaluations) {
            if (!evaluation.satisfied()) {
                findings.add(DecisionReason.warning("PLAN_" + evaluation.criterion() + "_LOW", evaluation.rationale()));
            }
        }
        return PlanningExplanation.of(findings);
    }

    private PlanningSummary buildSummary(PlanningContext context, PlanningProfile profile, PlanningSequence sequence) {
        String headline = "Student " + context.studentId() + " will follow a " + profile.teachingStyle()
                + " teaching flow with " + sequence.size() + " stages.";

        List<String> highlights = new ArrayList<>();
        highlights.add("Selected strategy: " + context.selectedStrategy());
        sequence.positionOf(PlanningStep.StageType.PRACTICE)
                .ifPresent(position -> highlights.add("Practice at stage " + position));
        sequence.positionOf(PlanningStep.StageType.ASSESSMENT)
                .ifPresent(position -> highlights.add("Assessment at stage " + position));
        sequence.positionOf(PlanningStep.StageType.REVISION)
                .ifPresent(position -> highlights.add("Revision at stage " + position));
        if (context.hasAlternatives()) {
            highlights.add("Alternative strategies considered: " + context.alternativeStrategies());
        }
        return PlanningSummary.of(headline, highlights);
    }
}
