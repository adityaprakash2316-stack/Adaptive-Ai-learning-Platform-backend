package com.smart.tutor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Strategy History (Chapter 9D -- Strategy Selection Engine).
 *
 * One row per {@link com.smart.tutor.strategy.StrategyResult} ever
 * produced by {@code StrategySelectionEngine} -- the chapter brief's
 * "Strategy History." Same relationship to StrategyResult that {@code
 * LearningDiagnosisHistory} has to LearningDiagnosisResult: a durable,
 * queryable trail of the headline outcome (selected strategy, ranking
 * score, confidence breakdown), not a full re-serialization of every
 * candidate's evaluation -- that stays in the in-memory {@code
 * StrategyResult} for the request that produced it. Placed in {@code
 * com.smart.tutor.model} and paired with a repository in {@code
 * com.smart.tutor.repository}, matching this codebase's existing
 * convention rather than the chapter brief's flat package listing.
 */
@Entity
@Table(name = "strategy_history")
public class StrategyHistory {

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

    @Column(name = "selected_strategy", nullable = false)
    private String selectedStrategy;

    @Column(name = "ranking_score", nullable = false)
    private double rankingScore;

    @Column(name = "selection_reason", length = 1000)
    private String selectionReason;

    @Column(name = "headline", length = 500)
    private String headline;

    @Column(name = "confidence_overall", nullable = false)
    private double confidenceOverall;

    @Column(name = "diagnosis_reliability", nullable = false)
    private double diagnosisReliability;

    @Column(name = "ranking_margin", nullable = false)
    private double rankingMargin;

    /** When the StrategyResult itself was produced (StrategyResult#timestamp()), distinct
     * from createdAt below (when this history row was written). */
    @Column(name = "selected_at")
    private LocalDateTime selectedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public StrategyHistory() {}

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

    public String getSelectedStrategy() { return selectedStrategy; }
    public void setSelectedStrategy(String selectedStrategy) { this.selectedStrategy = selectedStrategy; }

    public double getRankingScore() { return rankingScore; }
    public void setRankingScore(double rankingScore) { this.rankingScore = rankingScore; }

    public String getSelectionReason() { return selectionReason; }
    public void setSelectionReason(String selectionReason) { this.selectionReason = selectionReason; }

    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }

    public double getConfidenceOverall() { return confidenceOverall; }
    public void setConfidenceOverall(double confidenceOverall) { this.confidenceOverall = confidenceOverall; }

    public double getDiagnosisReliability() { return diagnosisReliability; }
    public void setDiagnosisReliability(double diagnosisReliability) { this.diagnosisReliability = diagnosisReliability; }

    public double getRankingMargin() { return rankingMargin; }
    public void setRankingMargin(double rankingMargin) { this.rankingMargin = rankingMargin; }

    public LocalDateTime getSelectedAt() { return selectedAt; }
    public void setSelectedAt(LocalDateTime selectedAt) { this.selectedAt = selectedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
