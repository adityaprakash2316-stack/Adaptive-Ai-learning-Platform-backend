package com.smart.tutor.knowledgegap;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "knowledge_gap_audit")
public class KnowledgeGapAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gap_id", nullable = false, unique = true)
    private String gapId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "interaction_count", nullable = false)
    private int interactionCount;

    @Column(name = "feedback_count", nullable = false)
    private int feedbackCount;

    @Column(name = "adaptation_count", nullable = false)
    private int adaptationCount;

    @Column(name = "tutor_session_count", nullable = false)
    private int tutorSessionCount;

    @Column(name = "analytics_insight_count", nullable = false)
    private int analyticsInsightCount;

    @Column(name = "weak_concept_count", nullable = false)
    private int weakConceptCount;

    @Column(name = "strong_concept_count", nullable = false)
    private int strongConceptCount;

    @Column(name = "dependency_finding_count", nullable = false)
    private int dependencyFindingCount;

    @Column(name = "reason_count", nullable = false)
    private int reasonCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public KnowledgeGapAudit() {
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

    public String getGapId() {
        return gapId;
    }

    public void setGapId(String gapId) {
        this.gapId = gapId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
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

    public int getTutorSessionCount() {
        return tutorSessionCount;
    }

    public void setTutorSessionCount(int tutorSessionCount) {
        this.tutorSessionCount = tutorSessionCount;
    }

    public int getAnalyticsInsightCount() {
        return analyticsInsightCount;
    }

    public void setAnalyticsInsightCount(int analyticsInsightCount) {
        this.analyticsInsightCount = analyticsInsightCount;
    }

    public int getWeakConceptCount() {
        return weakConceptCount;
    }

    public void setWeakConceptCount(int weakConceptCount) {
        this.weakConceptCount = weakConceptCount;
    }

    public int getStrongConceptCount() {
        return strongConceptCount;
    }

    public void setStrongConceptCount(int strongConceptCount) {
        this.strongConceptCount = strongConceptCount;
    }

    public int getDependencyFindingCount() {
        return dependencyFindingCount;
    }

    public void setDependencyFindingCount(int dependencyFindingCount) {
        this.dependencyFindingCount = dependencyFindingCount;
    }

    public int getReasonCount() {
        return reasonCount;
    }

    public void setReasonCount(int reasonCount) {
        this.reasonCount = reasonCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
