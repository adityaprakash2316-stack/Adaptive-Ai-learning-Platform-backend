package com.smart.tutor.strategy.impl;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningStyle;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.MotivationLevel;
import com.smart.tutor.strategy.StrategyContext;
import com.smart.tutor.strategy.StrategyType;
import com.smart.tutor.strategy.TeachingStrategy;
import org.springframework.stereotype.Component;

/**
 * Interactive Learning Strategy (Chapter 9D -- Strategy Selection
 * Engine).
 *
 * Frequent back-and-forth engagement (prompts, quick checks, dialogue)
 * rather than long stretches of one-directional material -- reached for
 * when the concern is engagement itself, not foundation or readiness.
 * Rewards {@link MotivationLevel#LOW}/{@code MEDIUM} (interactivity is
 * a well-documented engagement lever for a student who isn't already
 * highly self-driven) and a {@link LearningStyle#AUDITORY} or {@code
 * KINESTHETIC} style, both of which lean on real-time exchange more
 * than a static-material style like {@code READING} would.
 *
 * Considers: Motivation, Learning Style.
 */
@Component
public class InteractiveLearningStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.INTERACTIVE_LEARNING;
    }

    @Override
    public double score(StrategyContext context) {
        double motivationFit = switch (context.motivationLevel()) {
            case LOW -> 0.45;
            case MEDIUM -> 0.3;
            case HIGH -> 0.1;
        };
        double styleFit = (context.learningStyle() == LearningStyle.AUDITORY
                || context.learningStyle() == LearningStyle.KINESTHETIC) ? 0.4 : 0.15;
        return Math.min(1.0, motivationFit + styleFit);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Interactive learning re-engages " + context.motivationLevel().name().toLowerCase()
                + " motivation through real-time exchange, fitting a "
                + context.learningStyle().name().toLowerCase() + " style.";
    }
}
