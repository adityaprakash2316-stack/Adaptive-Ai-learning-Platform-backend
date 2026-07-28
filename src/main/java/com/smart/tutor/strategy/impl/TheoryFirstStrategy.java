package com.smart.tutor.strategy.impl;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile.KnowledgeReadinessLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningFoundation;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningStyle;
import com.smart.tutor.strategy.StrategyContext;
import com.smart.tutor.strategy.StrategyType;
import com.smart.tutor.strategy.TeachingStrategy;
import org.springframework.stereotype.Component;

/**
 * Theory First Strategy (Chapter 9D -- Strategy Selection Engine).
 *
 * Leads with grounding concepts before any applied work -- the
 * counterpart to {@link CodeFirstStrategy} and {@link
 * PracticeFirstStrategy}. Rewards {@link LearningStyle#THEORY_ORIENTED}
 * directly, and rewards a {@link LearningFoundation#WEAK} foundation or
 * {@link KnowledgeReadinessLevel#LOW} readiness even for a
 * non-theory-oriented learner, since a shaky foundation is exactly the
 * condition a theory-first pass is meant to repair before any
 * applied/code/practice strategy would be safe to run.
 *
 * Considers: Learning Style, Learning Foundation, Knowledge Readiness.
 */
@Component
public class TheoryFirstStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.THEORY_FIRST;
    }

    @Override
    public double score(StrategyContext context) {
        double styleFit = context.learningStyle() == LearningStyle.THEORY_ORIENTED ? 0.5 : 0.15;
        double foundationFit = switch (context.learningFoundation()) {
            case WEAK -> 0.35;
            case MODERATE -> 0.2;
            case STRONG -> 0.05;
        };
        double readinessFit = context.knowledgeReadiness() == KnowledgeReadinessLevel.LOW ? 0.15 : 0.05;
        return Math.min(1.0, styleFit + foundationFit + readinessFit);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Theory-first shores up a " + context.learningFoundation().name().toLowerCase()
                + " foundation and " + context.knowledgeReadiness().name().toLowerCase()
                + " readiness before any applied work, fitting a "
                + context.learningStyle().name().toLowerCase() + " learner.";
    }
}
