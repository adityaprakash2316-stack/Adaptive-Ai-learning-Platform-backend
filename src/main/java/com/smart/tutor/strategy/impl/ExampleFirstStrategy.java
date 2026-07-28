package com.smart.tutor.strategy.impl;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile.CognitiveLoadLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.KnowledgeReadinessLevel;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.LearningStyle;
import com.smart.tutor.diagnosis.LearningDiagnosisProfile.ReasoningAbility;
import com.smart.tutor.strategy.StrategyContext;
import com.smart.tutor.strategy.StrategyType;
import com.smart.tutor.strategy.TeachingStrategy;
import org.springframework.stereotype.Component;

/**
 * Example First Strategy (Chapter 9D -- Strategy Selection Engine).
 *
 * Leads with a fully worked example, letting the student pattern-match
 * before any abstract rule is stated -- a middle ground between {@link
 * ConceptFirstStrategy}'s plain-language framing and {@link
 * PracticeFirstStrategy}'s open-ended repetition. Rewards {@link
 * ReasoningAbility#AVERAGE} (worked examples are most valuable to a
 * student who can follow a pattern but isn't yet ready to derive one
 * unaided), {@link KnowledgeReadinessLevel#MEDIUM}, a {@link
 * LearningStyle#VISUAL} or {@code KINESTHETIC} style, and {@link
 * CognitiveLoadLevel#MEDIUM} -- worked examples are a well-documented
 * way to manage moderate (not extreme) cognitive load.
 *
 * Considers: Reasoning Ability, Knowledge Readiness, Learning Style,
 * Cognitive Load.
 */
@Component
public class ExampleFirstStrategy implements TeachingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.EXAMPLE_FIRST;
    }

    @Override
    public double score(StrategyContext context) {
        double reasoningFit = context.reasoningAbility() == ReasoningAbility.AVERAGE ? 0.3 : 0.1;
        double readinessFit = context.knowledgeReadiness() == KnowledgeReadinessLevel.MEDIUM ? 0.25 : 0.1;
        double styleFit = (context.learningStyle() == LearningStyle.VISUAL
                || context.learningStyle() == LearningStyle.KINESTHETIC) ? 0.25 : 0.1;
        double loadFit = context.cognitiveLoad() == CognitiveLoadLevel.MEDIUM ? 0.2 : 0.05;
        return Math.min(1.0, reasoningFit + readinessFit + styleFit + loadFit);
    }

    @Override
    public String rationale(StrategyContext context) {
        return "Example-first fits " + context.reasoningAbility().name().toLowerCase()
                + " reasoning ability, " + context.knowledgeReadiness().name().toLowerCase()
                + " readiness, a " + context.learningStyle().name().toLowerCase() + " style, and "
                + context.cognitiveLoad().name().toLowerCase() + " cognitive load.";
    }
}
