package com.smart.tutor.prediction;

import java.util.Map;

/**
 * Prediction Request (Phase 3, Chapter 7).
 *
 * Plain DTO sent as the JSON body of PredictionClient's POST to the
 * Python ml-engine's /api/v1/predict (see api/schemas.py's
 * PredictRequestSchema on the Python side -- field names match
 * exactly so Jackson's default camelCase (de)serialization needs no
 * custom mapping in either direction).
 *
 * `features` is a plain Map<String, Double> rather than a typed
 * FeatureVector object -- the Python side's PredictionValidator is
 * already the single source of truth for which feature names/order
 * are required (it reads engineered/manifest.json), so this DTO
 * doesn't re-declare that contract on the Java side; it just carries
 * whatever FeatureExtractorService/FeatureNormalizer already produced
 * (see service/feature/FeatureVector.java) across the wire unchanged.
 */
public class PredictionRequest {

    private Map<String, Double> features;
    private Long studentId;
    private Long sessionId;
    private String modelVersion;

    public PredictionRequest() {}

    public PredictionRequest(Map<String, Double> features, Long studentId, Long sessionId, String modelVersion) {
        this.features = features;
        this.studentId = studentId;
        this.sessionId = sessionId;
        this.modelVersion = modelVersion;
    }

    public Map<String, Double> getFeatures() { return features; }
    public void setFeatures(Map<String, Double> features) { this.features = features; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }
}
