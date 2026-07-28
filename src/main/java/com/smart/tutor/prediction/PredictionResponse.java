package com.smart.tutor.prediction;

import java.util.Map;

/**
 * Prediction Response (Phase 3, Chapter 7).
 *
 * Mirrors api/schemas.py's PredictResponseSchema field-for-field, so
 * Jackson can deserialize the Python service's JSON response directly
 * into this class with no custom mapping -- PredictionMapper.java
 * exists for translating *this* into whatever shape a controller/
 * caller on the Java side actually wants, not for parsing the wire
 * format itself.
 */
public class PredictionResponse {

    private String requestId;
    private Long studentId;
    private String modelVersion;
    private double mastery;
    private double confidence;
    private double confusion;
    private double difficulty;
    private NextConcept nextConcept;
    private double hintLevel;
    private double dropoutRisk;
    private double learningVelocity;
    private Map<String, Object> rawScores;
    private String predictedAt;
    private boolean fromCache;

    public PredictionResponse() {}

    /** Mirrors api/schemas.py's NextConceptSchema. */
    public static class NextConcept {
        private int index;
        private double probability;

        public NextConcept() {}

        public int getIndex() { return index; }
        public void setIndex(int index) { this.index = index; }

        public double getProbability() { return probability; }
        public void setProbability(double probability) { this.probability = probability; }
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }

    public double getMastery() { return mastery; }
    public void setMastery(double mastery) { this.mastery = mastery; }

    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }

    public double getConfusion() { return confusion; }
    public void setConfusion(double confusion) { this.confusion = confusion; }

    public double getDifficulty() { return difficulty; }
    public void setDifficulty(double difficulty) { this.difficulty = difficulty; }

    public NextConcept getNextConcept() { return nextConcept; }
    public void setNextConcept(NextConcept nextConcept) { this.nextConcept = nextConcept; }

    public double getHintLevel() { return hintLevel; }
    public void setHintLevel(double hintLevel) { this.hintLevel = hintLevel; }

    public double getDropoutRisk() { return dropoutRisk; }
    public void setDropoutRisk(double dropoutRisk) { this.dropoutRisk = dropoutRisk; }

    public double getLearningVelocity() { return learningVelocity; }
    public void setLearningVelocity(double learningVelocity) { this.learningVelocity = learningVelocity; }

    public Map<String, Object> getRawScores() { return rawScores; }
    public void setRawScores(Map<String, Object> rawScores) { this.rawScores = rawScores; }

    public String getPredictedAt() { return predictedAt; }
    public void setPredictedAt(String predictedAt) { this.predictedAt = predictedAt; }

    public boolean isFromCache() { return fromCache; }
    public void setFromCache(boolean fromCache) { this.fromCache = fromCache; }
}
