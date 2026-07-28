package com.smart.tutor.service.agent;

import com.smart.tutor.dto.QuizAiResponse;
import com.smart.tutor.service.LlmGateway;
import com.smart.tutor.service.QuizPromptBuilderService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class QuizGeneratorAgent implements AiAgent<QuizAgentInput, QuizAiResponse> {

    private final QuizPromptBuilderService promptBuilder;
    private final LlmGateway llmGateway;

    public QuizGeneratorAgent(QuizPromptBuilderService promptBuilder, LlmGateway llmGateway) {
        this.promptBuilder = promptBuilder;
        this.llmGateway = llmGateway;
    }

    @Override
    public QuizAiResponse run(QuizAgentInput input) {
        String systemPrompt = promptBuilder.buildSystemPrompt();
        String userPrompt = promptBuilder.buildQuizPrompt(
                input.concept(), input.masteryScore(), input.count(), input.requestedType());

        QuizAiResponse fallback = new QuizAiResponse();
        fallback.setQuestions(List.of());
        return llmGateway.getStructuredResponse(systemPrompt, userPrompt, QuizAiResponse.class, fallback);
    }
}
