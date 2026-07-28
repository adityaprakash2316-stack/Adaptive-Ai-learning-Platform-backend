package com.smart.tutor.strategy.impl;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile.ConfidenceLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.KnowledgeReadinessLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningFoundation;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.ReasoningAbility;
import com.smart.tutor.strategy.StrategyContext;
import com.smart.tutor.strategy.StrategyType;
import com.smart.tutor.strategy.TeachingStrategy;
import org.springframework.stereotype.Component;

/**
 * Interview Preparation Strategy (Chapter 9D -- Strategy Selection
 * Engine).
 *
 * Timed, high-pressure practice aimed at interview readiness rather
 * than concept-building. Requires the strongest overall standing of any
 * strategy in this package -- a {@link LearningFoundation#STRONG}
 * foundation, {@link KnowledgeReadinessLevel#HIGH} readiness, {@link
 * ReasoningAbility#STRONG} reasoning, and {@link
 * ConfidenceLevel#HIGH} confidence -- since recommending interview
 * drills to a student who is not already solid on fundamentals would
 * do more harm than good.
 *
 * Considers: Learning Foundation, Knowledge Readiness, Reasoning
 * Ability, Confidence.
 */
@Component
public class InterviewPreparationStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.INTERVIEW_PREPARATION;
    }

    @Override
    public double score(StrategyContext context) {
        double foundationFit = context.learningFoundation() == LearningFoundation.STRONG ? 0.3 : 0.0;
        double readinessFit = context.knowledgeReadiness() == KnowledgeReadinessLevel.HIGH ? 0.3 : 0.0;
        double reasoningFit = context.reasoningAbility() == ReasoningAbility.STRONG ? 0.25 : 0.05;
        double confidenceFit = context.confidenceLevel() == ConfidenceLevel.HIGH ? 0.15 : 0.0;
        return Math.min(1.0, foundationFit + readinessFit + reasoningFit + confidenceFit);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Interview preparation fits a " + context.learningFoundation().name().toLowerCase()
                + " foundation, " + context.knowledgeReadiness().name().toLowerCase() + " readiness, "
                + context.reasoningAbility().name().toLowerCase() + " reasoning, and "
                + context.confidenceLevel().name().toLowerCase() + " confidence.";
    }
}
