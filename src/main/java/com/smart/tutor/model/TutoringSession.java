package com.smart.tutor.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tutoring_sessions")
public class TutoringSession {

    public enum Status {
        ACTIVE,       // student is being guided toward an answer
        VERIFYING,    // student answered correctly, now being cross-questioned
        MASTERED,     // verification passed -> TRUE_MASTERY
        SURFACE_ONLY, // verification revealed shallow understanding
        STILL_CONFUSED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "concept_id", nullable = false)
    private Long conceptId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ACTIVE;

    @Column(name = "hint_level", nullable = false)
    private Integer hintLevel = 0; // 0-3

    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount = 0;

    @Column(name = "verification_round", nullable = false)
    private Integer verificationRound = 0; // 0-2 (reasoning, transfer, misconception trap)

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public TutoringSession() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Integer getHintLevel() { return hintLevel; }
    public void setHintLevel(Integer hintLevel) { this.hintLevel = hintLevel; }

    public Integer getAttemptCount() { return attemptCount; }
    public void setAttemptCount(Integer attemptCount) { this.attemptCount = attemptCount; }

    public Integer getVerificationRound() { return verificationRound; }
    public void setVerificationRound(Integer verificationRound) { this.verificationRound = verificationRound; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
