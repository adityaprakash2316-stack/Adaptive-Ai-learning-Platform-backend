package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisionintelligence.agent.DecisionNarrative;
import com.smart.tutor.decisionintelligence.agent.DecisionNarrativeAgent;
import com.smart.tutor.decisionintelligence.agent.DecisionNarrativeAgentInput;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class DecisionNarrativeGenerator {

    private final DecisionNarrativeAgent agent;

    public DecisionNarrativeGenerator(DecisionNarrativeAgent agent) {
        this.agent = agent;
    }

    public Decision withNarrative(Decision decision) {
        Objects.requireNonNull(decision, "decision");

        DecisionNarrativeAgentInput input = new DecisionNarrativeAgentInput(decision.studentId(),
                decision.chosenAction(), decision.confidence(), decision.explanation(), decision.alternatives());
        DecisionNarrative narrative = agent.run(input);

        String text = narrative.getRecommendationSummary() != null && !narrative.getRecommendationSummary().isBlank()
                ? narrative.getRecommendationSummary()
                        + (narrative.getTeacherGuidance() != null ? " " + narrative.getTeacherGuidance() : "")
                : decision.explanation().narrative();
        boolean aiGenerated = narrative.getConfidence() != null && narrative.getConfidence() > 0.0;

        DecisionExplanation enriched = new DecisionExplanation(decision.explanation().summary(),
                decision.explanation().satisfiedRules(), decision.explanation().failedRules(),
                decision.explanation().dominantFactors(), text, aiGenerated);

        return new Decision(decision.decisionId(), decision.studentId(), decision.chosenAction(),
                decision.confidence(), decision.alternatives(), decision.factors(), enriched, decision.generatedAt());
    }
}
