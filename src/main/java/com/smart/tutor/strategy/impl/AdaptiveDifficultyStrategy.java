package com.smart.tutor.strategy.impl;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningStabilityLevel;
import com.smart.tutor.strategy.StrategyContext;
import com.smart.tutor.strategy.StrategyType;
import com.smart.tutor.strategy.TeachingStrategy;
import org.springframework.stereotype.Component;

/**
 * Adaptive Difficulty Strategy (Chapter 9D -- Strategy Selection
 * Engine).
 *
 * Difficulty that shifts turn-by-turn rather than committing to one
 * fixed level for the session -- the strategy this chapter reaches for
 * when the diagnosis itself is the thing that's unsettled, not the
 * student's foundation or motivation specifically. Rewards {@link
 * LearningStabilityLevel#MODERATE}/{@code UNSTABLE} standing (an
 * unsettled trend is exactly what a moving difficulty target can track)
 * and low {@code classificationConsistency} -- the "Consistency"
 * evaluation criterion this chapter reads directly off {@code
 * LearningDiagnosisConfidence} (see {@code StrategyContext}'s javadoc):
 * a diagnosis whose own classifications don't agree with each other is
 * a poor basis for committing to one fixed-difficulty strategy.
 *
 * Considers: Learning Stability (Behavior Patterns proxy), Consistency.
 */
@Component
public class AdaptiveDifficultyStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.ADAPTIVE_DIFFICULTY;
    }

    @Override
    public double score(StrategyContext context) {
        double stabilityFit = switch (context.learningStability()) {
            case UNSTABLE -> 0.5;
            case MODERATE -> 0.3;
            case STABLE -> 0.1;
        };
        double inconsistencyFit = 1.0 - clampUnit(context.classificationConsistency());
        return Math.min(1.0, stabilityFit + 0.4 * inconsistencyFit);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Adaptive difficulty tracks " + context.learningStability().name().toLowerCase()
                + " stability alongside a classification consistency of "
                + Math.round(context.classificationConsistency() * 1000.0) / 1000.0 + ".";
    }

    private double clampUnit(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
