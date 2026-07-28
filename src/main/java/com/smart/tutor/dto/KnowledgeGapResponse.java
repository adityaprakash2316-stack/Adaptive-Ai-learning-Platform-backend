package com.smart.tutor.dto;

import java.util.List;

public class KnowledgeGapResponse {

    private String weakConcept;
    private Double confidence;
    private String reason;
    private List<String> recommendedPath; // ordered concept names to study, weakest-first

    public KnowledgeGapResponse() {}

    public String getWeakConcept() { return weakConcept; }
    public void setWeakConcept(String weakConcept) { this.weakConcept = weakConcept; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public List<String> getRecommendedPath() { return recommendedPath; }
    public void setRecommendedPath(List<String> recommendedPath) { this.recommendedPath = recommendedPath; }
}
