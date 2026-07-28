package com.smart.tutor.insights.agent;

import com.smart.tutor.dto.ConfidenceAware;
import com.smart.tutor.dto.ExplainableResponse;

import java.util.List;

public class ActionableInsightNarrative implements ConfidenceAware, ExplainableResponse {

    private List<String> priorityActions;
    private String studyPlan;
    private String predictedOutcome;
    private Double confidence;
    private String reasoning;

    public ActionableInsightNarrative() {
    }

    public List<String> getPriorityActions() {
        return priorityActions;
    }

    public void setPriorityActions(List<String> priorityActions) {
        this.priorityActions = priorityActions;
    }

    public String getStudyPlan() {
        return studyPlan;
    }

    public void setStudyPlan(String studyPlan) {
        this.studyPlan = studyPlan;
    }

    public String getPredictedOutcome() {
        return predictedOutcome;
    }

    public void setPredictedOutcome(String predictedOutcome) {
        this.predictedOutcome = predictedOutcome;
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
