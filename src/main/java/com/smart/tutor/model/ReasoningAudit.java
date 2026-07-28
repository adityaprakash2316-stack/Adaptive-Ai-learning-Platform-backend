package com.smart.tutor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Reasoning Audit (Chapter 9B -- AI Reasoning Engine, Half 2).
 *
 * The chapter brief's "Reasoning Audit: Maintains complete audit logs" --
 * kept as a separate table from {@link ReasoningHistory} on purpose,
 * mirroring how Chapter 9A splits "what was the outcome"
 * ({@code DecisionContextSnapshot}) from "how much should it be
 * trusted" ({@code DecisionContextAuditRecord}). Where ReasoningHistory
 * records the headline cognitive-state reading, ReasoningAudit records
 * the confidence/data-quality trail behind it (completeness, signal
 * consistency, prediction reliability, and how many explanation
 * findings -- including critical ones -- were raised), so a caller can
 * ask "how much should I trust reasoning result X" independently of
 * "what did reasoning result X actually say."
 */
@Entity
@Table(name = "reasoning_audit")
public class ReasoningAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reasoning_id", nullable = false)
    private String reasoningId;

    @Column(name = "context_id")
    private String contextId;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "confidence_overall", nullable = false)
    private double confidenceOverall;

    @Column(name = "data_completeness", nullable = false)
    private double dataCompleteness;

    @Column(name = "signal_consistency", nullable = false)
    private double signalConsistency;

    @Column(name = "prediction_reliability", nullable = false)
    private double predictionReliability;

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

    public ReasoningAudit() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReasoningId() { return reasoningId; }
    public void setReasoningId(String reasoningId) { this.reasoningId = reasoningId; }

    public String getContextId() { return contextId; }
    public void setContextId(String contextId) { this.contextId = contextId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public double getConfidenceOverall() { return confidenceOverall; }
    public void setConfidenceOverall(double confidenceOverall) { this.confidenceOverall = confidenceOverall; }

    public double getDataCompleteness() { return dataCompleteness; }
    public void setDataCompleteness(double dataCompleteness) { this.dataCompleteness = dataCompleteness; }

    public double getSignalConsistency() { return signalConsistency; }
    public void setSignalConsistency(double signalConsistency) { this.signalConsistency = signalConsistency; }

    public double getPredictionReliability() { return predictionReliability; }
    public void setPredictionReliability(double predictionReliability) { this.predictionReliability = predictionReliability; }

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
