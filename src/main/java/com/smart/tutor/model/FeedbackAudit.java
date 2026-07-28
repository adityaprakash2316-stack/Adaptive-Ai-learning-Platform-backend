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
 * Feedback Audit (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Durable audit row for one tutor session's feedback track (one row per {@code
 * tutorSessionId}, written once feedback generation reaches the session's final feedback pass),
 * mirroring {@code InteractionAudit}'s traceability role from Chapter 10D: distinct from {@link
 * FeedbackHistory} ("what feedback was actually generated, generation by generation") exactly the
 * way {@code InteractionAudit} is distinct from {@code InteractionHistory} in Chapter 10D.
 *
 * <p><b>Wiring note:</b> the chapter brief's CREATE PACKAGE section names {@code FeedbackAudit}
 * and {@code FeedbackAuditRepository} directly, but the service that would write this row -- a
 * future {@code FeedbackAuditService} -- is a forward dependency not included in this batch,
 * mirroring how {@code InteractionAudit}/{@code InteractionAuditRepository} shipped in Chapter
 * 10D's own first batch without an {@code InteractionAuditService}. This entity and its
 * repository are otherwise complete and ready to be written to once that service lands.
 */
@Entity
@Table(name = "feedback_audit")
public class FeedbackAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tutor_session_id", nullable = false, unique = true)
    private String tutorSessionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "feedback_count", nullable = false)
    private int feedbackCount;

    @Column(name = "average_feedback_confidence", nullable = false)
    private double averageFeedbackConfidence;

    @Column(name = "achievement_recognition_count", nullable = false)
    private int achievementRecognitionCount;

    @Column(name = "improvement_flag_count", nullable = false)
    private int improvementFlagCount;

    @Column(name = "final_reflection_state", nullable = false)
    private String finalReflectionState;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public FeedbackAudit() {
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

    public int getFeedbackCount() {
        return feedbackCount;
    }

    public void setFeedbackCount(int feedbackCount) {
        this.feedbackCount = feedbackCount;
    }

    public double getAverageFeedbackConfidence() {
        return averageFeedbackConfidence;
    }

    public void setAverageFeedbackConfidence(double averageFeedbackConfidence) {
        this.averageFeedbackConfidence = averageFeedbackConfidence;
    }

    public int getAchievementRecognitionCount() {
        return achievementRecognitionCount;
    }

    public void setAchievementRecognitionCount(int achievementRecognitionCount) {
        this.achievementRecognitionCount = achievementRecognitionCount;
    }

    public int getImprovementFlagCount() {
        return improvementFlagCount;
    }

    public void setImprovementFlagCount(int improvementFlagCount) {
        this.improvementFlagCount = improvementFlagCount;
    }

    public String getFinalReflectionState() {
        return finalReflectionState;
    }

    public void setFinalReflectionState(String finalReflectionState) {
        this.finalReflectionState = finalReflectionState;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
