package com.smart.tutor.dto.memory;

import java.util.List;

/**
 * Short-Term Memory (Phase 2, Chapter 4 / Module 9 memory optimization).
 *
 * Scoped to the current tutoring session and current concept only --
 * "what's happening right now". Nothing here is expected to outlive the
 * session it was built for; permanent facts belong in LongTermMemory,
 * BehaviorMemory, KnowledgeMemory, or LearningMemory instead. Kept
 * intentionally small since this is the layer every single turn's prompt
 * needs, per Chapter 4's memory-prioritization ordering.
 */
public class ShortTermMemory {

    private Long studentId;
    private Long currentConceptId;
    private Double currentConceptMastery;
    private List<String> recentMisconceptions;
    private Integer currentHintLevel;
    private Integer currentAttemptCount;

    public ShortTermMemory() {}

    public ShortTermMemory(Long studentId, Long currentConceptId, Double currentConceptMastery,
                            List<String> recentMisconceptions, Integer currentHintLevel, Integer currentAttemptCount) {
        this.studentId = studentId;
        this.currentConceptId = currentConceptId;
        this.currentConceptMastery = currentConceptMastery;
        this.recentMisconceptions = recentMisconceptions;
        this.currentHintLevel = currentHintLevel;
        this.currentAttemptCount = currentAttemptCount;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getCurrentConceptId() { return currentConceptId; }
    public void setCurrentConceptId(Long currentConceptId) { this.currentConceptId = currentConceptId; }

    public Double getCurrentConceptMastery() { return currentConceptMastery; }
    public void setCurrentConceptMastery(Double currentConceptMastery) { this.currentConceptMastery = currentConceptMastery; }

    public List<String> getRecentMisconceptions() { return recentMisconceptions; }
    public void setRecentMisconceptions(List<String> recentMisconceptions) { this.recentMisconceptions = recentMisconceptions; }

    public Integer getCurrentHintLevel() { return currentHintLevel; }
    public void setCurrentHintLevel(Integer currentHintLevel) { this.currentHintLevel = currentHintLevel; }

    public Integer getCurrentAttemptCount() { return currentAttemptCount; }
    public void setCurrentAttemptCount(Integer currentAttemptCount) { this.currentAttemptCount = currentAttemptCount; }
}
