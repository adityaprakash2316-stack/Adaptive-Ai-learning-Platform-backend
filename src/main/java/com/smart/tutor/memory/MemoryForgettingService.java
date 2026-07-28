package com.smart.tutor.memory;

import com.smart.tutor.event.MemoryArchivedEvent;
import com.smart.tutor.event.MemoryEventPublisher;
import com.smart.tutor.memory.configuration.MemoryForgettingProperties;
import com.smart.tutor.memory.dto.MemoryArchivalResponse;
import com.smart.tutor.memory.model.MemoryStatus;
import com.smart.tutor.memory.model.StudentMemoryEntry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MemoryForgettingService {

    private final StudentMemoryRepository repository;
    private final MemoryImportanceScorer importanceScorer;
    private final MemoryForgettingProperties properties;
    private final MemoryEventPublisher eventPublisher;

    public MemoryForgettingService(StudentMemoryRepository repository,
                                    MemoryImportanceScorer importanceScorer,
                                    MemoryForgettingProperties properties,
                                    MemoryEventPublisher eventPublisher) {
        this.repository = repository;
        this.importanceScorer = importanceScorer;
        this.properties = properties;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public MemoryArchivalResponse forget(Long studentId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoff = now.minusDays(properties.getMinAgeDays());

        List<StudentMemoryEntry> candidates =
                repository.findByStudentIdAndStatusAndCreatedAtBefore(studentId, MemoryStatus.ACTIVE, cutoff);

        List<StudentMemoryEntry> toArchive = new ArrayList<>();
        for (StudentMemoryEntry entry : candidates) {
            double effectiveImportance = importanceScorer.effectiveImportance(
                    entry.getImportance(), entry.getCreatedAt(), now);
            if (effectiveImportance < properties.getImportanceThreshold()) {
                entry.setStatus(MemoryStatus.ARCHIVED);
                toArchive.add(entry);
            }
        }

        if (!toArchive.isEmpty()) {
            repository.saveAll(toArchive);
            eventPublisher.publishMemoryArchived(new MemoryArchivedEvent(studentId, toArchive.size(), now));
        }

        return new MemoryArchivalResponse(studentId, toArchive.size());
    }
}

