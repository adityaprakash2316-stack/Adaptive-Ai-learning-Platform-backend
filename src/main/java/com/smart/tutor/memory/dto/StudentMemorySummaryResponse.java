package com.smart.tutor.memory.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * The answer to "what should the AI remember about this student going into
 * the next session" -- built by {@code StudentMemoryService#resumeContext}
 * from the raw entry stream, not stored directly.
 */
public class StudentMemorySummaryResponse {

    private Long studentId;
    private String lastTopicTaught;
    private LocalDateTime lastActivityAt;
    private List<String> weakAreas;
    private List<String> strongAreas;
    private List<String> recentAchievements;
    private long totalMemoryEntries;

    public StudentMemorySummaryResponse() {}

    public StudentMemorySummaryResponse(
            Long studentId,
            String lastTopicTaught,
            LocalDateTime lastActivityAt,
            List<String> weakAreas,
            List<String> strongAreas,
            List<String> recentAchievements,
            long totalMemoryEntries) {
        this.studentId = studentId;
        this.lastTopicTaught = lastTopicTaught;
        this.lastActivityAt = lastActivityAt;
        this.weakAreas = weakAreas;
        this.strongAreas = strongAreas;
        this.recentAchievements = recentAchievements;
        this.totalMemoryEntries = totalMemoryEntries;
    }

    public Long getStudentId() { return studentId; }
    public String getLastTopicTaught() { return lastTopicTaught; }
    public LocalDateTime getLastActivityAt() { return lastActivityAt; }
    public List<String> getWeakAreas() { return weakAreas; }
    public List<String> getStrongAreas() { return strongAreas; }
    public List<String> getRecentAchievements() { return recentAchievements; }
    public long getTotalMemoryEntries() { return totalMemoryEntries; }
}
