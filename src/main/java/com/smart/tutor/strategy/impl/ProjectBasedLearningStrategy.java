package com.smart.tutor.strategy.impl;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile.KnowledgeReadinessLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningFoundation;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningStyle;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.MotivationLevel;
import com.smart.tutor.strategy.StrategyContext;
import com.smart.tutor.strategy.StrategyType;
import com.smart.tutor.strategy.TeachingStrategy;
import org.springframework.stereotype.Component;

/**
 * Project Based Learning Strategy (Chapter 9D -- Strategy Selection
 * Engine).
 *
 * A single sustained, applied project rather than isolated exercises --
 * the highest-commitment strategy in this package, so it demands the
 * broadest combination of favorable signals: a {@link
 * LearningFoundation#STRONG} foundation, {@link
 * KnowledgeReadinessLevel#HIGH} readiness, {@link
 * MotivationLevel#HIGH} motivation to sustain a multi-step effort, and
 * a style well-suited to applied work ({@link
 * LearningStyle#CODE_ORIENTED} or {@link LearningStyle#KINESTHETIC}).
 *
 * Considers: Learning Foundation, Knowledge Readiness, Motivation,
 * Learning Style.
 */
@Component
public class ProjectBasedLearningStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.PROJECT_BASED_LEARNING;
    }

    @Override
    public double score(StrategyContext context) {
        double foundationFit = context.learningFoundation() == LearningFoundation.STRONG ? 0.25 : 0.0;
        double readinessFit = context.knowledgeReadiness() == KnowledgeReadinessLevel.HIGH ? 0.25 : 0.0;
        double motivationFit = context.motivationLevel() == MotivationLevel.HIGH ? 0.3 : 0.05;
        double styleFit = (context.learningStyle() == LearningStyle.CODE_ORIENTED
                || context.learningStyle() == LearningStyle.KINESTHETIC) ? 0.2 : 0.05;
        return Math.min(1.0, foundationFit + readinessFit + motivationFit + styleFit);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Project-based learning suits a " + context.learningFoundation().name().toLowerCase()
                + " foundation, " + context.knowledgeReadiness().name().toLowerCase() + " readiness, "
                + context.motivationLevel().name().toLowerCase() + " motivation, and a "
                + context.learningStyle().name().toLowerCase() + " style.";
    }
}
