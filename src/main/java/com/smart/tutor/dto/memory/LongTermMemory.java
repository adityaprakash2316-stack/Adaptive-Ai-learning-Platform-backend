package com.smart.tutor.dto.memory;

/**
 * Long-Term Memory (Phase 2, Chapter 4 / Module 9 memory optimization).
 *
 * Permanent, slowly-changing facts about the student's overall study
 * pattern -- how much history exists and how often they show up. Does
 * NOT duplicate the per-concept detail that lives in KnowledgeMemory, or
 * the habit metrics that live in BehaviorMemory; this layer is purely
 * "how much history is there and how consistent is it".
 */
public class LongTermMemory {

    private Long studentId;
    private Integer totalSessions;
    private Integer totalPastAttempts;
    private Integer dailyStreak;
    private Integer totalStudyTimeMinutes;
    private Double studyFrequency; // sessions per day since first session
    private String studyPatternSummary;

    public LongTermMemory() {}

    public LongTermMemory(Long studentId, Integer totalSessions, Integer totalPastAttempts, Integer dailyStreak,
                           Integer totalStudyTimeMinutes, Double studyFrequency, String studyPatternSummary) {
        this.studentId = studentId;
        this.totalSessions = totalSessions;
        this.totalPastAttempts = totalPastAttempts;
        this.dailyStreak = dailyStreak;
        this.totalStudyTimeMinutes = totalStudyTimeMinutes;
        this.studyFrequency = studyFrequency;
        this.studyPatternSummary = studyPatternSummary;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Integer getTotalSessions() { return totalSessions; }
    public void setTotalSessions(Integer totalSessions) { this.totalSessions = totalSessions; }

    public Integer getTotalPastAttempts() { return totalPastAttempts; }
    public void setTotalPastAttempts(Integer totalPastAttempts) { this.totalPastAttempts = totalPastAttempts; }

    public Integer getDailyStreak() { return dailyStreak; }
    public void setDailyStreak(Integer dailyStreak) { this.dailyStreak = dailyStreak; }

    public Integer getTotalStudyTimeMinutes() { return totalStudyTimeMinutes; }
    public void setTotalStudyTimeMinutes(Integer totalStudyTimeMinutes) { this.totalStudyTimeMinutes = totalStudyTimeMinutes; }

    public Double getStudyFrequency() { return studyFrequency; }
    public void setStudyFrequency(Double studyFrequency) { this.studyFrequency = studyFrequency; }

    public String getStudyPatternSummary() { return studyPatternSummary; }
    public void setStudyPatternSummary(String studyPatternSummary) { this.studyPatternSummary = studyPatternSummary; }
}
