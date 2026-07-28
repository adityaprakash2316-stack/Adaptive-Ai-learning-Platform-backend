package com.smart.tutor.dto;

/**
 * Confidence Layer contract (Phase 1, item 3).
 *
 * Every response type an AiAgent can return implements this so
 * {@code AgentOrchestrator} can enforce the acceptance threshold
 * uniformly, without knowing anything about hints vs. quizzes vs.
 * analytics narratives. A missing confidence is treated as 0.0 (reject),
 * never as "trust it" -- the LLM must earn acceptance, not default into it.
 */
public interface ConfidenceAware {

    Double getConfidence();

    void setConfidence(Double confidence);

    default double confidenceOrZero() {
        Double c = getConfidence();
        return c == null ? 0.0 : c;
    }
}
