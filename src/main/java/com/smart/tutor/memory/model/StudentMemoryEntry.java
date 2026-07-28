package com.smart.tutor.memory.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "student_memory_entries")
public class StudentMemoryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "concept_id")
    private Long conceptId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 32)
    private MemoryEventType eventType;

    @Column(nullable = false, length = 1000)
    private String summary;

    @Column(nullable = false)
    private double importance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private MemoryStatus status = MemoryStatus.ACTIVE;

    @Column(name = "consolidated_into_id")
    private Long consolidatedIntoId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public StudentMemoryEntry() {}

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public double getImportance() { return importance; }
    public void setImportance(double importance) { this.importance = importance; }

    public MemoryStatus getStatus() { return status; }
    public void setStatus(MemoryStatus status) { this.status = status; }

    public Long getConsolidatedIntoId() { return consolidatedIntoId; }
    public void setConsolidatedIntoId(Long consolidatedIntoId) { this.consolidatedIntoId = consolidatedIntoId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}

