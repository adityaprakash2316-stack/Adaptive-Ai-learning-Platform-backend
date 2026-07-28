package com.smart.tutor.dto;

/**
 * Used by KnowledgeGapAgent, AnalyticsAgent, and LearningPathAgent -- any
 * agent whose job is purely "explain a backend-computed decision in
 * natural language." The "reason" field doubles as the ExplainableResponse
 * reasoning text; there's no separate verdict to explain it apart from.
 */
public class ReasonResponse implements ConfidenceAware, ExplainableResponse {

    private String reason;
    private Double confidence;

    public ReasonResponse() {}

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    @Override
    public Double getConfidence() { return confidence; }
    @Override
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    @Override
    public String getReasoning() { return reason; }
    @Override
    public void setReasoning(String reasoning) { this.reason = reasoning; }
}
