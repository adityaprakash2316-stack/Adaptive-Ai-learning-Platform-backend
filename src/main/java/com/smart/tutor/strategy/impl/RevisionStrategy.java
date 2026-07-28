package com.smart.tutor.strategy.impl;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningMomentumLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningStabilityLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.RetentionStatus;
import com.smart.tutor.strategy.StrategyContext;
import com.smart.tutor.strategy.StrategyType;
import com.smart.tutor.strategy.TeachingStrategy;
import org.springframework.stereotype.Component;

/**
 * Revision Strategy (Chapter 9D -- Strategy Selection Engine).
 *
 * Revisits already-covered material rather than introducing anything
 * new. Rewards {@link RetentionStatus#POOR}, a {@link
 * LearningMomentumLevel#DECLINING} trend, and {@link
 * LearningStabilityLevel#UNSTABLE} standing -- the "Behavior Patterns"
 * evaluation criterion this chapter reads as momentum+stability
 * together (see {@code StrategyContext}'s javadoc): a student sliding
 * backward and inconsistent session-to-session is exactly who benefits
 * from consolidating what they already saw rather than pressing
 * forward.
 *
 * Considers: Retention, Learning Momentum, Learning Stability
 * (Behavior Patterns proxy).
 */
@Component
public class RevisionStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.REVISION;
    }

    @Override
    public double score(StrategyContext context) {
        double retentionFit = switch (context.retentionStatus()) {
            case POOR -> 0.5;
            case AVERAGE -> 0.2;
            case EXCELLENT -> 0.0;
        };
        double momentumFit = context.learningMomentum() == LearningMomentumLevel.DECLINING ? 0.3 : 0.05;
        double stabilityFit = context.learningStability() == LearningStabilityLevel.UNSTABLE ? 0.2 : 0.05;
        return Math.min(1.0, retentionFit + momentumFit + stabilityFit);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Revision addresses " + context.retentionStatus().name().toLowerCase() + " retention with "
                + context.learningMomentum().name().toLowerCase() + " momentum and "
                + context.learningStability().name().toLowerCase() + " stability.";
    }
}
