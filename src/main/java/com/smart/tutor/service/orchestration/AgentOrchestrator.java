package com.smart.tutor.service.orchestration;

import com.smart.tutor.dto.ConfidenceAware;
import com.smart.tutor.dto.ExplainableResponse;
import com.smart.tutor.model.ExplainabilityRecord;
import com.smart.tutor.service.AiResponseValidator;
import com.smart.tutor.service.agent.AiAgent;
import com.smart.tutor.service.explainability.ExplainabilityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Agent Orchestrator (Phase 1, item 1).
 *
 * Controllers never call agents. Services never call agents. This class is
 * the ONLY place in the codebase that invokes {@code AiAgent.run(...)}.
 * Everything every agent call needs beyond "run the LLM" -- confidence
 * gating, retry-then-fallback, and explainability logging -- lives here
 * exactly once, instead of being duplicated (or forgotten) in every
 * calling service.
 *
 * Call flow for one execute():
 *   1. run the agent
 *   2. if confidence >= threshold -> accept, log ACCEPTED
 *   3. else retry once
 *   4. if retry confidence >= threshold -> accept, log ACCEPTED_ON_RETRY
 *   5. else discard both attempts, use caller-supplied fallback, log FALLBACK
 *
 * The DecisionEngine (not this class) decides what the *result* means for
 * tutoring flow. This class only decides whether the AI's output is
 * trustworthy enough to be handed to the caller at all.
 */
@Component
public class AgentOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(AgentOrchestrator.class);

    private final ExplainabilityService explainabilityService;

    public AgentOrchestrator(ExplainabilityService explainabilityService) {
        this.explainabilityService = explainabilityService;
    }

    public <TInput, TOutput extends ConfidenceAware & ExplainableResponse> TOutput execute(
            String agentName,
            AiAgent<TInput, TOutput> agent,
            TInput input,
            AgentExecutionContext context,
            Function<TOutput, String> decisionSummary,
            Supplier<TOutput> fallbackSupplier) {

        TOutput first = safeRun(agent, input, agentName);
        if (first != null && first.confidenceOrZero() >= AiResponseValidator.MIN_ACCEPTABLE_CONFIDENCE) {
            log(agentName, context, decisionSummary.apply(first), first, ExplainabilityRecord.Outcome.ACCEPTED);
            return first;
        }

        log.info("Agent {} returned low confidence ({}), retrying once", agentName,
                first != null ? first.confidenceOrZero() : "null");
        TOutput retry = safeRun(agent, input, agentName);
        if (retry != null && retry.confidenceOrZero() >= AiResponseValidator.MIN_ACCEPTABLE_CONFIDENCE) {
            log(agentName, context, decisionSummary.apply(retry), retry, ExplainabilityRecord.Outcome.ACCEPTED_ON_RETRY);
            return retry;
        }

        log.warn("Agent {} stayed below confidence threshold after retry -- falling back to manual strategy", agentName);
        TOutput fallback = fallbackSupplier.get();
        String reasoning = fallback.getReasoning() != null
                ? fallback.getReasoning()
                : "AI output rejected twice for low confidence; backend fallback used.";
        fallback.setReasoning(reasoning);
        log(agentName, context, decisionSummary.apply(fallback), fallback, ExplainabilityRecord.Outcome.FALLBACK);
        return fallback;
    }

    /** Never lets a throwing/misbehaving agent crash the caller -- treated as a zero-confidence attempt. */
    private <TInput, TOutput extends ConfidenceAware> TOutput safeRun(AiAgent<TInput, TOutput> agent, TInput input, String agentName) {
        try {
            return agent.run(input);
        } catch (Exception e) {
            log.error("Agent {} threw an exception during execution: {}", agentName, e.getMessage());
            return null;
        }
    }

    private void log(String agentName, AgentExecutionContext context, String decisionSummary,
                      ConfidenceAware output, ExplainabilityRecord.Outcome outcome) {
        String reasoning = (output instanceof ExplainableResponse er) ? er.getReasoning() : null;
        explainabilityService.record(agentName, context.studentId(), context.sessionId(), context.conceptId(),
                decisionSummary, reasoning, output.getConfidence(), outcome);
    }
}
