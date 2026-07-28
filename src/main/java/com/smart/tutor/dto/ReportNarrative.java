package com.smart.tutor.dto;

import java.util.List;

public class ReportNarrative implements ConfidenceAware, ExplainableResponse {

    private List<String> recommendedTopics;
    private String studyPlan;
    private String predictedImprovement;
    private Double confidence;
    private String reasoning;

    public ReportNarrative() {}

    public List<String> getRecommendedTopics() { return recommendedTopics; }
    public void setRecommendedTopics(List<String> recommendedTopics) { this.recommendedTopics = recommendedTopics; }

    public String getStudyPlan() { return studyPlan; }
    public void setStudyPlan(String studyPlan) { this.studyPlan = studyPlan; }

    public String getPredictedImprovement() { return predictedImprovement; }
    public void setPredictedImprovement(String predictedImprovement) { this.predictedImprovement = predictedImprovement; }

    @Override
    public Double getConfidence() { return confidence; }
    @Override
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    @Override
    public String getReasoning() { return reasoning; }
    @Override
    public void setReasoning(String reasoning) { this.reasoning = reasoning; }
}
