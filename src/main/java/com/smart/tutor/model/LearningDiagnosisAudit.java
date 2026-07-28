package com.smart.tutor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Learning Diagnosis Audit (Chapter 9C -- Learning Diagnosis Engine).
 *
 * The chapter brief's "Diagnosis Audit: Stores complete audit logs" --
 * kept as a separate table from {@link LearningDiagnosisHistory} on
 * purpose, mirroring how Chapter 9B splits "what was the outcome"
 * ({@code ReasoningHistory}) from "how much should it be trusted"
 * ({@code ReasoningAudit}). Where LearningDiagnosisHistory records the
 * headline classifications, LearningDiagnosisAudit records the
 * confidence/trust trail behind them (source reliability,
 * classification consistency, and how many explanation findings --
 * including critical ones -- were raised), so a caller can ask "how
 * much should I trust diagnosis X" independently of "what did diagnosis
 * X actually say."
 */
@Entity
@Table(name = "learning_diagnosis_audit")
public class LearningDiagnosisAudit {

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

    @Column(name = "confidence_overall", nullable = false)
    private double confidenceOverall;

    @Column(name = "source_reliability", nullable = false)
    private double sourceReliability;

    @Column(name = "classification_consistency", nullable = false)
    private double classificationConsistency;

    @Column(name = "reliable", nullable = false)
    private boolean reliable;

    @Column(name = "finding_count", nullable = false)
    private int findingCount;

    @Column(name = "critical_finding_count", nullable = false)
    private int criticalFindingCount;

    @Column(name = "warning_finding_count", nullable = false)
    private int warningFindingCount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public LearningDiagnosisAudit() {}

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

    public double getConfidenceOverall() { return confidenceOverall; }
    public void setConfidenceOverall(double confidenceOverall) { this.confidenceOverall = confidenceOverall; }

    public double getSourceReliability() { return sourceReliability; }
    public void setSourceReliability(double sourceReliability) { this.sourceReliability = sourceReliability; }

    public double getClassificationConsistency() { return classificationConsistency; }
    public void setClassificationConsistency(double classificationConsistency) { this.classificationConsistency = classificationConsistency; }

    public boolean isReliable() { return reliable; }
    public void setReliable(boolean reliable) { this.reliable = reliable; }

    public int getFindingCount() { return findingCount; }
    public void setFindingCount(int findingCount) { this.findingCount = findingCount; }

    public int getCriticalFindingCount() { return criticalFindingCount; }
    public void setCriticalFindingCount(int criticalFindingCount) { this.criticalFindingCount = criticalFindingCount; }

    public int getWarningFindingCount() { return warningFindingCount; }
    public void setWarningFindingCount(int warningFindingCount) { this.warningFindingCount = warningFindingCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
