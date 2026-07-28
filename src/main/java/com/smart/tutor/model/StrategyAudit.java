package com.smart.tutor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Strategy Audit (Chapter 9D -- Strategy Selection Engine).
 *
 * The chapter brief's "Strategy Audit: Stores complete audit logs" --
 * kept as a separate table from {@link StrategyHistory} on purpose,
 * mirroring how Chapter 9C splits "what was the outcome" ({@code
 * LearningDiagnosisHistory}) from "how much should it be trusted"
 * ({@code LearningDiagnosisAudit}). Where StrategyHistory records the
 * selected strategy and its score, StrategyAudit records the
 * confidence/trust trail behind it (diagnosis reliability, ranking
 * margin, and how many explanation findings -- including how many
 * candidates were even considered) so a caller can ask "how much should
 * I trust selection X" independently of "what did selection X actually
 * pick."
 */
@Entity
@Table(name = "strategy_audit")
public class StrategyAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "strategy_id", nullable = false)
    private String strategyId;

    @Column(name = "diagnosis_id")
    private String diagnosisId;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "confidence_overall", nullable = false)
    private double confidenceOverall;

    @Column(name = "diagnosis_reliability", nullable = false)
    private double diagnosisReliability;

    @Column(name = "ranking_margin", nullable = false)
    private double rankingMargin;

    @Column(name = "reliable", nullable = false)
    private boolean reliable;

    @Column(name = "candidate_count", nullable = false)
    private int candidateCount;

    @Column(name = "finding_count", nullable = false)
    private int findingCount;

    @Column(name = "warning_finding_count", nullable = false)
    private int warningFindingCount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public StrategyAudit() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStrategyId() { return strategyId; }
    public void setStrategyId(String strategyId) { this.strategyId = strategyId; }

    public String getDiagnosisId() { return diagnosisId; }
    public void setDiagnosisId(String diagnosisId) { this.diagnosisId = diagnosisId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public double getConfidenceOverall() { return confidenceOverall; }
    public void setConfidenceOverall(double confidenceOverall) { this.confidenceOverall = confidenceOverall; }

    public double getDiagnosisReliability() { return diagnosisReliability; }
    public void setDiagnosisReliability(double diagnosisReliability) { this.diagnosisReliability = diagnosisReliability; }

    public double getRankingMargin() { return rankingMargin; }
    public void setRankingMargin(double rankingMargin) { this.rankingMargin = rankingMargin; }

    public boolean isReliable() { return reliable; }
    public void setReliable(boolean reliable) { this.reliable = reliable; }

    public int getCandidateCount() { return candidateCount; }
    public void setCandidateCount(int candidateCount) { this.candidateCount = candidateCount; }

    public int getFindingCount() { return findingCount; }
    public void setFindingCount(int findingCount) { this.findingCount = findingCount; }

    public int getWarningFindingCount() { return warningFindingCount; }
    public void setWarningFindingCount(int warningFindingCount) { this.warningFindingCount = warningFindingCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
