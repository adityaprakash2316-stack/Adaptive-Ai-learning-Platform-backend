package com.smart.tutor.service.agent;

import com.smart.tutor.dto.ReasonResponse;
import com.smart.tutor.service.LlmGateway;
import com.smart.tutor.service.PromptLibrary;
import com.smart.tutor.service.PromptTemplateService;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsAgent implements AiAgent<AnalyticsAgentInput, ReasonResponse> {

    public static final String SYSTEM_PROMPT_NAME = "analytics_system_prompt";

    private final LlmGateway llmGateway;
    private final PromptTemplateService promptTemplateService;
    private final PromptLibrary promptLibrary;

    public AnalyticsAgent(LlmGateway llmGateway, PromptTemplateService promptTemplateService, PromptLibrary promptLibrary) {
        this.llmGateway = llmGateway;
        this.promptTemplateService = promptTemplateService;
        this.promptLibrary = promptLibrary;
    }

    @Override
    public ReasonResponse run(AnalyticsAgentInput input) {
        String systemPrompt = promptTemplateService.getActiveOrDefault(
                SYSTEM_PROMPT_NAME, promptLibrary.get("analytics_system"));

        String userPrompt = """
            Most failed concepts (concept -> struggling-session count): %s
            Most common misconceptions: %s
            Average mastery across students: %.2f
            Average hint usage per session: %.2f
            Number of at-risk students (low mastery, high attempts): %d
            """.formatted(
                input.failedConceptCounts(), input.commonMisconceptions(),
                input.averageMastery(), input.averageHintUsage(), input.atRiskStudentCount()
        );

        ReasonResponse fallback = new ReasonResponse();
        fallback.setReason("Review the most-failed concepts listed above and consider adding "
                + "more scaffolded examples for the most common misconceptions.");
        fallback.setConfidence(0.0);
        return llmGateway.getStructuredResponse(systemPrompt, userPrompt, ReasonResponse.class, fallback);
    }
}
