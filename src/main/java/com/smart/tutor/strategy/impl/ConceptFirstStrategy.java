package com.smart.tutor.strategy.impl;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile.KnowledgeReadinessLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningFoundation;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningStyle;
import com.smart.tutor.strategy.StrategyContext;
import com.smart.tutor.strategy.StrategyType;
import com.smart.tutor.strategy.TeachingStrategy;
import org.springframework.stereotype.Component;

/**
 * Concept First Strategy (Chapter 9D -- Strategy Selection Engine).
 *
 * Introduces the core idea in plain terms before any notation, code, or
 * worked example -- a gentler, earlier-stage sibling of {@link
 * TheoryFirstStrategy}: theory-first assumes the student can absorb
 * formal treatment directly, concept-first assumes they need the plain-
 * language idea first. Rewards {@link LearningFoundation#WEAK}/{@code
 * MODERATE} foundations, {@link KnowledgeReadinessLevel#LOW}/{@code
 * MEDIUM} readiness, and a {@link LearningStyle#READING} or {@code
 * THEORY_ORIENTED} style.
 *
 * Considers: Learning Foundation, Knowledge Readiness, Learning Style.
 */
@Component
public class ConceptFirstStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.CONCEPT_FIRST;
    }

    @Override
    public double score(StrategyContext context) {
        double foundationFit = switch (context.learningFoundation()) {
            case WEAK -> 0.3;
            case MODERATE -> 0.25;
            case STRONG -> 0.05;
        };
        double readinessFit = switch (context.knowledgeReadiness()) {
            case LOW -> 0.3;
            case MEDIUM -> 0.2;
            case HIGH -> 0.05;
        };
        double styleFit = (context.learningStyle() == LearningStyle.READING
                || context.learningStyle() == LearningStyle.THEORY_ORIENTED) ? 0.25 : 0.1;
        return Math.min(1.0, foundationFit + readinessFit + styleFit);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Concept-first introduces plain-language grounding for a "
                + context.learningFoundation().name().toLowerCase() + " foundation and "
                + context.knowledgeReadiness().name().toLowerCase() + " readiness, fitting a "
                + context.learningStyle().name().toLowerCase() + " style.";
    }
}
