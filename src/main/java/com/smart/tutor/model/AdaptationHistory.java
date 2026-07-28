package com.smart.tutor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "adaptation_history")
public class AdaptationHistory {

    private static final String LIST_DELIMITER = ";;";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "adaptation_id", nullable = false, unique = true)
    private String adaptationId;

    @Column(name = "tutor_session_id", nullable = false)
    private String tutorSessionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "adaptation_state", nullable = false)
    private String adaptationState;

    @Column(name = "overall_session_performance", nullable = false)
    private double overallSessionPerformance;

    @Lob
    @Column(name = "strengths_summary", columnDefinition = "LONGTEXT")
    private String strengthsSummary;

    @Lob
    @Column(name = "improvement_areas_summary", columnDefinition = "LONGTEXT")
    private String improvementAreasSummary;

    @Column(name = "motivation_score_after")
    private Double motivationScoreAfter;

    @Column(name = "persistence_score_after")
    private Double persistenceScoreAfter;

    @Column(name = "behavior_id")
    private Long behaviorId;

    @Column(name = "feature_store_id")
    private Long featureStoreId;

    @Lob
    @Column(name = "adaptation_headline", columnDefinition = "LONGTEXT")
    private String adaptationHeadline;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public AdaptationHistory() {
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void setStrengths(java.util.List<String> strengths) {
        this.strengthsSummary =
                strengths == null || strengths.isEmpty()
                        ? ""
                        : String.join(LIST_DELIMITER, strengths);
    }

    public java.util.List<String> getStrengths() {
        return splitOrEmpty(strengthsSummary);
    }

    public void setImprovementAreas(java.util.List<String> improvementAreas) {
        this.improvementAreasSummary =
                improvementAreas == null || improvementAreas.isEmpty()
                        ? ""
                        : String.join(LIST_DELIMITER, improvementAreas);
    }

    public java.util.List<String> getImprovementAreas() {
        return splitOrEmpty(improvementAreasSummary);
    }

    private static java.util.List<String> splitOrEmpty(String joined) {
        if (joined == null || joined.isBlank()) {
            return java.util.List.of();
        }
        return java.util.List.of(joined.split(LIST_DELIMITER));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAdaptationId() {
        return adaptationId;
    }

    public void setAdaptationId(String adaptationId) {
        this.adaptationId = adaptationId;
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

    public String getAdaptationState() {
        return adaptationState;
    }

    public void setAdaptationState(String adaptationState) {
        this.adaptationState = adaptationState;
    }

    public double getOverallSessionPerformance() {
        return overallSessionPerformance;
    }

    public void setOverallSessionPerformance(double overallSessionPerformance) {
        this.overallSessionPerformance = overallSessionPerformance;
    }

    public String getStrengthsSummary() {
        return strengthsSummary;
    }

    public void setStrengthsSummary(String strengthsSummary) {
        this.strengthsSummary = strengthsSummary;
    }

    public String getImprovementAreasSummary() {
        return improvementAreasSummary;
    }

    public void setImprovementAreasSummary(String improvementAreasSummary) {
        this.improvementAreasSummary = improvementAreasSummary;
    }

    public Double getMotivationScoreAfter() {
        return motivationScoreAfter;
    }

    public void setMotivationScoreAfter(Double motivationScoreAfter) {
        this.motivationScoreAfter = motivationScoreAfter;
    }

    public Double getPersistenceScoreAfter() {
        return persistenceScoreAfter;
    }

    public void setPersistenceScoreAfter(Double persistenceScoreAfter) {
        this.persistenceScoreAfter = persistenceScoreAfter;
    }

    public Long getBehaviorId() {
        return behaviorId;
    }

    public void setBehaviorId(Long behaviorId) {
        this.behaviorId = behaviorId;
    }

    public Long getFeatureStoreId() {
        return featureStoreId;
    }

    public void setFeatureStoreId(Long featureStoreId) {
        this.featureStoreId = featureStoreId;
    }

    public String getAdaptationHeadline() {
        return adaptationHeadline;
    }

    public void setAdaptationHeadline(String adaptationHeadline) {
        this.adaptationHeadline = adaptationHeadline;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}