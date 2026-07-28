package com.smart.tutor.dto.memory;

/**
 * Learning Memory (Phase 2, Chapter 4 / Module 9 memory optimization).
 *
 * "How does this student learn, and what teaching style works?" --
 * self-reported preferences (learningStyle, preferredLanguage,
 * favoriteExampleDomain) layered with observed signals (observedLearningStyle,
 * reasoningScore, confidenceTrend, learningVelocity, memoryRetentionScore)
 * that the Prompt Builder uses to shape explanations. This is the only
 * layer that mixes "what the student said" with "what the system
 * inferred" -- they're kept side by side deliberately (see
 * StudentContextService javadoc) rather than merged into one value.
 */
public class LearningMemory {

    private Long studentId;
    private String learningStyle; // self-reported
    private String observedLearningStyle; // inferred from behavior
    private String preferredLanguage;
    private String favoriteExampleDomain;
    private Double reasoningScore;
    private Double confidenceTrend;
    private Double learningVelocity;
    private Double memoryRetentionScore;

    public LearningMemory() {}

    public LearningMemory(Long studentId, String learningStyle, String observedLearningStyle,
                           String preferredLanguage, String favoriteExampleDomain, Double reasoningScore,
                           Double confidenceTrend, Double learningVelocity, Double memoryRetentionScore) {
        this.studentId = studentId;
        this.learningStyle = learningStyle;
        this.observedLearningStyle = observedLearningStyle;
        this.preferredLanguage = preferredLanguage;
        this.favoriteExampleDomain = favoriteExampleDomain;
        this.reasoningScore = reasoningScore;
        this.confidenceTrend = confidenceTrend;
        this.learningVelocity = learningVelocity;
        this.memoryRetentionScore = memoryRetentionScore;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getLearningStyle() { return learningStyle; }
    public void setLearningStyle(String learningStyle) { this.learningStyle = learningStyle; }

    public String getObservedLearningStyle() { return observedLearningStyle; }
    public void setObservedLearningStyle(String observedLearningStyle) { this.observedLearningStyle = observedLearningStyle; }

    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }

    public String getFavoriteExampleDomain() { return favoriteExampleDomain; }
    public void setFavoriteExampleDomain(String favoriteExampleDomain) { this.favoriteExampleDomain = favoriteExampleDomain; }

    public Double getReasoningScore() { return reasoningScore; }
    public void setReasoningScore(Double reasoningScore) { this.reasoningScore = reasoningScore; }

    public Double getConfidenceTrend() { return confidenceTrend; }
    public void setConfidenceTrend(Double confidenceTrend) { this.confidenceTrend = confidenceTrend; }

    public Double getLearningVelocity() { return learningVelocity; }
    public void setLearningVelocity(Double learningVelocity) { this.learningVelocity = learningVelocity; }

    public Double getMemoryRetentionScore() { return memoryRetentionScore; }
    public void setMemoryRetentionScore(Double memoryRetentionScore) { this.memoryRetentionScore = memoryRetentionScore; }
}
