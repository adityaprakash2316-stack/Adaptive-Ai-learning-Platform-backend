package com.smart.tutor.service.agent;

import com.smart.tutor.dto.QuizAiResponse;
import com.smart.tutor.service.LlmGateway;
import com.smart.tutor.service.QuizPromptBuilderService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InterviewQuestionAgent implements AiAgent<InterviewAgentInput, QuizAiResponse> {

    public static final double MASTERY_THRESHOLD_FOR_INTERVIEW_MODE = 0.8;

    private final QuizPromptBuilderService promptBuilder;
    private final LlmGateway llmGateway;

    public InterviewQuestionAgent(QuizPromptBuilderService promptBuilder, LlmGateway llmGateway) {
        this.promptBuilder = promptBuilder;
        this.llmGateway = llmGateway;
    }

    @Override
    public QuizAiResponse run(InterviewAgentInput input) {
        String systemPrompt = promptBuilder.buildSystemPrompt();
        String userPrompt = promptBuilder.buildInterviewPrompt(input.concept(), input.masteryScore(), input.count());

        QuizAiResponse fallback = new QuizAiResponse();
        fallback.setQuestions(List.of());
        return llmGateway.getStructuredResponse(systemPrompt, userPrompt, QuizAiResponse.class, fallback);
    }
}
