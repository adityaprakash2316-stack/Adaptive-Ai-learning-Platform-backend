package com.smart.tutor.dto;

import java.util.List;

/**
 * Long-term student memory, assembled fresh before every AI call so the
 * tutor "remembers" the student the way a real teacher would across
 * sessions -- without the LLM ever storing state itself.
 */
public class StudentMemoryContext {

    private Long studentId;
    private List<String> strongConcepts;
    private List<String> weakConcepts;
    private List<String> recentMisconceptions;
    private Double currentConceptMastery;
    private Integer totalPastAttempts;
    private Integer totalSessions;
    private String learningStyle;
    private String preferredLanguage;
    private String favoriteExampleDomain;
    private Double averageHintLevel;
    private Double averageAttemptsPerSession;
    private Integer dailyStreak;
    private Integer totalStudyTimeMinutes;

    // Phase 2, Module 4: digital-twin fields sourced from StudentLearningProfile.
    // "observedLearningStyle" is what the system has inferred from behavior;
    // "learningStyle" above stays the student's own stated preference.
    private String observedLearningStyle;
    private Double averageQuizScore;
    private Double averageVerificationScore;
    private Double reasoningScore;
    private Double confidenceTrend;
    private Double masteryTrend;
    private Double learningVelocity;
    private Double memoryRetentionScore;
    private Double motivationScore;
    private Double persistenceScore;
    private List<String> recentSuccesses;
    private String studyPatternSummary;

    public StudentMemoryContext() {}

    /** Renders the context as plain text to splice into a prompt. */
    public String toPromptSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Student memory:\n");
        sb.append("- Learning style: ").append(learningStyle != null ? learningStyle : "unknown").append("\n");
        sb.append("- Preferred language/examples: ")
          .append(preferredLanguage != null ? preferredLanguage : "none set")
          .append(favoriteExampleDomain != null ? (", likes examples from: " + favoriteExampleDomain) : "").append("\n");
        sb.append("- Current mastery of this concept: ")
          .append(currentConceptMastery != null ? String.format("%.2f", currentConceptMastery) : "0.00").append("\n");
        sb.append("- Strong concepts: ")
          .append(strongConcepts.isEmpty() ? "none yet" : String.join(", ", strongConcepts)).append("\n");
        sb.append("- Weak concepts: ")
          .append(weakConcepts.isEmpty() ? "none yet" : String.join(", ", weakConcepts)).append("\n");
        sb.append("- Recent misconceptions across past sessions: ")
          .append(recentMisconceptions.isEmpty() ? "none recorded" : String.join("; ", recentMisconceptions)).append("\n");
        sb.append("- Total past sessions: ").append(totalSessions).append(", total attempts: ").append(totalPastAttempts).append("\n");
        sb.append("- Average hint level needed: ").append(averageHintLevel != null ? String.format("%.1f", averageHintLevel) : "n/a")
          .append(", average attempts per session: ").append(averageAttemptsPerSession != null ? String.format("%.1f", averageAttemptsPerSession) : "n/a").append("\n");
        sb.append("- Daily learning streak: ").append(dailyStreak != null ? dailyStreak : 0).append(" days, ")
          .append("total study time so far: ").append(totalStudyTimeMinutes != null ? totalStudyTimeMinutes : 0).append(" minutes\n");
        if (observedLearningStyle != null) {
            sb.append("- Observed learning style (from behavior, not self-reported): ").append(observedLearningStyle).append("\n");
        }
        if (recentSuccesses != null && !recentSuccesses.isEmpty()) {
            sb.append("- Recent successes: ").append(String.join("; ", recentSuccesses)).append("\n");
        }
        if (studyPatternSummary != null) {
            sb.append("- Study pattern: ").append(studyPatternSummary).append("\n");
        }
        sb.append("Use this to personalize your tone, examples, and pacing. ")
          .append("If a listed misconception is relevant now, address it directly. ")
          .append("Prefer examples from the student's favorite domain and preferred language when natural.\n");
        return sb.toString();
    }

    /**
     * Phase 2, Module 9 (Memory Optimization): a shorter, priority-ordered
     * rendering of this same context for the actual per-turn prompt -- see
     * Chapter 4 s15 "Memory Prioritization" (current session > current
     * concept > weak concepts > recent mistakes > learning style > long-term
     * trends). toPromptSummary() above stays available and unchanged for any
     * caller that wants the full dump; PromptBuilderService now calls this
     * one instead so the LLM isn't re-reading the whole digital twin -- long-
     * term stats like total sessions/study time/streak -- on every single
     * turn. Same object, same fields; this just leaves the low-priority ones out.
     */
    public String toCompressedPromptSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Student memory:\n");
        sb.append("- Current concept mastery: ")
          .append(currentConceptMastery != null ? String.format("%.2f", currentConceptMastery) : "0.00").append("\n");
        if (weakConcepts != null && !weakConcepts.isEmpty()) {
            sb.append("- Weak concepts: ").append(String.join(", ", weakConcepts)).append("\n");
        }
        if (recentMisconceptions != null && !recentMisconceptions.isEmpty()) {
            sb.append("- Recent misconceptions: ").append(String.join("; ", recentMisconceptions)).append("\n");
        }
        String style = observedLearningStyle != null ? observedLearningStyle : learningStyle;
        if (style != null) {
            sb.append("- Learning style: ").append(style).append("\n");
        }
        if (preferredLanguage != null || favoriteExampleDomain != null) {
            sb.append("- Preferred examples: ")
              .append(preferredLanguage != null ? preferredLanguage : "")
              .append(favoriteExampleDomain != null ? (" / " + favoriteExampleDomain) : "").append("\n");
        }
        if (strongConcepts != null && !strongConcepts.isEmpty()) {
            sb.append("- Strong concepts: ").append(String.join(", ", strongConcepts)).append("\n");
        }
        sb.append("Use this to personalize your tone, examples, and pacing. ")
          .append("If a listed misconception is relevant now, address it directly. ")
          .append("Prefer examples from the student's favorite domain and preferred language when natural.\n");
        return sb.toString();
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public List<String> getStrongConcepts() { return strongConcepts; }
    public void setStrongConcepts(List<String> strongConcepts) { this.strongConcepts = strongConcepts; }

    public List<String> getWeakConcepts() { return weakConcepts; }
    public void setWeakConcepts(List<String> weakConcepts) { this.weakConcepts = weakConcepts; }

    public List<String> getRecentMisconceptions() { return recentMisconceptions; }
    public void setRecentMisconceptions(List<String> recentMisconceptions) { this.recentMisconceptions = recentMisconceptions; }

    public Double getCurrentConceptMastery() { return currentConceptMastery; }
    public void setCurrentConceptMastery(Double currentConceptMastery) { this.currentConceptMastery = currentConceptMastery; }

    public Integer getTotalPastAttempts() { return totalPastAttempts; }
    public void setTotalPastAttempts(Integer totalPastAttempts) { this.totalPastAttempts = totalPastAttempts; }

    public Integer getTotalSessions() { return totalSessions; }
    public void setTotalSessions(Integer totalSessions) { this.totalSessions = totalSessions; }

    public String getLearningStyle() { return learningStyle; }
    public void setLearningStyle(String learningStyle) { this.learningStyle = learningStyle; }

    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }

    public String getFavoriteExampleDomain() { return favoriteExampleDomain; }
    public void setFavoriteExampleDomain(String favoriteExampleDomain) { this.favoriteExampleDomain = favoriteExampleDomain; }

    public Double getAverageHintLevel() { return averageHintLevel; }
    public void setAverageHintLevel(Double averageHintLevel) { this.averageHintLevel = averageHintLevel; }

    public Double getAverageAttemptsPerSession() { return averageAttemptsPerSession; }
    public void setAverageAttemptsPerSession(Double averageAttemptsPerSession) { this.averageAttemptsPerSession = averageAttemptsPerSession; }

    public Integer getDailyStreak() { return dailyStreak; }
    public void setDailyStreak(Integer dailyStreak) { this.dailyStreak = dailyStreak; }

    public Integer getTotalStudyTimeMinutes() { return totalStudyTimeMinutes; }
    public void setTotalStudyTimeMinutes(Integer totalStudyTimeMinutes) { this.totalStudyTimeMinutes = totalStudyTimeMinutes; }

    public String getObservedLearningStyle() { return observedLearningStyle; }
    public void setObservedLearningStyle(String observedLearningStyle) { this.observedLearningStyle = observedLearningStyle; }

    public Double getAverageQuizScore() { return averageQuizScore; }
    public void setAverageQuizScore(Double averageQuizScore) { this.averageQuizScore = averageQuizScore; }

    public Double getAverageVerificationScore() { return averageVerificationScore; }
    public void setAverageVerificationScore(Double averageVerificationScore) { this.averageVerificationScore = averageVerificationScore; }

    public Double getReasoningScore() { return reasoningScore; }
    public void setReasoningScore(Double reasoningScore) { this.reasoningScore = reasoningScore; }

    public Double getConfidenceTrend() { return confidenceTrend; }
    public void setConfidenceTrend(Double confidenceTrend) { this.confidenceTrend = confidenceTrend; }

    public Double getMasteryTrend() { return masteryTrend; }
    public void setMasteryTrend(Double masteryTrend) { this.masteryTrend = masteryTrend; }

    public Double getLearningVelocity() { return learningVelocity; }
    public void setLearningVelocity(Double learningVelocity) { this.learningVelocity = learningVelocity; }

    public Double getMemoryRetentionScore() { return memoryRetentionScore; }
    public void setMemoryRetentionScore(Double memoryRetentionScore) { this.memoryRetentionScore = memoryRetentionScore; }

    public Double getMotivationScore() { return motivationScore; }
    public void setMotivationScore(Double motivationScore) { this.motivationScore = motivationScore; }

    public Double getPersistenceScore() { return persistenceScore; }
    public void setPersistenceScore(Double persistenceScore) { this.persistenceScore = persistenceScore; }

    public List<String> getRecentSuccesses() { return recentSuccesses; }
    public void setRecentSuccesses(List<String> recentSuccesses) { this.recentSuccesses = recentSuccesses; }

    public String getStudyPatternSummary() { return studyPatternSummary; }
    public void setStudyPatternSummary(String studyPatternSummary) { this.studyPatternSummary = studyPatternSummary; }
}
