package com.smart.tutor.memory.dto;

import com.smart.tutor.memory.model.MemoryEventType;

import java.time.LocalDateTime;
import java.util.Map;

public class MemoryAnalyticsResponse {

    private Long studentId;

    private long totalEntries;
    private long activeEntries;
    private long archivedEntries;
    private long consolidatedEntries;

    private long entriesLast7Days;
    private long entriesLast30Days;

    private Map<MemoryEventType, Long> activeEntriesByEventType;
    private double averageActiveImportance;

    private LocalDateTime oldestEntryAt;
    private LocalDateTime newestEntryAt;

    public MemoryAnalyticsResponse() {}

    public MemoryAnalyticsResponse(Long studentId, long totalEntries, long activeEntries,
                                    long archivedEntries, long consolidatedEntries,
                                    long entriesLast7Days, long entriesLast30Days,
                                    Map<MemoryEventType, Long> activeEntriesByEventType,
                                    double averageActiveImportance,
                                    LocalDateTime oldestEntryAt, LocalDateTime newestEntryAt) {
        this.studentId = studentId;
        this.totalEntries = totalEntries;
        this.activeEntries = activeEntries;
        this.archivedEntries = archivedEntries;
        this.consolidatedEntries = consolidatedEntries;
        this.entriesLast7Days = entriesLast7Days;
        this.entriesLast30Days = entriesLast30Days;
        this.activeEntriesByEventType = activeEntriesByEventType;
        this.averageActiveImportance = averageActiveImportance;
        this.oldestEntryAt = oldestEntryAt;
        this.newestEntryAt = newestEntryAt;
    }

    public Long getStudentId() { return studentId; }
    public long getTotalEntries() { return totalEntries; }
    public long getActiveEntries() { return activeEntries; }
    public long getArchivedEntries() { return archivedEntries; }
    public long getConsolidatedEntries() { return consolidatedEntries; }
    public long getEntriesLast7Days() { return entriesLast7Days; }
    public long getEntriesLast30Days() { return entriesLast30Days; }
    public Map<MemoryEventType, Long> getActiveEntriesByEventType() { return activeEntriesByEventType; }
    public double getAverageActiveImportance() { return averageActiveImportance; }
    public LocalDateTime getOldestEntryAt() { return oldestEntryAt; }
    public LocalDateTime getNewestEntryAt() { return newestEntryAt; }
}

