package com.smart.tutor.strategy.impl;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile.KnowledgeReadinessLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningStyle;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.ReasoningAbility;
import com.smart.tutor.strategy.StrategyContext;
import com.smart.tutor.strategy.StrategyType;
import com.smart.tutor.strategy.TeachingStrategy;
import org.springframework.stereotype.Component;

/**
 * Code First Strategy (Chapter 9D -- Strategy Selection Engine).
 *
 * Leads with working code over up-front theory. Rewards {@link
 * LearningStyle#CODE_ORIENTED} directly, and layers in {@link
 * ReasoningAbility} and {@link KnowledgeReadinessLevel} since jumping
 * straight into code assumes the student can already reason about what
 * the code is doing and is ready for the material -- weak reasoning or
 * low readiness make a code-first approach risky even for a
 * code-oriented learner.
 *
 * Considers: Learning Style, Reasoning Ability, Knowledge Readiness.
 */
@Component
public class CodeFirstStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.CODE_FIRST;
    }

    @Override
    public double score(StrategyContext context) {
        double styleFit = context.learningStyle() == LearningStyle.CODE_ORIENTED ? 0.6 : 0.15;
        double reasoningFit = switch (context.reasoningAbility()) {
            case STRONG -> 0.25;
            case AVERAGE -> 0.15;
            case WEAK -> 0.0;
        };
        double readinessFit = switch (context.knowledgeReadiness()) {
            case HIGH -> 0.15;
            case MEDIUM -> 0.08;
            case LOW -> 0.0;
        };
        return Math.min(1.0, styleFit + reasoningFit + readinessFit);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Code-first fits a " + context.learningStyle().name().toLowerCase() + " style with "
                + context.reasoningAbility().name().toLowerCase() + " reasoning ability and "
                + context.knowledgeReadiness().name().toLowerCase() + " knowledge readiness.";
    }
}
