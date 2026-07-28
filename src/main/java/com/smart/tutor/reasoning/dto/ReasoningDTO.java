package com.smart.tutor.reasoning.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Reasoning DTO (Chapter 9B -- AI Reasoning Engine, Half 1).
 *
 * The flattened, JSON-friendly shape {@code POST /api/v1/reasoning/analyze}
 * returns -- built by {@link com.smart.tutor.reasoning.ReasoningMapper}
 * from a {@link com.smart.tutor.reasoning.ReasoningResult}, the same DTO
 * Pattern split Chapter 9A uses between {@code DecisionContext} and
 * {@code DecisionContextDTO}. Mutable plain class (Jackson-friendly, no
 * constructor-binding surprises) rather than a record, matching {@code
 * DecisionContextDTO}'s own shape.
 */
public class ReasoningDTO {

    private String reasoningId;
    private Long studentId;
    private Long sessionId;
    private String contextId;

    private String headline;
    private List<String> highlights;

    private double confidenceOverall;
    private double dataCompleteness;
    private double signalConsistency;
    private double predictionReliability;

    private String currentLearningState;
    private double learningStability;
    private double knowledgeReadiness;
    private double cognitiveReadiness;
    private String memoryStatus;

    private double learningConsistency;
    private double reasoningStability;
    private double confidenceStability;
    private double learningMomentum;
    private double attentionQuality;
    private double memoryUtilization;
    private double currentCognitiveLoad;
    private double conceptReadiness;

    private LocalDateTime timestamp;

    public ReasoningDTO() {}

    public String getReasoningId() { return reasoningId; }
    public void setReasoningId(String reasoningId) { this.reasoningId = reasoningId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public String getContextId() { return contextId; }
    public void setContextId(String contextId) { this.contextId = contextId; }

    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }

    public List<String> getHighlights() { return highlights; }
    public void setHighlights(List<String> highlights) { this.highlights = highlights; }

    public double getConfidenceOverall() { return confidenceOverall; }
    public void setConfidenceOverall(double confidenceOverall) { this.confidenceOverall = confidenceOverall; }

    public double getDataCompleteness() { return dataCompleteness; }
    public void setDataCompleteness(double dataCompleteness) { this.dataCompleteness = dataCompleteness; }

    public double getSignalConsistency() { return signalConsistency; }
    public void setSignalConsistency(double signalConsistency) { this.signalConsistency = signalConsistency; }

    public double getPredictionReliability() { return predictionReliability; }
    public void setPredictionReliability(double predictionReliability) { this.predictionReliability = predictionReliability; }

    public String getCurrentLearningState() { return currentLearningState; }
    public void setCurrentLearningState(String currentLearningState) { this.currentLearningState = currentLearningState; }

    public double getLearningStability() { return learningStability; }
    public void setLearningStability(double learningStability) { this.learningStability = learningStability; }

    public double getKnowledgeReadiness() { return knowledgeReadiness; }
    public void setKnowledgeReadiness(double knowledgeReadiness) { this.knowledgeReadiness = knowledgeReadiness; }

    public double getCognitiveReadiness() { return cognitiveReadiness; }
    public void setCognitiveReadiness(double cognitiveReadiness) { this.cognitiveReadiness = cognitiveReadiness; }

    public String getMemoryStatus() { return memoryStatus; }
    public void setMemoryStatus(String memoryStatus) { this.memoryStatus = memoryStatus; }

    public double getLearningConsistency() { return learningConsistency; }
    public void setLearningConsistency(double learningConsistency) { this.learningConsistency = learningConsistency; }

    public double getReasoningStability() { return reasoningStability; }
    public void setReasoningStability(double reasoningStability) { this.reasoningStability = reasoningStability; }

    public double getConfidenceStability() { return confidenceStability; }
    public void setConfidenceStability(double confidenceStability) { this.confidenceStability = confidenceStability; }

    public double getLearningMomentum() { return learningMomentum; }
    public void setLearningMomentum(double learningMomentum) { this.learningMomentum = learningMomentum; }

    public double getAttentionQuality() { return attentionQuality; }
    public void setAttentionQuality(double attentionQuality) { this.attentionQuality = attentionQuality; }

    public double getMemoryUtilization() { return memoryUtilization; }
    public void setMemoryUtilization(double memoryUtilization) { this.memoryUtilization = memoryUtilization; }

    public double getCurrentCognitiveLoad() { return currentCognitiveLoad; }
    public void setCurrentCognitiveLoad(double currentCognitiveLoad) { this.currentCognitiveLoad = currentCognitiveLoad; }

    public double getConceptReadiness() { return conceptReadiness; }
    public void setConceptReadiness(double conceptReadiness) { this.conceptReadiness = conceptReadiness; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
