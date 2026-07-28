package com.smart.tutor.difficulty;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class ChallengeLevelEvaluator {

    private static final double CONFIDENCE_WEIGHT = 0.4;
    private static final double ENGAGEMENT_WEIGHT = 0.3;
    private static final double GAP_SEVERITY_WEIGHT = 0.3;
    private static final double INCREASE_LOWER_BOUND = 0.65;
    private static final double DECREASE_UPPER_BOUND = 0.35;

    public Result evaluate(DifficultyContext context) {
        Objects.requireNonNull(context, "context");

        double avgConfidence = averageConfidence(context.interactions());
        double balance = avgConfidence * CONFIDENCE_WEIGHT
                + context.analyticsEngagementValue() * ENGAGEMENT_WEIGHT
                + (1.0 - context.gapSeverityValue()) * GAP_SEVERITY_WEIGHT;
        balance = Math.max(0.0, Math.min(1.0, balance));

        Balance direction;
        if (balance >= INCREASE_LOWER_BOUND) {
            direction = Balance.CAN_INCREASE;
        } else if (balance <= DECREASE_UPPER_BOUND) {
            direction = Balance.SHOULD_DECREASE;
        } else {
            direction = Balance.BALANCED;
        }

        double confidenceValue = context.interactions().isEmpty()
                ? 0.3 : Math.min(1.0, 0.4 + context.interactions().size() * 0.05);

        String reason = "Average interaction confidence " + String.format("%.2f", avgConfidence)
                + " with engagement band " + context.analyticsEngagementBand()
                + " and knowledge gap severity band " + context.gapSeverityBand()
                + " yields challenge balance " + direction + ".";

        return new Result(direction, DifficultyScore.of(balance), DifficultyConfidence.of(confidenceValue), reason);
    }

    private double averageConfidence(List<DifficultyContext.InteractionSnapshot> interactions) {
        if (interactions.isEmpty()) {
            return 0.5;
        }
        return interactions.stream().mapToDouble(DifficultyContext.InteractionSnapshot::confidenceScore)
                .average().orElse(0.5);
    }

    public enum Balance { SHOULD_DECREASE, BALANCED, CAN_INCREASE }

    public record Result(Balance balance, DifficultyScore challengeBalanceScore, DifficultyConfidence confidence,
                          String reason) {
        public Result {
            Objects.requireNonNull(balance, "balance");
            Objects.requireNonNull(challengeBalanceScore, "challengeBalanceScore");
            Objects.requireNonNull(confidence, "confidence");
            Objects.requireNonNull(reason, "reason");
        }
    }
}
