package com.smart.tutor.decisioncontext.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

/**
 * Build Decision Context Request (Chapter 9A).
 *
 * Body shape for {@code POST /api/v1/decision/context/build}: {@code
 * features} is optional -- when omitted, DecisionContextController
 * pulls the student/session's latest Feature Store vector instead of
 * requiring the caller to re-supply raw features (mirrors
 * PredictionController's own "predict from an existing FeatureStore
 * row" endpoint).
 */
public class BuildDecisionContextRequest {

    @NotNull
    private Long studentId;

    private Long sessionId;

    private Map<String, Double> features;

    private String modelVersion;

    public BuildDecisionContextRequest() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public Map<String, Double> getFeatures() { return features; }
    public void setFeatures(Map<String, Double> features) { this.features = features; }

    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }
}
