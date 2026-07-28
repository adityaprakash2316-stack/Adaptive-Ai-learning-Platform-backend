package com.smart.tutor.strategy.impl;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile.ConfidenceLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningStabilityLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.MotivationLevel;
import com.smart.tutor.strategy.StrategyContext;
import com.smart.tutor.strategy.StrategyType;
import com.smart.tutor.strategy.TeachingStrategy;
import org.springframework.stereotype.Component;

/**
 * Confidence Building Strategy (Chapter 9D -- Strategy Selection
 * Engine).
 *
 * Easier, high-success-rate material meant to rebuild a student's
 * belief in their own ability before anything harder is attempted.
 * Rewards {@link ConfidenceLevel#LOW}, {@link MotivationLevel#LOW}
 * (low confidence and low motivation reinforce each other), and {@link
 * LearningStabilityLevel#UNSTABLE} standing -- the inverse profile from
 * {@link ChallengeStrategy}.
 *
 * Considers: Confidence, Motivation, Learning Stability (Behavior
 * Patterns proxy).
 */
@Component
public class ConfidenceBuildingStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.CONFIDENCE_BUILDING;
    }

    @Override
    public double score(StrategyContext context) {
        double confidenceFit = context.confidenceLevel() == ConfidenceLevel.LOW ? 0.45
                : context.confidenceLevel() == ConfidenceLevel.MEDIUM ? 0.15 : 0.0;
        double motivationFit = context.motivationLevel() == MotivationLevel.LOW ? 0.3 : 0.05;
        double stabilityFit = context.learningStability() == LearningStabilityLevel.UNSTABLE ? 0.25 : 0.05;
        return Math.min(1.0, confidenceFit + motivationFit + stabilityFit);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Confidence building addresses " + context.confidenceLevel().name().toLowerCase()
                + " confidence, " + context.motivationLevel().name().toLowerCase() + " motivation, and "
                + context.learningStability().name().toLowerCase() + " stability.";
    }
}
