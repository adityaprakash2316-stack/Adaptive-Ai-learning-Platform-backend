package com.smart.tutor.memory;

import com.smart.tutor.event.MemoryConsolidatedEvent;
import com.smart.tutor.event.MemoryEventPublisher;
import com.smart.tutor.memory.dto.MemoryConsolidationResponse;
import com.smart.tutor.memory.model.MemoryStatus;
import com.smart.tutor.memory.model.StudentMemoryEntry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class MemoryConsolidationService {

    private final StudentMemoryRepository repository;
    private final MemoryImportanceScorer importanceScorer;
    private final MemoryEventPublisher eventPublisher;

    public MemoryConsolidationService(StudentMemoryRepository repository,
                                       MemoryImportanceScorer importanceScorer,
                                       MemoryEventPublisher eventPublisher) {
        this.repository = repository;
        this.importanceScorer = importanceScorer;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public MemoryConsolidationResponse consolidate(Long studentId) {
        LocalDateTime now = LocalDateTime.now();
        List<StudentMemoryRepository.ConsolidationGroup> groups = repository.findConsolidationGroups(studentId);

        int groupsConsolidated = 0;
        int entriesSuperseded = 0;
        List<StudentMemoryEntry> toSave = new ArrayList<>();

        for (StudentMemoryRepository.ConsolidationGroup group : groups) {
            List<StudentMemoryEntry> entries = repository
                    .findByStudentIdAndConceptIdAndEventTypeAndStatusOrderByCreatedAtDesc(
                            studentId, group.getConceptId(), group.getEventType(), MemoryStatus.ACTIVE);

            if (entries.size() <= 1) {
                continue;
            }

            StudentMemoryEntry survivor = entries.stream()
                    .max(Comparator
                            .<StudentMemoryEntry>comparingDouble(e -> importanceScorer.effectiveImportance(
                                    e.getImportance(), e.getCreatedAt(), now))
                            .thenComparing(StudentMemoryEntry::getCreatedAt))
                    .orElseThrow();

            for (StudentMemoryEntry entry : entries) {
                if (entry.getId().equals(survivor.getId())) {
                    continue;
                }
                entry.setStatus(MemoryStatus.CONSOLIDATED);
                entry.setConsolidatedIntoId(survivor.getId());
                toSave.add(entry);
                entriesSuperseded++;
            }
            groupsConsolidated++;
        }

        if (!toSave.isEmpty()) {
            repository.saveAll(toSave);
        }

        if (entriesSuperseded > 0) {
            eventPublisher.publishMemoryConsolidated(
                    new MemoryConsolidatedEvent(studentId, groupsConsolidated, entriesSuperseded, now));
        }

        return new MemoryConsolidationResponse(studentId, groupsConsolidated, entriesSuperseded);
    }
}

