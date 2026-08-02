package com.smart.tutor.service.agent;

import com.smart.tutor.dto.AiTutorResponse;
import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.model.Concept;
import com.smart.tutor.service.LlmGateway;
import com.smart.tutor.service.PromptBuilderService;
import com.smart.tutor.service.rag.RetrieverService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HintGeneratorAgent implements AiAgent<HintAgentInput, AiTutorResponse> {

    private static final int RAG_TOP_K = 3;

    private final PromptBuilderService promptBuilder;
    private final LlmGateway llmGateway;
    private final RetrieverService retrieverService;

    public HintGeneratorAgent(PromptBuilderService promptBuilder, LlmGateway llmGateway, RetrieverService retrieverService) {
        this.promptBuilder = promptBuilder;
        this.llmGateway = llmGateway;
        this.retrieverService = retrieverService;
    }

    @Override
    public AiTutorResponse run(HintAgentInput input) {
        // If the caller didn't already supply retrieved context, pull it ourselves.
        List<String> context = !input.retrievedContext().isEmpty()
                ? input.retrievedContext()
                : retrieverService.retrieveContext(
                        input.concept().getName() + " " + input.studentMessage(), RAG_TOP_K, input.concept().getId());

        String systemPrompt = promptBuilder.buildSystemPrompt();
        String userPrompt = promptBuilder.buildHintPrompt(
                input.concept(), input.session(), input.memory(),
                input.studentMessage(), input.isShortcutSeeking(), context);

        // Structured Reasoning/Diagnosis/Strategy summary, when TutorPlanService has one for
        // this student -- appended rather than woven into buildHintPrompt itself, so this stays
        // a pure addition with no change to that method's existing contract or other callers.
        if (input.tutorPlanContext() != null && !input.tutorPlanContext().isBlank()) {
            userPrompt = userPrompt + "\n\n" + input.tutorPlanContext();
        }

        return llmGateway.getStructuredTutorResponse(systemPrompt, userPrompt);
    }

    /**
     * Session opener -- see PromptBuilderService#buildOpenerPrompt's javadoc
     * for why this exists as its own call instead of reusing run() with an
     * empty studentMessage: there's no student answer to react to yet, so
     * this skips isShortcutSeeking/RAG-on-a-message entirely and asks
     * specifically for a memory-aware opening line.
     *
     * Fallback is the exact opener TutoringService#startSession used before
     * this existed (plain "Let's think about X..." with no memory callback),
     * so an LLM failure here degrades to today's known-good behavior rather
     * than breaking session start.
     */
    public AiTutorResponse generateOpener(Concept concept, StudentMemoryContext memory) {
        String systemPrompt = promptBuilder.buildSystemPrompt();
        String userPrompt = promptBuilder.buildOpenerPrompt(concept, memory);

        AiTutorResponse fallback = new AiTutorResponse();
        fallback.setHint("Let's think about " + concept.getName() + ". "
                + "What do you already know about it, or what happens first?");
        fallback.setNextState("ACTIVE");
        fallback.setConfidence(0.0);

        return llmGateway.getStructuredResponse(systemPrompt, userPrompt, AiTutorResponse.class, fallback);
    }
}