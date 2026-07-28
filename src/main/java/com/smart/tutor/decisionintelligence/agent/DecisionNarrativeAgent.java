package com.smart.tutor.decisionintelligence.agent;

import com.smart.tutor.decisionintelligence.CandidateActionScore;
import com.smart.tutor.service.LlmGateway;
import com.smart.tutor.service.PromptLibrary;
import com.smart.tutor.service.PromptTemplateService;
import com.smart.tutor.service.agent.AiAgent;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class DecisionNarrativeAgent implements AiAgent<DecisionNarrativeAgentInput, DecisionNarrative> {

    public static final String SYSTEM_PROMPT_NAME = "decision_narrative_system_prompt";

    private final LlmGateway llmGateway;
    private final PromptTemplateService promptTemplateService;
    private final PromptLibrary promptLibrary;

    public DecisionNarrativeAgent(LlmGateway llmGateway, PromptTemplateService promptTemplateService,
                                   PromptLibrary promptLibrary) {
        this.llmGateway = llmGateway;
        this.promptTemplateService = promptTemplateService;
        this.promptLibrary = promptLibrary;
    }

    @Override
    public DecisionNarrative run(DecisionNarrativeAgentInput input) {
        String systemPrompt = promptTemplateService.getActiveOrDefault(
                SYSTEM_PROMPT_NAME, promptLibrary.get("decision_narrative_system"));

        String alternativesText = input.alternatives().stream()
                .map(a -> a.action() + " (" + Math.round(a.score() * 100) + "%)")
                .collect(Collectors.joining(", "));

        String userPrompt = """
                Chosen action: %s
                Confidence: %.2f (%s)
                Satisfied rules: %s
                Failed rules: %s
                Dominant factors: %s
                Alternatives considered: %s
                """.formatted(
                input.chosenAction(), input.confidence().score(), input.confidence().band(),
                String.join(", ", input.explanation().satisfiedRules()),
                String.join(", ", input.explanation().failedRules()),
                String.join(", ", input.explanation().dominantFactors()),
                alternativesText);

        DecisionNarrative fallback = new DecisionNarrative();
        fallback.setRecommendationSummary(input.explanation().summary());
        fallback.setTeacherGuidance("Review " + input.chosenAction() + " with the student before the next session.");
        fallback.setConfidence(0.0);
        return llmGateway.getStructuredResponse(systemPrompt, userPrompt, DecisionNarrative.class, fallback);
    }
}
