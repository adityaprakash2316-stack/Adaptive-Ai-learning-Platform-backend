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
 * Practice First Strategy (Chapter 9D -- Strategy Selection Engine).
 *
 * Leads with hands-on repetition over explanation -- only safe once the
 * fundamentals are already solid, unlike {@link TheoryFirstStrategy}.
 * Rewards {@link LearningStyle#KINESTHETIC}, a {@link
 * LearningFoundation#STRONG} foundation, {@link
 * KnowledgeReadinessLevel#HIGH} readiness, and higher {@link
 * MotivationLevel} -- practice-heavy work asks more of a student's
 * engagement than a guided explanation does.
 *
 * Considers: Learning Style, Learning Foundation, Knowledge Readiness,
 * Motivation.
 */
@Component
public class PracticeFirstStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.PRACTICE_FIRST;
    }

    @Override
    public double score(StrategyContext context) {
        double styleFit = context.learningStyle() == LearningStyle.KINESTHETIC ? 0.4 : 0.1;
        double foundationFit = context.learningFoundation() == LearningFoundation.STRONG ? 0.25 : 0.05;
        double readinessFit = context.knowledgeReadiness() == KnowledgeReadinessLevel.HIGH ? 0.2 : 0.05;
        double motivationFit = switch (context.motivationLevel()) {
            case HIGH -> 0.15;
            case MEDIUM -> 0.08;
            case LOW -> 0.0;
        };
        return Math.min(1.0, styleFit + foundationFit + readinessFit + motivationFit);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Practice-first suits a " + context.learningFoundation().name().toLowerCase()
                + " foundation with " + context.knowledgeReadiness().name().toLowerCase()
                + " readiness and " + context.motivationLevel().name().toLowerCase() + " motivation.";
    }
}
