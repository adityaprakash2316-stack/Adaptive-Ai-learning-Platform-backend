package com.smart.tutor.dto;

/**
 * Mirrors the JSON contract the LLM is instructed to return, e.g.:
 * {
 *   "hint": "Think about the base case.",
 *   "nextState": "VERIFYING",
 *   "misconception": "Missing stopping condition",
 *   "confidence": 0.91
 * }
 *
 * Spring Boot parses this and NEVER lets the LLM directly set application
 * state -- TutoringService validates nextState against the allowed
 * transitions for the session's current status before applying it.
 */
public class AiTutorResponse implements ConfidenceAware, ExplainableResponse {

    private String hint;
    private String reasoning;
    private String nextState;
    private String misconception;
    private Double confidence;

    public AiTutorResponse() {}

    public String getHint() { return hint; }
    public void setHint(String hint) { this.hint = hint; }

    public String getReasoning() { return reasoning; }
    public void setReasoning(String reasoning) { this.reasoning = reasoning; }

    public String getNextState() { return nextState; }
    public void setNextState(String nextState) { this.nextState = nextState; }

    public String getMisconception() { return misconception; }
    public void setMisconception(String misconception) { this.misconception = misconception; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }
}
