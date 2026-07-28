package com.smart.tutor.memory.dto;

import com.smart.tutor.memory.model.MemoryEventType;
import com.smart.tutor.memory.model.MemoryStatus;
import com.smart.tutor.memory.model.StudentMemoryEntry;

import java.time.LocalDateTime;

public class MemoryEntryResponse {

    private Long id;
    private Long studentId;
    private Long sessionId;
    private Long conceptId;
    private MemoryEventType eventType;
    private String summary;
    private double importance;
    private MemoryStatus status;
    private Long consolidatedIntoId;
    private LocalDateTime createdAt;

    public MemoryEntryResponse() {}

    public static MemoryEntryResponse from(StudentMemoryEntry entity) {
        MemoryEntryResponse dto = new MemoryEntryResponse();
        dto.id = entity.getId();
        dto.studentId = entity.getStudentId();
        dto.sessionId = entity.getSessionId();
        dto.conceptId = entity.getConceptId();
        dto.eventType = entity.getEventType();
        dto.summary = entity.getSummary();
        dto.importance = entity.getImportance();
        dto.status = entity.getStatus();
        dto.consolidatedIntoId = entity.getConsolidatedIntoId();
        dto.createdAt = entity.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public Long getSessionId() { return sessionId; }
    public Long getConceptId() { return conceptId; }
    public MemoryEventType getEventType() { return eventType; }
    public String getSummary() { return summary; }
    public double getImportance() { return importance; }
    public MemoryStatus getStatus() { return status; }
    public Long getConsolidatedIntoId() { return consolidatedIntoId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
