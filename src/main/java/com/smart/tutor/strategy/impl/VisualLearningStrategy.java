package com.smart.tutor.strategy.impl;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile.CognitiveLoadLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningStyle;
import com.smart.tutor.strategy.StrategyContext;
import com.smart.tutor.strategy.StrategyType;
import com.smart.tutor.strategy.TeachingStrategy;
import org.springframework.stereotype.Component;

/**
 * Visual Learning Strategy (Chapter 9D -- Strategy Selection Engine).
 *
 * Favors diagrams, charts, and visual scaffolding. Scores highest for
 * {@link LearningStyle#VISUAL}, with partial credit for the two other
 * styles a visual treatment still plausibly helps ({@link
 * LearningStyle#KINESTHETIC}, {@link LearningStyle#READING}), and a
 * small bump when {@link CognitiveLoadLevel} is HIGH -- a visual
 * restructuring of material is a well-documented way to reduce
 * extraneous cognitive load, independent of learning-style fit.
 *
 * Considers: Learning Style, Cognitive Load.
 */
@Component
public class VisualLearningStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.VISUAL_LEARNING;
    }

    @Override
    public double score(StrategyContext context) {
        double styleFit = switch (context.learningStyle()) {
            case VISUAL -> 0.9;
            case KINESTHETIC -> 0.55;
            case READING -> 0.45;
            default -> 0.25;
        };
        double loadBonus = context.cognitiveLoad() == CognitiveLoadLevel.HIGH ? 0.1 : 0.0;
        return Math.min(1.0, styleFit + loadBonus);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Visual learning fits a " + context.learningStyle().name().toLowerCase()
                + " learning style with " + context.cognitiveLoad().name().toLowerCase()
                + " cognitive load, where visual scaffolding reduces extraneous load.";
    }
}
