package com.smart.tutor.diagnosis.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Learning Diagnosis DTO (Chapter 9C -- Learning Diagnosis Engine).
 *
 * The flattened, JSON-friendly shape {@code POST /api/v1/diagnosis/analyze}
 * returns -- built by {@link com.smart.tutor.diagnosis.LearningDiagnosisMapper}
 * from a {@link com.smart.tutor.diagnosis.LearningDiagnosisResult}, the
 * same DTO Pattern split Chapter 9B uses between {@code ReasoningResult}
 * and {@code ReasoningDTO}. Mutable plain class (Jackson-friendly, no
 * constructor-binding surprises) rather than a record, matching {@code
 * ReasoningDTO}'s own shape.
 */
public class LearningDiagnosisDTO {

    private String diagnosisId;
    private Long studentId;
    private Long sessionId;
    private String reasoningId;

    private double confidenceOverall;
    private double sourceReliability;
    private double classificationConsistency;

    private String learningStyle;
    private String knowledgeReadiness;
    private String learningFoundation;
    private String retentionStatus;
    private String reasoningAbility;
    private String confidenceLevel;
    private String motivationLevel;
    private String learningMomentum;
    private String learningStability;
    private String cognitiveLoad;

    private String headline;
    private List<String> highlights;

    private LocalDateTime timestamp;

    public LearningDiagnosisDTO() {}

    public String getDiagnosisId() { return diagnosisId; }
    public void setDiagnosisId(String diagnosisId) { this.diagnosisId = diagnosisId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public String getReasoningId() { return reasoningId; }
    public void setReasoningId(String reasoningId) { this.reasoningId = reasoningId; }

    public double getConfidenceOverall() { return confidenceOverall; }
    public void setConfidenceOverall(double confidenceOverall) { this.confidenceOverall = confidenceOverall; }

    public double getSourceReliability() { return sourceReliability; }
    public void setSourceReliability(double sourceReliability) { this.sourceReliability = sourceReliability; }

    public double getClassificationConsistency() { return classificationConsistency; }
    public void setClassificationConsistency(double classificationConsistency) { this.classificationConsistency = classificationConsistency; }

    public String getLearningStyle() { return learningStyle; }
    public void setLearningStyle(String learningStyle) { this.learningStyle = learningStyle; }

    public String getKnowledgeReadiness() { return knowledgeReadiness; }
    public void setKnowledgeReadiness(String knowledgeReadiness) { this.knowledgeReadiness = knowledgeReadiness; }

    public String getLearningFoundation() { return learningFoundation; }
    public void setLearningFoundation(String learningFoundation) { this.learningFoundation = learningFoundation; }

    public String getRetentionStatus() { return retentionStatus; }
    public void setRetentionStatus(String retentionStatus) { this.retentionStatus = retentionStatus; }

    public String getReasoningAbility() { return reasoningAbility; }
    public void setReasoningAbility(String reasoningAbility) { this.reasoningAbility = reasoningAbility; }

    public String getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(String confidenceLevel) { this.confidenceLevel = confidenceLevel; }

    public String getMotivationLevel() { return motivationLevel; }
    public void setMotivationLevel(String motivationLevel) { this.motivationLevel = motivationLevel; }

    public String getLearningMomentum() { return learningMomentum; }
    public void setLearningMomentum(String learningMomentum) { this.learningMomentum = learningMomentum; }

    public String getLearningStability() { return learningStability; }
    public void setLearningStability(String learningStability) { this.learningStability = learningStability; }

    public String getCognitiveLoad() { return cognitiveLoad; }
    public void setCognitiveLoad(String cognitiveLoad) { this.cognitiveLoad = cognitiveLoad; }

    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }

    public List<String> getHighlights() { return highlights; }
    public void setHighlights(List<String> highlights) { this.highlights = highlights; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
