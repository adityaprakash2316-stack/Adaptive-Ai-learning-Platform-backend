package com.smart.tutor.dto.memory;

import java.util.List;

/**
 * Knowledge Memory (Phase 2, Chapter 4 / Module 9 memory optimization).
 *
 * "What concepts has this student mastered?" -- purely academic state,
 * sourced from StudentConceptMastery via StudentContextService's strong/
 * weak split. Deliberately excludes the current concept's mastery score
 * (that belongs to ShortTermMemory, since it's what the current turn is
 * actually about) to avoid the same number appearing in two layers.
 */
public class KnowledgeMemory {

    private Long studentId;
    private List<String> strongConcepts;
    private List<String> weakConcepts;
    private Double averageQuizScore;
    private Double averageVerificationScore;
    private Double masteryTrend;

    public KnowledgeMemory() {}

    public KnowledgeMemory(Long studentId, List<String> strongConcepts, List<String> weakConcepts,
                            Double averageQuizScore, Double averageVerificationScore, Double masteryTrend) {
        this.studentId = studentId;
        this.strongConcepts = strongConcepts;
        this.weakConcepts = weakConcepts;
        this.averageQuizScore = averageQuizScore;
        this.averageVerificationScore = averageVerificationScore;
        this.masteryTrend = masteryTrend;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public List<String> getStrongConcepts() { return strongConcepts; }
    public void setStrongConcepts(List<String> strongConcepts) { this.strongConcepts = strongConcepts; }

    public List<String> getWeakConcepts() { return weakConcepts; }
    public void setWeakConcepts(List<String> weakConcepts) { this.weakConcepts = weakConcepts; }

    public Double getAverageQuizScore() { return averageQuizScore; }
    public void setAverageQuizScore(Double averageQuizScore) { this.averageQuizScore = averageQuizScore; }

    public Double getAverageVerificationScore() { return averageVerificationScore; }
    public void setAverageVerificationScore(Double averageVerificationScore) { this.averageVerificationScore = averageVerificationScore; }

    public Double getMasteryTrend() { return masteryTrend; }
    public void setMasteryTrend(Double masteryTrend) { this.masteryTrend = masteryTrend; }
}
