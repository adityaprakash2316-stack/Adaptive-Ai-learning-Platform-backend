package com.smart.tutor.memory.dto;

import com.smart.tutor.memory.model.MemoryEventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class MemoryEntryRequest {

    @NotNull
    private Long studentId;

    private Long sessionId;

    private Long conceptId;

    @NotNull
    private MemoryEventType eventType;

    @NotBlank
    @Size(max = 1000)
    private String summary;

    public MemoryEntryRequest() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }

    public MemoryEventType getEventType() { return eventType; }
    public void setEventType(MemoryEventType eventType) { this.eventType = eventType; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
