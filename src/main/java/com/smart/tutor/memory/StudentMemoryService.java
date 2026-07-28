package com.smart.tutor.memory;

import com.smart.tutor.event.MemoryCreatedEvent;
import com.smart.tutor.event.MemoryEventPublisher;
import com.smart.tutor.memory.dto.MemoryEntryRequest;
import com.smart.tutor.memory.dto.MemoryEntryResponse;
import com.smart.tutor.memory.dto.StudentMemorySummaryResponse;
import com.smart.tutor.memory.model.MemoryEventType;
import com.smart.tutor.memory.model.MemoryStatus;
import com.smart.tutor.memory.model.StudentMemoryEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StudentMemoryService {

    private static final int WEAK_STRONG_AREA_LIMIT = 5;
    private static final int ACHIEVEMENT_LIMIT = 5;

    private final StudentMemoryRepository repository;
    private final MemoryImportanceScorer importanceScorer;
    private final MemoryEventPublisher eventPublisher;

    public StudentMemoryService(StudentMemoryRepository repository,
                                 MemoryImportanceScorer importanceScorer,
                                 MemoryEventPublisher eventPublisher) {
        this.repository = repository;
        this.importanceScorer = importanceScorer;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public MemoryEntryResponse record(MemoryEntryRequest request) {
        StudentMemoryEntry entry = new StudentMemoryEntry();
        entry.setStudentId(request.getStudentId());
        entry.setSessionId(request.getSessionId());
        entry.setConceptId(request.getConceptId());
        entry.setEventType(request.getEventType());
        entry.setSummary(request.getSummary());
        entry.setImportance(importanceScorer.baseImportance(request.getEventType()));
        entry.setStatus(MemoryStatus.ACTIVE);
        entry = repository.save(entry);

        eventPublisher.publishMemoryCreated(new MemoryCreatedEvent(
                entry.getId(), entry.getStudentId(), entry.getSessionId(), entry.getConceptId(),
                entry.getEventType(), entry.getImportance(), entry.getCreatedAt()));

        return MemoryEntryResponse.from(entry);
    }

    @Transactional
    public MemoryEntryResponse record(Long studentId, Long sessionId, Long conceptId,
                                       MemoryEventType eventType, String summary) {
        MemoryEntryRequest request = new MemoryEntryRequest();
        request.setStudentId(studentId);
        request.setSessionId(sessionId);
        request.setConceptId(conceptId);
        request.setEventType(eventType);
        request.setSummary(summary);
        return record(request);
    }

    public Page<MemoryEntryResponse> recentHistory(Long studentId, int page, int size) {
        return repository.findByStudentIdAndStatusOrderByCreatedAtDesc(studentId, MemoryStatus.ACTIVE, PageRequest.of(page, size))
                .map(MemoryEntryResponse::from);
    }

    public Page<MemoryEntryResponse> search(Long studentId, Long conceptId, String keyword, int page, int size) {
        String normalizedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return repository.search(studentId, conceptId, normalizedKeyword, PageRequest.of(page, size))
                .map(MemoryEntryResponse::from);
    }

    public Optional<StudentMemorySummaryResponse> resumeContext(Long studentId) {
        long lifetimeTotal = repository.countByStudentId(studentId);
        if (lifetimeTotal == 0) {
            return Optional.empty();
        }

        long activeTotal = repository.countByStudentIdAndStatus(studentId, MemoryStatus.ACTIVE);

        List<StudentMemoryEntry> recentTopics = repository.findByStudentIdAndEventTypeAndStatusOrderByCreatedAtDesc(
                studentId, MemoryEventType.TOPIC_TAUGHT, MemoryStatus.ACTIVE);
        String lastTopic = recentTopics.isEmpty() ? null : recentTopics.get(0).getSummary();

        List<String> weakAreas = repository
                .findByStudentIdAndEventTypeAndStatusOrderByCreatedAtDesc(
                        studentId, MemoryEventType.WEAK_AREA_IDENTIFIED, MemoryStatus.ACTIVE)
                .stream().map(StudentMemoryEntry::getSummary).distinct()
                .limit(WEAK_STRONG_AREA_LIMIT).collect(Collectors.toList());

        List<String> strongAreas = repository
                .findByStudentIdAndEventTypeAndStatusOrderByCreatedAtDesc(
                        studentId, MemoryEventType.STRONG_AREA_IDENTIFIED, MemoryStatus.ACTIVE)
                .stream().map(StudentMemoryEntry::getSummary).distinct()
                .limit(WEAK_STRONG_AREA_LIMIT).collect(Collectors.toList());

        List<String> achievements = repository
                .findByStudentIdAndEventTypeAndStatusOrderByCreatedAtDesc(
                        studentId, MemoryEventType.ACHIEVEMENT, MemoryStatus.ACTIVE)
                .stream().map(StudentMemoryEntry::getSummary)
                .limit(ACHIEVEMENT_LIMIT).collect(Collectors.toList());

        var mostRecent = repository.findByStudentIdAndStatusOrderByCreatedAtDesc(
                studentId, MemoryStatus.ACTIVE, PageRequest.of(0, 1));
        var lastActivityAt = mostRecent.isEmpty() ? null : mostRecent.getContent().get(0).getCreatedAt();

        return Optional.of(new StudentMemorySummaryResponse(
                studentId, lastTopic, lastActivityAt, weakAreas, strongAreas, achievements, activeTotal));
    }
}

