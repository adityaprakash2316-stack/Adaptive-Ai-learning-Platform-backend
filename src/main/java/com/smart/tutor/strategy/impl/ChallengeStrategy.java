package com.smart.tutor.strategy.impl;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile.CognitiveLoadLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningFoundation;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningMomentumLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.MotivationLevel;
import com.smart.tutor.strategy.StrategyContext;
import com.smart.tutor.strategy.StrategyType;
import com.smart.tutor.strategy.TeachingStrategy;
import org.springframework.stereotype.Component;

/**
 * Challenge Strategy (Chapter 9D -- Strategy Selection Engine).
 *
 * Above-level, stretch material for a student who is coasting rather
 * than struggling. Rewards a {@link LearningFoundation#STRONG}
 * foundation, {@link LearningMomentumLevel#IMPROVING} trend, {@link
 * MotivationLevel#HIGH} motivation, and headroom on {@link
 * CognitiveLoadLevel} (LOW load means there is capacity to add
 * difficulty) -- the inverse profile from {@link RevisionStrategy} and
 * {@link ConfidenceBuildingStrategy}.
 *
 * Considers: Learning Foundation, Learning Momentum (Behavior Patterns
 * proxy), Motivation, Cognitive Load.
 */
@Component
public class ChallengeStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.CHALLENGE;
    }

    @Override
    public double score(StrategyContext context) {
        double foundationFit = context.learningFoundation() == LearningFoundation.STRONG ? 0.3 : 0.0;
        double momentumFit = context.learningMomentum() == LearningMomentumLevel.IMPROVING ? 0.25 : 0.05;
        double motivationFit = context.motivationLevel() == MotivationLevel.HIGH ? 0.25 : 0.05;
        double loadHeadroom = context.cognitiveLoad() == CognitiveLoadLevel.LOW ? 0.2 : 0.0;
        return Math.min(1.0, foundationFit + momentumFit + motivationFit + loadHeadroom);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Challenge material suits a " + context.learningFoundation().name().toLowerCase()
                + " foundation, " + context.learningMomentum().name().toLowerCase() + " momentum, "
                + context.motivationLevel().name().toLowerCase() + " motivation, and "
                + context.cognitiveLoad().name().toLowerCase() + " cognitive load.";
    }
}
