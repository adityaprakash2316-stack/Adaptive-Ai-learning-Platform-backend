package com.smart.tutor.difficulty;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class MasteryThresholdEvaluator {

    private static final double GAP_PENALTY_PER_ITEM = 0.08;
    private static final double READINESS_LOWER_BOUND = 0.6;

    public Result evaluate(DifficultyContext context) {
        Objects.requireNonNull(context, "context");

        int gapCount = context.gapMasteryGapCount() + context.gapForgottenConceptCount()
                + context.gapPrerequisiteGapCount();
        double readiness = context.analyticsMasteryValue() - gapCount * GAP_PENALTY_PER_ITEM;
        readiness = Math.max(0.0, Math.min(1.0, readiness));

        boolean readyForAdvancement = readiness >= READINESS_LOWER_BOUND && context.gapPrerequisiteGapCount() == 0;

        double confidenceValue = Math.min(1.0, 0.5 + context.strongConcepts().size() * 0.03
                + context.weakConcepts().size() * -0.02);
        confidenceValue = Math.max(0.2, confidenceValue);

        String reason = "Mastery band " + context.analyticsMasteryBand() + " combined with " + gapCount
                + " outstanding gap(s) (mastery/forgotten/prerequisite) results in readiness score "
                + String.format("%.2f", readiness) + ".";

        return new Result(readyForAdvancement, DifficultyScore.of(readiness), DifficultyConfidence.of(confidenceValue),
                reason);
    }

    public record Result(boolean readyForAdvancement, DifficultyScore readinessScore, DifficultyConfidence confidence,
                          String reason) {
        public Result {
            Objects.requireNonNull(readinessScore, "readinessScore");
            Objects.requireNonNull(confidence, "confidence");
            Objects.requireNonNull(reason, "reason");
        }
    }
}
