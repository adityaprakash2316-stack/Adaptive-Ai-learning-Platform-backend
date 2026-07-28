package com.smart.tutor.educationalintelligence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "educational_intelligence_history")
public class EducationalIntelligenceHistory {

    private static final String LIST_DELIMITER = ";;";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "profile_id", nullable = false, unique = true)
    private String profileId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "educational_score_value", nullable = false)
    private double educationalScoreValue;

    @Column(name = "educational_score_band", nullable = false)
    private String educationalScoreBand;

    @Column(name = "learning_readiness", nullable = false)
    private String learningReadiness;

    @Column(name = "analytics_id", nullable = false)
    private String analyticsId;

    @Column(name = "personalization_id", nullable = false)
    private String personalizationId;

    @Column(name = "knowledge_gap_id", nullable = false)
    private String knowledgeGapId;

    @Column(name = "recommendation_id", nullable = false)
    private String recommendationId;

    @Column(name = "difficulty_id", nullable = false)
    private String difficultyId;

    @Column(name = "learning_path_id", nullable = false)
    private String learningPathId;

    @Column(name = "reflection_id", nullable = false)
    private String reflectionId;

    @Column(name = "confidence_completeness_ratio", nullable = false)
    private double confidenceCompletenessRatio;

    @Lob
    @Column(name = "headline", columnDefinition = "LONGTEXT")
    private String headline;

    @Lob
    @Column(name = "highlights_summary", columnDefinition = "LONGTEXT")
    private String highlightsSummary;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public EducationalIntelligenceHistory() {
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void setHighlights(List<String> highlights) {
        this.highlightsSummary = highlights == null || highlights.isEmpty()
                ? ""
                : String.join(LIST_DELIMITER, highlights);
    }

    public List<String> getHighlights() {
        return splitOrEmpty(highlightsSummary);
    }

    private static List<String> splitOrEmpty(String joined) {
        if (joined == null || joined.isBlank()) {
            return List.of();
        }
        return List.of(joined.split(LIST_DELIMITER));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProfileId() {
        return profileId;
    }

    public void setProfileId(String profileId) {
        this.profileId = profileId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public double getEducationalScoreValue() {
        return educationalScoreValue;
    }

    public void setEducationalScoreValue(double educationalScoreValue) {
        this.educationalScoreValue = educationalScoreValue;
    }

    public String getEducationalScoreBand() {
        return educationalScoreBand;
    }

    public void setEducationalScoreBand(String educationalScoreBand) {
        this.educationalScoreBand = educationalScoreBand;
    }

    public String getLearningReadiness() {
        return learningReadiness;
    }

    public void setLearningReadiness(String learningReadiness) {
        this.learningReadiness = learningReadiness;
    }

    public String getAnalyticsId() {
        return analyticsId;
    }

    public void setAnalyticsId(String analyticsId) {
        this.analyticsId = analyticsId;
    }

    public String getPersonalizationId() {
        return personalizationId;
    }

    public void setPersonalizationId(String personalizationId) {
        this.personalizationId = personalizationId;
    }

    public String getKnowledgeGapId() {
        return knowledgeGapId;
    }

    public void setKnowledgeGapId(String knowledgeGapId) {
        this.knowledgeGapId = knowledgeGapId;
    }

    public String getRecommendationId() {
        return recommendationId;
    }

    public void setRecommendationId(String recommendationId) {
        this.recommendationId = recommendationId;
    }

    public String getDifficultyId() {
        return difficultyId;
    }

    public void setDifficultyId(String difficultyId) {
        this.difficultyId = difficultyId;
    }

    public String getLearningPathId() {
        return learningPathId;
    }

    public void setLearningPathId(String learningPathId) {
        this.learningPathId = learningPathId;
    }

    public String getReflectionId() {
        return reflectionId;
    }

    public void setReflectionId(String reflectionId) {
        this.reflectionId = reflectionId;
    }

    public double getConfidenceCompletenessRatio() {
        return confidenceCompletenessRatio;
    }

    public void setConfidenceCompletenessRatio(double confidenceCompletenessRatio) {
        this.confidenceCompletenessRatio = confidenceCompletenessRatio;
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