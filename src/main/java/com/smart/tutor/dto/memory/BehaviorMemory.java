package com.smart.tutor.dto.memory;

import java.util.List;

/**
 * Behavior Memory (Phase 2, Chapter 4 / Module 9 memory optimization).
 *
 * "Does this student usually ask for a lot of hints?" -- habit-level
 * signals derived from the StudentBehavior log and the digital twin,
 * rather than academic outcomes (that's KnowledgeMemory) or stated/
 * inferred style preferences (that's LearningMemory).
 */
public class BehaviorMemory {

    private Long studentId;
    private Double averageHintLevel;
    private Double averageAttemptsPerSession;
    private Double motivationScore;
    private Double persistenceScore;
    private List<String> recentSuccesses;

    public BehaviorMemory() {}

    public BehaviorMemory(Long studentId, Double averageHintLevel, Double averageAttemptsPerSession,
                           Double motivationScore, Double persistenceScore, List<String> recentSuccesses) {
        this.studentId = studentId;
        this.averageHintLevel = averageHintLevel;
        this.averageAttemptsPerSession = averageAttemptsPerSession;
        this.motivationScore = motivationScore;
        this.persistenceScore = persistenceScore;
        this.recentSuccesses = recentSuccesses;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Double getAverageHintLevel() { return averageHintLevel; }
    public void setAverageHintLevel(Double averageHintLevel) { this.averageHintLevel = averageHintLevel; }

    public Double getAverageAttemptsPerSession() { return averageAttemptsPerSession; }
    public void setAverageAttemptsPerSession(Double averageAttemptsPerSession) { this.averageAttemptsPerSession = averageAttemptsPerSession; }

    public Double getMotivationScore() { return motivationScore; }
    public void setMotivationScore(Double motivationScore) { this.motivationScore = motivationScore; }

    public Double getPersistenceScore() { return persistenceScore; }
    public void setPersistenceScore(Double persistenceScore) { this.persistenceScore = persistenceScore; }

    public List<String> getRecentSuccesses() { return recentSuccesses; }
    public void setRecentSuccesses(List<String> recentSuccesses) { this.recentSuccesses = recentSuccesses; }
}
