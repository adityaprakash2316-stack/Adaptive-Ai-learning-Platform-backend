package com.smart.tutor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Conversation Audit (Chapter 10B -- Conversation Engine).
 *
 * <p>Durable audit row for one conversation (one row per {@code conversationId}, written once the
 * conversation reaches {@link com.smart.tutor.conversation.ConversationState.ConversationPhase
 * #COMPLETED}), mirroring {@code TutorAudit}'s traceability role from Chapter 10A: distinct from
 * {@link ConversationHistory} ("what was actually said, turn by turn") exactly the way {@code
 * TutorAudit} is distinct from {@code TutorHistory} ("how many lifecycle actions were applied and
 * what did it end as").
 *
 * <p><b>Wiring note:</b> the chapter brief's CREATE PACKAGE section names {@code ConversationAudit}
 * and {@code ConversationAuditRepository} directly, but the service that would write this row --
 * {@code ConversationAuditService} -- is a forward dependency not included in this batch, mirroring
 * how {@code TutorAudit}/{@code TutorAuditRepository} shipped in Chapter 10A's own first batch
 * without {@code TutorAuditService}, which followed in a later batch. This entity and its
 * repository are otherwise complete and ready to be written to once that service lands.
 */
@Entity
@Table(name = "conversation_audit")
public class ConversationAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "conversation_id", nullable = false, unique = true)
    private String conversationId;

    @Column(name = "tutor_session_id", nullable = false)
    private String tutorSessionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "turn_count", nullable = false)
    private int turnCount;

    @Column(name = "final_phase", nullable = false)
    private String finalPhase;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ConversationAudit() {
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getTutorSessionId() {
        return tutorSessionId;
    }

    public void setTutorSessionId(String tutorSessionId) {
        this.tutorSessionId = tutorSessionId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public int getTurnCount() {
        return turnCount;
    }

    public void setTurnCount(int turnCount) {
        this.turnCount = turnCount;
    }

    public String getFinalPhase() {
        return finalPhase;
    }

    public void setFinalPhase(String finalPhase) {
        this.finalPhase = finalPhase;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
