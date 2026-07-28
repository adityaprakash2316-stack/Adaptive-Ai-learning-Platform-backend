package com.smart.tutor.service.agent;

import com.smart.tutor.dto.AiTutorResponse;
import com.smart.tutor.service.LlmGateway;
import com.smart.tutor.service.PromptBuilderService;
import org.springframework.stereotype.Component;

@Component
public class VerificationAgent implements AiAgent<VerificationAgentInput, AiTutorResponse> {

    private final PromptBuilderService promptBuilder;
    private final LlmGateway llmGateway;

    public VerificationAgent(PromptBuilderService promptBuilder, LlmGateway llmGateway) {
        this.promptBuilder = promptBuilder;
        this.llmGateway = llmGateway;
    }

    @Override
    public AiTutorResponse run(VerificationAgentInput input) {
        String systemPrompt = promptBuilder.buildSystemPrompt();
        String userPrompt = promptBuilder.buildVerificationPrompt(
                input.concept(), input.session(), input.memory(), input.studentAnswer());

        if (input.tutorPlanContext() != null && !input.tutorPlanContext().isBlank()) {
            userPrompt = userPrompt + "\n\n" + input.tutorPlanContext();
        }

        return llmGateway.getStructuredTutorResponse(systemPrompt, userPrompt);
    }
}
