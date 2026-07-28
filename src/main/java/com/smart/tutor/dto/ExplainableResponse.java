package com.smart.tutor.dto;

/**
 * Explainability Layer contract (Phase 1, item 4).
 *
 * Every response type an AiAgent can return exposes a short, human-readable
 * "why" string alongside its verdict/output. AgentOrchestrator persists
 * this (with confidence and acceptance outcome) as an ExplainabilityRecord
 * so teacher dashboards can show *why* the AI concluded what it did,
 * not just the number.
 */
public interface ExplainableResponse {

    String getReasoning();

    void setReasoning(String reasoning);
}
