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
 * Tutor Audit (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Durable audit row for one {@code TutorSession}, mirroring {@code ExecutionAudit}'s
 * traceability role: distinct from {@link TutorHistory} ("what happened to this session")
 * exactly the way {@code ExecutionAudit} is distinct from {@code ExecutionHistory} ("how many
 * lifecycle actions were applied and what did it end as"). The brief's CREATE PACKAGE list names
 * {@code TutorAudit} and {@code TutorAuditRepository} directly, but the service that writes this
 * row -- {@code TutorAuditService} -- is a forward dependency shipping in the next batch,
 * mirroring how {@code ExecutionAudit}/{@code ExecutionAuditRepository} javadoc themselves
 * reference {@code ExecutionAuditService} as a forward dependency in Chapter 9F's own Batch 1.
 */
@Entity
@Table(name = "tutor_audit")
public class TutorAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tutor_session_id", nullable = false, unique = true)
    private String tutorSessionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "action_count", nullable = false)
    private int actionCount;

    @Column(name = "final_status", nullable = false)
    private String finalStatus;

    @Column(name = "completion_percentage", nullable = false)
    private double completionPercentage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public TutorAudit() {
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

    public int getActionCount() {
        return actionCount;
    }

    public void setActionCount(int actionCount) {
        this.actionCount = actionCount;
    }

    public String getFinalStatus() {
        return finalStatus;
    }

    public void setFinalStatus(String finalStatus) {
        this.finalStatus = finalStatus;
    }

    public double getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(double completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
