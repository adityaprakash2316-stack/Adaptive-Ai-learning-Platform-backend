package com.smart.tutor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "recommendation_audit")
public class RecommendationAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recommendation_id", nullable = false, unique = true)
    private String recommendationId;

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

    @Column(name = "analytics_insight_count", nullable = false)
    private int analyticsInsightCount;

    @Column(name = "weak_concept_count", nullable = false)
    private int weakConceptCount;

    @Column(name = "strong_concept_count", nullable = false)
    private int strongConceptCount;

    @Column(name = "reason_count", nullable = false)
    private int reasonCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public RecommendationAudit() {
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

    public String getRecommendationId() {
        return recommendationId;
    }

    public void setRecommendationId(String recommendationId) {
        this.recommendationId = recommendationId;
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
