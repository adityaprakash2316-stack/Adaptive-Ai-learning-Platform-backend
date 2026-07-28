package com.smart.tutor.dto;

import java.util.List;

public class FeedbackResponse implements ConfidenceAware, ExplainableResponse {

    private List<String> strengths;
    private List<String> weaknesses;
    private String misconception;
    private String nextStudyPlan;
    private Double confidence;
    private String reasoning;

    public FeedbackResponse() {}

    public List<String> getStrengths() { return strengths; }
    public void setStrengths(List<String> strengths) { this.strengths = strengths; }

    public List<String> getWeaknesses() { return weaknesses; }
    public void setWeaknesses(List<String> weaknesses) { this.weaknesses = weaknesses; }

    public String getMisconception() { return misconception; }
    public void setMisconception(String misconception) { this.misconception = misconception; }

    public String getNextStudyPlan() { return nextStudyPlan; }
    public void setNextStudyPlan(String nextStudyPlan) { this.nextStudyPlan = nextStudyPlan; }

    @Override
    public Double getConfidence() { return confidence; }
    @Override
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    @Override
    public String getReasoning() { return reasoning; }
    @Override
    public void setReasoning(String reasoning) { this.reasoning = reasoning; }
}
