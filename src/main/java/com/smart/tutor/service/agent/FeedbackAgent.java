package com.smart.tutor.service.agent;

import com.smart.tutor.dto.FeedbackResponse;
import com.smart.tutor.service.LlmGateway;
import com.smart.tutor.service.PromptLibrary;
import com.smart.tutor.service.PromptTemplateService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FeedbackAgent implements AiAgent<FeedbackAgentInput, FeedbackResponse> {

    public static final String SYSTEM_PROMPT_NAME = "feedback_system_prompt";

    private final LlmGateway llmGateway;
    private final PromptTemplateService promptTemplateService;
    private final PromptLibrary promptLibrary;

    public FeedbackAgent(LlmGateway llmGateway, PromptTemplateService promptTemplateService, PromptLibrary promptLibrary) {
        this.llmGateway = llmGateway;
        this.promptTemplateService = promptTemplateService;
        this.promptLibrary = promptLibrary;
    }

    @Override
    public FeedbackResponse run(FeedbackAgentInput input) {
        String systemPrompt = promptTemplateService.getActiveOrDefault(
                SYSTEM_PROMPT_NAME, promptLibrary.get("feedback_system"));

        String userPrompt = """
            Concept: %s
            Final session status: %s
            %s
            Session transcript:
            %s
            """.formatted(
                input.concept().getName(),
                input.session().getStatus(),
                input.memory().toCompressedPromptSummary(),
                String.join("\n", input.sessionTranscript())
        );

        FeedbackResponse fallback = new FeedbackResponse();
        fallback.setStrengths(List.of("Engaged with the guiding questions"));
        fallback.setWeaknesses(List.of("Could not fully assess -- feedback generation failed"));
        fallback.setNextStudyPlan("Review " + input.concept().getName() + " again with fresh examples.");
        fallback.setConfidence(0.0);
        return llmGateway.getStructuredResponse(systemPrompt, userPrompt, FeedbackResponse.class, fallback);
    }
}
