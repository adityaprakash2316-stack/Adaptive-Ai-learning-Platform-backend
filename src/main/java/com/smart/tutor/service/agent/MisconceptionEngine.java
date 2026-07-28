package com.smart.tutor.service.agent;

import com.smart.tutor.dto.MisconceptionExplanation;
import com.smart.tutor.service.LlmGateway;
import org.springframework.stereotype.Component;

@Component
public class MisconceptionEngine implements AiAgent<MisconceptionAgentInput, MisconceptionExplanation> {

    private final LlmGateway llmGateway;

    public MisconceptionEngine(LlmGateway llmGateway) {
        this.llmGateway = llmGateway;
    }

    @Override
    public MisconceptionExplanation run(MisconceptionAgentInput input) {
        String systemPrompt = """
            You are a Misconception Engine for an AI tutoring platform. Never
            respond with "wrong". Given a student's statement and a flagged
            misconception, explain WHY it's wrong, WHAT misconception caused
            it, and give ONE alternative worked example that corrects it.
            Respond with ONLY JSON:
            { "misconception": "string", "explanation": "string", "alternativeExample": "string" }
            """;

        String userPrompt = """
            Concept: %s
            Student's statement: "%s"
            Flagged misconception: %s
            """.formatted(input.concept().getName(), input.studentStatement(), input.detectedMisconception());

        MisconceptionExplanation fallback = new MisconceptionExplanation();
        fallback.setMisconception(input.detectedMisconception());
        fallback.setExplanation("This doesn't quite match how " + input.concept().getName() + " works -- let's look at it from a different angle.");
        fallback.setAlternativeExample("Try working through a simpler example of " + input.concept().getName() + " step by step.");
        return llmGateway.getStructuredResponse(systemPrompt, userPrompt, MisconceptionExplanation.class, fallback);
    }
}
