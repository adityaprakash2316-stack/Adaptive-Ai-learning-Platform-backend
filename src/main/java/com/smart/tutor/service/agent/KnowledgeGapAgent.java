package com.smart.tutor.service.agent;

import com.smart.tutor.dto.ReasonResponse;
import com.smart.tutor.model.Concept;
import com.smart.tutor.service.LlmGateway;
import com.smart.tutor.service.PromptLibrary;
import com.smart.tutor.service.PromptTemplateService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class KnowledgeGapAgent implements AiAgent<KnowledgeGapAgentInput, ReasonResponse> {

    public static final String SYSTEM_PROMPT_NAME = "knowledge_gap_system_prompt";

    private final LlmGateway llmGateway;
    private final PromptTemplateService promptTemplateService;
    private final PromptLibrary promptLibrary;

    public KnowledgeGapAgent(LlmGateway llmGateway, PromptTemplateService promptTemplateService, PromptLibrary promptLibrary) {
        this.llmGateway = llmGateway;
        this.promptTemplateService = promptTemplateService;
        this.promptLibrary = promptLibrary;
    }

    @Override
    public ReasonResponse run(KnowledgeGapAgentInput input) {
        if (input.weakestConcept() == null) {
            ReasonResponse noGap = new ReasonResponse();
            noGap.setReason("No prerequisite gap detected -- the student is ready for "
                    + input.targetConcept().getName() + " directly.");
            // Backend-determined fact, not an LLM guess -- maximally confident.
            noGap.setConfidence(1.0);
            return noGap;
        }

        String systemPrompt = promptTemplateService.getActiveOrDefault(
                SYSTEM_PROMPT_NAME, promptLibrary.get("knowledge_gap_system"));

        String userPrompt = """
            Target concept: %s
            Weak prerequisite detected by the system: %s
            %s
            Recommended study path (backend-computed, most foundational first): %s
            """.formatted(
                input.targetConcept().getName(),
                input.weakestConcept().getName(),
                input.memory().toCompressedPromptSummary(),
                pathNames(input.recommendedPath())
        );

        ReasonResponse fallback = new ReasonResponse();
        fallback.setReason("Mastering " + input.weakestConcept().getName()
                + " first will make " + input.targetConcept().getName() + " much easier to understand.");
        fallback.setConfidence(0.0); // signals to AgentOrchestrator: this is a fallback, not an LLM verdict
        return llmGateway.getStructuredResponse(systemPrompt, userPrompt, ReasonResponse.class, fallback);
    }

    private String pathNames(List<Concept> path) {
        return path.isEmpty() ? "(none)" : path.stream().map(Concept::getName).reduce((a, b) -> a + " -> " + b).orElse("(none)");
    }
}
