package com.smart.tutor.decisionintelligence.agent;

import com.smart.tutor.dto.ConfidenceAware;
import com.smart.tutor.dto.ExplainableResponse;

public class DecisionNarrative implements ConfidenceAware, ExplainableResponse {

    private String recommendationSummary;
    private String teacherGuidance;
    private Double confidence;
    private String reasoning;

    public DecisionNarrative() {
    }

    public String getRecommendationSummary() {
        return recommendationSummary;
    }

    public void setRecommendationSummary(String recommendationSummary) {
        this.recommendationSummary = recommendationSummary;
    }

    public String getTeacherGuidance() {
        return teacherGuidance;
    }

    public void setTeacherGuidance(String teacherGuidance) {
        this.teacherGuidance = teacherGuidance;
    }

    @Override
    public Double getConfidence() {
        return confidence;
    }

    @Override
    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    @Override
    public String getReasoning() {
        return reasoning;
    }

    @Override
    public void setReasoning(String reasoning) {
        this.reasoning = reasoning;
    }
}
