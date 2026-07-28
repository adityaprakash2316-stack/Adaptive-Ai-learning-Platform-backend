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
@Table(name = "analytics_history")
public class AnalyticsHistory {

    private static final String LIST_DELIMITER = ";;";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "analytics_id", nullable = false, unique = true)
    private String analyticsId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Lob
    @Column(name = "headline", columnDefinition = "LONGTEXT")
    private String headline;

    @Lob
    @Column(name = "highlights_summary", columnDefinition = "LONGTEXT")
    private String highlightsSummary;

    @Column(name = "learning_velocity_value", nullable = false)
    private double learningVelocityValue;

    @Column(name = "learning_velocity_band", nullable = false)
    private String learningVelocityBand;

    @Column(name = "mastery_score", nullable = false)
    private double masteryScore;

    @Column(name = "mastery_band", nullable = false)
    private String masteryBand;

    @Column(name = "engagement_score", nullable = false)
    private double engagementScore;

    @Column(name = "engagement_band", nullable = false)
    private String engagementBand;

    @Column(name = "accuracy_score", nullable = false)
    private double accuracyScore;

    @Column(name = "accuracy_band", nullable = false)
    private String accuracyBand;

    @Column(name = "insight_count", nullable = false)
    private int insightCount;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public AnalyticsHistory() {
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void setHighlights(java.util.List<String> highlights) {
        this.highlightsSummary =
                highlights == null || highlights.isEmpty()
                        ? ""
                        : String.join(LIST_DELIMITER, highlights);
    }

    public java.util.List<String> getHighlights() {
        return splitOrEmpty(highlightsSummary);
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

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getHighlightsSummary() {
        return highlightsSummary;
    }

    public void setHighlightsSummary(String highlightsSummary) {
        this.highlightsSummary = highlightsSummary;
    }

    public double getLearningVelocityValue() {
        return learningVelocityValue;
    }

    public void setLearningVelocityValue(double learningVelocityValue) {
        this.learningVelocityValue = learningVelocityValue;
    }

    public String getLearningVelocityBand() {
        return learningVelocityBand;
    }

    public void setLearningVelocityBand(String learningVelocityBand) {
        this.learningVelocityBand = learningVelocityBand;
    }

    public double getMasteryScore() {
        return masteryScore;
    }

    public void setMasteryScore(double masteryScore) {
        this.masteryScore = masteryScore;
    }

    public String getMasteryBand() {
        return masteryBand;
    }

    public void setMasteryBand(String masteryBand) {
        this.masteryBand = masteryBand;
    }

    public double getEngagementScore() {
        return engagementScore;
    }

    public void setEngagementScore(double engagementScore) {
        this.engagementScore = engagementScore;
    }

    public String getEngagementBand() {
        return engagementBand;
    }

    public void setEngagementBand(String engagementBand) {
        this.engagementBand = engagementBand;
    }

    public double getAccuracyScore() {
        return accuracyScore;
    }

    public void setAccuracyScore(double accuracyScore) {
        this.accuracyScore = accuracyScore;
    }

    public String getAccuracyBand() {
        return accuracyBand;
    }

    public void setAccuracyBand(String accuracyBand) {
        this.accuracyBand = accuracyBand;
    }

    public int getInsightCount() {
        return insightCount;
    }

    public void setInsightCount(int insightCount) {
        this.insightCount = insightCount;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}