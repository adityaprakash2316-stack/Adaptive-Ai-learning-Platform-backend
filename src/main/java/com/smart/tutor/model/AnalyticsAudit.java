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
 * Analytics Audit (Chapter 11A -- Learning Analytics Engine).
 *
 * <p>Unlike {@code AdaptationAudit} (one aggregate row per {@code tutorSessionId}, since
 * adaptation naturally scopes to a session), analytics has no per-session unit of work -- it
 * reads across a student's entire history each time it runs. So this audits the generation event
 * itself: how many rows of each history type were read to produce a given {@code analyticsId}.
 * This is what lets a reviewer later confirm analytics only ever touched the six read-only inputs
 * the brief allows (Tutor/Interaction/Feedback/Adaptation/Diagnosis/Behavior), not what it wrote --
 * because it never writes to those tables.
 */
@Entity
@Table(name = "analytics_audit")
public class AnalyticsAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "analytics_id", nullable = false, unique = true)
    private String analyticsId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "tutor_session_count", nullable = false)
    private int tutorSessionCount;

    @Column(name = "interaction_count", nullable = false)
    private int interactionCount;

    @Column(name = "feedback_count", nullable = false)
    private int feedbackCount;

    @Column(name = "adaptation_count", nullable = false)
    private int adaptationCount;

    @Column(name = "diagnosis_count", nullable = false)
    private int diagnosisCount;

    @Column(name = "behavior_count", nullable = false)
    private int behaviorCount;

    @Column(name = "insight_count", nullable = false)
    private int insightCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public AnalyticsAudit() {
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

    public String getAnalyticsId() {
        return analyticsId;
    }

    public void setAnalyticsId(String analyticsId) {
        this.analyticsId = analyticsId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public int getTutorSessionCount() {
        return tutorSessionCount;
    }

    public void setTutorSessionCount(int tutorSessionCount) {
        this.tutorSessionCount = tutorSessionCount;
    }

    public int getInteractionCount() {
        return interactionCount;
    }

    public void setInteractionCount(int interactionCount) {
        this.interactionCount = interactionCount;
    }

    public int getFeedbackCount() {
        return feedbackCount;
    }

    public void setFeedbackCount(int feedbackCount) {
        this.feedbackCount = feedbackCount;
    }

    public int getAdaptationCount() {
        return adaptationCount;
    }

    public void setAdaptationCount(int adaptationCount) {
        this.adaptationCount = adaptationCount;
    }

    public int getDiagnosisCount() {
        return diagnosisCount;
    }

    public void setDiagnosisCount(int diagnosisCount) {
        this.diagnosisCount = diagnosisCount;
    }

    public int getBehaviorCount() {
        return behaviorCount;
    }

    public void setBehaviorCount(int behaviorCount) {
        this.behaviorCount = behaviorCount;
    }

    public int getInsightCount() {
        return insightCount;
    }

    public void setInsightCount(int insightCount) {
        this.insightCount = insightCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
