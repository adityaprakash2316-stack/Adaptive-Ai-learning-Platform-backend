package com.smart.tutor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Learning Diagnosis History (Chapter 9C -- Learning Diagnosis Engine).
 *
 * One row per {@link com.smart.tutor.diagnosis.LearningDiagnosisResult}
 * ever produced by {@code LearningDiagnosisEngine} -- the chapter
 * brief's "Diagnosis History: Stores all diagnosis records." Same
 * relationship to LearningDiagnosisResult that {@code ReasoningHistory}
 * has to ReasoningResult: a durable, queryable trail of the headline
 * classifications (style, foundation, readiness, retention, reasoning
 * ability, stability, momentum, motivation, cognitive load) plus the
 * confidence breakdown, not a full re-serialization of the profile's
 * full explanation trail -- that stays in the in-memory
 * {@code LearningDiagnosisResult} for the request that produced it.
 * Placed in {@code com.smart.tutor.model} and paired with a repository
 * in {@code com.smart.tutor.repository}, matching this codebase's
 * existing convention (see {@code ReasoningHistory} /
 * {@code ReasoningHistoryRepository}) rather than the chapter brief's
 * flat package listing.
 */
@Entity
@Table(name = "learning_diagnosis_history")
public class LearningDiagnosisHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "diagnosis_id", nullable = false)
    private String diagnosisId;

    @Column(name = "reasoning_id")
    private String reasoningId;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "headline", length = 500)
    private String headline;

    @Column(name = "learning_style", nullable = false)
    private String learningStyle;

    @Column(name = "learning_foundation", nullable = false)
    private String learningFoundation;

    @Column(name = "knowledge_readiness", nullable = false)
    private String knowledgeReadiness;

    @Column(name = "retention_status", nullable = false)
    private String retentionStatus;

    @Column(name = "reasoning_ability", nullable = false)
    private String reasoningAbility;

    @Column(name = "learning_stability", nullable = false)
    private String learningStability;

    @Column(name = "learning_momentum", nullable = false)
    private String learningMomentum;

    @Column(name = "motivation", nullable = false)
    private String motivation;

    @Column(name = "cognitive_load", nullable = false)
    private String cognitiveLoad;

    @Column(name = "confidence_overall", nullable = false)
    private double confidenceOverall;

    @Column(name = "source_reliability", nullable = false)
    private double sourceReliability;

    @Column(name = "classification_consistency", nullable = false)
    private double classificationConsistency;

    /** When the LearningDiagnosisResult itself was produced
     * (LearningDiagnosisResult#timestamp()), distinct from createdAt below (when this
     * history row was written). */
    @Column(name = "diagnosed_at")
    private LocalDateTime diagnosedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public LearningDiagnosisHistory() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDiagnosisId() { return diagnosisId; }
    public void setDiagnosisId(String diagnosisId) { this.diagnosisId = diagnosisId; }

    public String getReasoningId() { return reasoningId; }
    public void setReasoningId(String reasoningId) { this.reasoningId = reasoningId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }

    public String getLearningStyle() { return learningStyle; }
    public void setLearningStyle(String learningStyle) { this.learningStyle = learningStyle; }

    public String getLearningFoundation() { return learningFoundation; }
    public void setLearningFoundation(String learningFoundation) { this.learningFoundation = learningFoundation; }

    public String getKnowledgeReadiness() { return knowledgeReadiness; }
    public void setKnowledgeReadiness(String knowledgeReadiness) { this.knowledgeReadiness = knowledgeReadiness; }

    public String getRetentionStatus() { return retentionStatus; }
    public void setRetentionStatus(String retentionStatus) { this.retentionStatus = retentionStatus; }

    public String getReasoningAbility() { return reasoningAbility; }
    public void setReasoningAbility(String reasoningAbility) { this.reasoningAbility = reasoningAbility; }

    public String getLearningStability() { return learningStability; }
    public void setLearningStability(String learningStability) { this.learningStability = learningStability; }

    public String getLearningMomentum() { return learningMomentum; }
    public void setLearningMomentum(String learningMomentum) { this.learningMomentum = learningMomentum; }

    public String getMotivation() { return motivation; }
    public void setMotivation(String motivation) { this.motivation = motivation; }

    public String getCognitiveLoad() { return cognitiveLoad; }
    public void setCognitiveLoad(String cognitiveLoad) { this.cognitiveLoad = cognitiveLoad; }

    public double getConfidenceOverall() { return confidenceOverall; }
    public void setConfidenceOverall(double confidenceOverall) { this.confidenceOverall = confidenceOverall; }

    public double getSourceReliability() { return sourceReliability; }
    public void setSourceReliability(double sourceReliability) { this.sourceReliability = sourceReliability; }

    public double getClassificationConsistency() { return classificationConsistency; }
    public void setClassificationConsistency(double classificationConsistency) { this.classificationConsistency = classificationConsistency; }

    public LocalDateTime getDiagnosedAt() { return diagnosedAt; }
    public void setDiagnosedAt(LocalDateTime diagnosedAt) { this.diagnosedAt = diagnosedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
