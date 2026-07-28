package com.smart.tutor.service.agent;

import com.smart.tutor.dto.ReasonResponse;
import com.smart.tutor.model.Concept;
import com.smart.tutor.service.LlmGateway;
import com.smart.tutor.service.PromptLibrary;
import com.smart.tutor.service.PromptTemplateService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LearningPathAgent implements AiAgent<LearningPathAgentInput, ReasonResponse> {

    public static final String SYSTEM_PROMPT_NAME = "learning_path_system_prompt";

    private final LlmGateway llmGateway;
    private final PromptTemplateService promptTemplateService;
    private final PromptLibrary promptLibrary;

    public LearningPathAgent(LlmGateway llmGateway, PromptTemplateService promptTemplateService, PromptLibrary promptLibrary) {
        this.llmGateway = llmGateway;
        this.promptTemplateService = promptTemplateService;
        this.promptLibrary = promptLibrary;
    }

    @Override
    public ReasonResponse run(LearningPathAgentInput input) {
        String systemPrompt = promptTemplateService.getActiveOrDefault(
                SYSTEM_PROMPT_NAME, promptLibrary.get("learning_path_system"));

        String userPrompt = """
            Current concept: %s
            Recommended next concept: %s
            Full study order: %s
            %s
            """.formatted(
                input.currentConcept().getName(),
                input.nextConcept() != null ? input.nextConcept().getName() : "(none -- path complete)",
                pathNames(input.studyOrder()),
                input.memory().toCompressedPromptSummary()
        );

        ReasonResponse fallback = new ReasonResponse();
        fallback.setReason(input.nextConcept() != null
                ? "Moving on to " + input.nextConcept().getName() + " builds directly on what's already mastered."
                : "All prerequisites are in good shape -- keep practicing at the current level.");
        fallback.setConfidence(0.0);
        return llmGateway.getStructuredResponse(systemPrompt, userPrompt, ReasonResponse.class, fallback);
    }

    private String pathNames(List<Concept> path) {
        return path.isEmpty() ? "(none)" : path.stream().map(Concept::getName).reduce((a, b) -> a + " -> " + b).orElse("(none)");
    }
}
