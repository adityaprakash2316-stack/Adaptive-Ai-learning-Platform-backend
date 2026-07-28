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
 * Lesson Audit (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Durable audit row for one tutor session's lesson delivery track (one row per {@code
 * tutorSessionId}, written once lesson delivery reaches {@link
 * com.smart.tutor.lesson.LessonState.LessonPhase#COMPLETED}), mirroring {@code
 * ConversationAudit}'s traceability role from Chapter 10B: distinct from {@link LessonHistory}
 * ("what was actually delivered, lesson by lesson") exactly the way {@code ConversationAudit} is
 * distinct from {@code ConversationHistory} in Chapter 10B.
 *
 * <p><b>Wiring note:</b> the chapter brief's CREATE PACKAGE section names {@code LessonAudit} and
 * {@code LessonAuditRepository} directly, but the service that would write this row -- a future
 * {@code LessonAuditService} -- is a forward dependency not included in this batch, mirroring how
 * {@code ConversationAudit}/{@code ConversationAuditRepository} shipped in Chapter 10B's own
 * first batch without {@code ConversationAuditService}. This entity and its repository are
 * otherwise complete and ready to be written to once that service lands.
 */
@Entity
@Table(name = "lesson_audit")
public class LessonAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tutor_session_id", nullable = false, unique = true)
    private String tutorSessionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "delivery_count", nullable = false)
    private int deliveryCount;

    @Column(name = "final_lesson_type", nullable = false)
    private String finalLessonType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public LessonAudit() {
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

    public int getDeliveryCount() {
        return deliveryCount;
    }

    public void setDeliveryCount(int deliveryCount) {
        this.deliveryCount = deliveryCount;
    }

    public String getFinalLessonType() {
        return finalLessonType;
    }

    public void setFinalLessonType(String finalLessonType) {
        this.finalLessonType = finalLessonType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
