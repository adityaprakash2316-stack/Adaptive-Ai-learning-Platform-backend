package com.smart.tutor.memory;

import com.smart.tutor.memory.dto.MemoryAnalyticsResponse;
import com.smart.tutor.memory.model.MemoryEventType;
import com.smart.tutor.memory.model.MemoryStatus;
import com.smart.tutor.memory.model.StudentMemoryEntry;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MemoryAnalyticsService {

    private final StudentMemoryRepository repository;
    private final MemoryImportanceScorer importanceScorer;

    public MemoryAnalyticsService(StudentMemoryRepository repository, MemoryImportanceScorer importanceScorer) {
        this.repository = repository;
        this.importanceScorer = importanceScorer;
    }

    public MemoryAnalyticsResponse analyze(Long studentId) {
        LocalDateTime now = LocalDateTime.now();

        long totalEntries = repository.countByStudentId(studentId);
        long activeEntries = repository.countByStudentIdAndStatus(studentId, MemoryStatus.ACTIVE);
        long archivedEntries = repository.countByStudentIdAndStatus(studentId, MemoryStatus.ARCHIVED);
        long consolidatedEntries = repository.countByStudentIdAndStatus(studentId, MemoryStatus.CONSOLIDATED);

        long entriesLast7Days = repository.countByStudentIdAndCreatedAtAfter(studentId, now.minusDays(7));
        long entriesLast30Days = repository.countByStudentIdAndCreatedAtAfter(studentId, now.minusDays(30));

        List<StudentMemoryRepository.EventTypeCount> counts = repository.countActiveByEventType(studentId);
        Map<MemoryEventType, Long> activeByEventType = new HashMap<>();
        for (StudentMemoryRepository.EventTypeCount count : counts) {
            activeByEventType.put(count.getEventType(), count.getEntryCount());
        }

        List<StudentMemoryEntry> activeEntriesList = repository
                .findByStudentIdAndStatusOrderByCreatedAtDesc(studentId, MemoryStatus.ACTIVE,
                        PageRequest.of(0, Math.max(1, (int) activeEntries)))
                .getContent();

        double averageActiveImportance = 0.0;
        if (activeEntries > 0) {
            double sum = 0.0;
            for (StudentMemoryEntry entry : activeEntriesList) {
                sum += importanceScorer.effectiveImportance(entry.getImportance(), entry.getCreatedAt(), now);
            }
            averageActiveImportance = sum / activeEntriesList.size();
        }

        LocalDateTime oldestEntryAt = repository.findFirstByStudentIdOrderByCreatedAtAsc(studentId)
                .map(StudentMemoryEntry::getCreatedAt).orElse(null);
        LocalDateTime newestEntryAt = repository.findFirstByStudentIdOrderByCreatedAtDesc(studentId)
                .map(StudentMemoryEntry::getCreatedAt).orElse(null);

        return new MemoryAnalyticsResponse(
                studentId, totalEntries, activeEntries, archivedEntries, consolidatedEntries,
                entriesLast7Days, entriesLast30Days, activeByEventType, averageActiveImportance,
                oldestEntryAt, newestEntryAt);
    }
}
