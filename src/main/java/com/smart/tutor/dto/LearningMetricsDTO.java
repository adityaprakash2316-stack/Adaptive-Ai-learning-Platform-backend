package com.smart.tutor.dto;

import java.time.LocalDateTime;

/**
 * Learning Metrics (Phase 2, Chapter 6 dashboard extension).
 *
 * A reusable bundle of the nine metrics dashboards need, computed fresh
 * from StudentBehavior / StudentConceptMastery / TutoringSession by
 * LearningMetricsService. Deliberately separate from
 * StudentLearningProfile (Chapter 3's persisted digital twin): that
 * entity is the current-state snapshot the Decision Engine and Prompt
 * Builder read every turn; this DTO is a read-model purpose-built for
 * charts and cards, computed on request rather than upserted to a table.
 * Several formulas overlap in spirit with StudentLearningProfileService's
 * heuristics -- see LearningMetricsService for the exact (and in some
 * cases intentionally different) definitions.
 */
public class LearningMetricsDTO {

    private Long studentId;

    // Fraction of sessions that reached MASTERED -- "how fast is this student improving".
    private Double learningVelocity;

    // 0.0-1.0: fraction of concepts not reviewed recently that are still above the strong threshold.
    private Double retentionScore;

    // Percent-style change in average quiz score, second half of history vs first half.
    private Double improvementIndex;

    // 0.0-1.0: how much of problem-solving is hint-driven vs attempt-driven.
    private Double hintDependency;

    // Slope of reasoning-length signal over time (second half minus first half, normalized).
    private Double reasoningGrowth;

    // 0.0-1.0: how evenly spaced study sessions are (low variance in gaps = high consistency).
    private Double consistencyScore;

    // Slope of confidenceScore over time (second half minus first half).
    private Double confidenceGrowth;

    // 0.0-1.0: fraction of attempted concepts currently at/above the mastery threshold.
    private Double knowledgeGrowth;

    // Slope of masteryScore over time (second half minus first half).
    private Double masteryTrend;

    private LocalDateTime computedAt;

    public LearningMetricsDTO() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Double getLearningVelocity() { return learningVelocity; }
    public void setLearningVelocity(Double learningVelocity) { this.learningVelocity = learningVelocity; }

    public Double getRetentionScore() { return retentionScore; }
    public void setRetentionScore(Double retentionScore) { this.retentionScore = retentionScore; }

    public Double getImprovementIndex() { return improvementIndex; }
    public void setImprovementIndex(Double improvementIndex) { this.improvementIndex = improvementIndex; }

    public Double getHintDependency() { return hintDependency; }
    public void setHintDependency(Double hintDependency) { this.hintDependency = hintDependency; }

    public Double getReasoningGrowth() { return reasoningGrowth; }
    public void setReasoningGrowth(Double reasoningGrowth) { this.reasoningGrowth = reasoningGrowth; }

    public Double getConsistencyScore() { return consistencyScore; }
    public void setConsistencyScore(Double consistencyScore) { this.consistencyScore = consistencyScore; }

    public Double getConfidenceGrowth() { return confidenceGrowth; }
    public void setConfidenceGrowth(Double confidenceGrowth) { this.confidenceGrowth = confidenceGrowth; }

    public Double getKnowledgeGrowth() { return knowledgeGrowth; }
    public void setKnowledgeGrowth(Double knowledgeGrowth) { this.knowledgeGrowth = knowledgeGrowth; }

    public Double getMasteryTrend() { return masteryTrend; }
    public void setMasteryTrend(Double masteryTrend) { this.masteryTrend = masteryTrend; }

    public LocalDateTime getComputedAt() { return computedAt; }
    public void setComputedAt(LocalDateTime computedAt) { this.computedAt = computedAt; }
}
