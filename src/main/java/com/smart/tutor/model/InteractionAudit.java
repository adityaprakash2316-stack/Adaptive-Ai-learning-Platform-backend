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
 * Interaction Audit (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Durable audit row for one tutor session's interaction track (one row per {@code
 * tutorSessionId}, written once interaction processing reaches {@code
 * InteractionState.InteractionPhase#COMPLETED}), mirroring {@code LessonAudit}'s traceability role
 * from Chapter 10C: distinct from {@link InteractionHistory} ("what was actually evaluated,
 * response by response") exactly the way {@code LessonAudit} is distinct from {@code
 * LessonHistory} in Chapter 10C.
 *
 * <p><b>Wiring note:</b> the chapter brief's CREATE PACKAGE section names {@code InteractionAudit}
 * and {@code InteractionAuditRepository} directly, but the service that would write this row -- a
 * future {@code InteractionAuditService} -- is a forward dependency not included in this batch,
 * mirroring how {@code LessonAudit}/{@code LessonAuditRepository} shipped in Chapter 10C's own
 * first batch without a {@code LessonAuditService}. This entity and its repository are otherwise
 * complete and ready to be written to once that service lands.
 */
@Entity
@Table(name = "interaction_audit")
public class InteractionAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tutor_session_id", nullable = false, unique = true)
    private String tutorSessionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "interaction_count", nullable = false)
    private int interactionCount;

    @Column(name = "average_interaction_score", nullable = false)
    private double averageInteractionScore;

    @Column(name = "correct_count", nullable = false)
    private int correctCount;

    @Column(name = "incorrect_count", nullable = false)
    private int incorrectCount;

    @Column(name = "partial_count", nullable = false)
    private int partialCount;

    @Column(name = "skipped_count", nullable = false)
    private int skippedCount;

    @Column(name = "final_correctness", nullable = false)
    private String finalCorrectness;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public InteractionAudit() {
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

    public int getInteractionCount() {
        return interactionCount;
    }

    public void setInteractionCount(int interactionCount) {
        this.interactionCount = interactionCount;
    }

    public double getAverageInteractionScore() {
        return averageInteractionScore;
    }

    public void setAverageInteractionScore(double averageInteractionScore) {
        this.averageInteractionScore = averageInteractionScore;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(int correctCount) {
        this.correctCount = correctCount;
    }

    public int getIncorrectCount() {
        return incorrectCount;
    }

    public void setIncorrectCount(int incorrectCount) {
        this.incorrectCount = incorrectCount;
    }

    public int getPartialCount() {
        return partialCount;
    }

    public void setPartialCount(int partialCount) {
        this.partialCount = partialCount;
    }

    public int getSkippedCount() {
        return skippedCount;
    }

    public void setSkippedCount(int skippedCount) {
        this.skippedCount = skippedCount;
    }

    public String getFinalCorrectness() {
        return finalCorrectness;
    }

    public void setFinalCorrectness(String finalCorrectness) {
        this.finalCorrectness = finalCorrectness;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
