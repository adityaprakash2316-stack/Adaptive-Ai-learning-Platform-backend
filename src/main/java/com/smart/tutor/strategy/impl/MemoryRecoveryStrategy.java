package com.smart.tutor.strategy.impl;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile.CognitiveLoadLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningMomentumLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.RetentionStatus;
import com.smart.tutor.strategy.StrategyContext;
import com.smart.tutor.strategy.StrategyType;
import com.smart.tutor.strategy.TeachingStrategy;
import org.springframework.stereotype.Component;

/**
 * Memory Recovery Strategy (Chapter 9D -- Strategy Selection Engine).
 *
 * Targeted recall-and-reinforcement work for a student who is actively
 * losing ground, distinct from {@link RevisionStrategy}'s broader
 * "revisit everything" scope -- this strategy leans harder on {@link
 * CognitiveLoadLevel}, this chapter's documented proxy for Hint
 * Dependency (see {@code StrategyContext}'s javadoc): a student leaning
 * heavily on hints under {@link RetentionStatus#POOR} retention and a
 * {@link LearningMomentumLevel#DECLINING} trend is showing the specific
 * "forgetting faster than reinforcing" pattern this strategy addresses.
 *
 * Considers: Retention, Learning Momentum (Behavior Patterns proxy),
 * Cognitive Load (Hint Dependency proxy).
 */
@Component
public class MemoryRecoveryStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.MEMORY_RECOVERY;
    }

    @Override
    public double score(StrategyContext context) {
        double retentionFit = context.retentionStatus() == RetentionStatus.POOR ? 0.4
                : context.retentionStatus() == RetentionStatus.AVERAGE ? 0.15 : 0.0;
        double momentumFit = context.learningMomentum() == LearningMomentumLevel.DECLINING ? 0.3 : 0.05;
        double hintDependencyProxy = context.cognitiveLoad() == CognitiveLoadLevel.HIGH ? 0.3
                : context.cognitiveLoad() == CognitiveLoadLevel.MEDIUM ? 0.1 : 0.0;
        return Math.min(1.0, retentionFit + momentumFit + hintDependencyProxy);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Memory recovery targets " + context.retentionStatus().name().toLowerCase() + " retention, "
                + context.learningMomentum().name().toLowerCase() + " momentum, and "
                + context.cognitiveLoad().name().toLowerCase() + " cognitive load (hint-dependency proxy).";
    }
}
