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
import java.util.List;

@Entity
@Table(name = "reflection_history")
public class ReflectionHistory {

    private static final String LIST_DELIMITER = ";;";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reflection_id", nullable = false, unique = true)
    private String reflectionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "reflection_score_value", nullable = false)
    private double reflectionScoreValue;

    @Column(name = "reflection_score_band", nullable = false)
    private String reflectionScoreBand;

    @Column(name = "decision_quality_value", nullable = false)
    private double decisionQualityValue;

    @Column(name = "recommendation_effectiveness_value", nullable = false)
    private double recommendationEffectivenessValue;

    @Column(name = "difficulty_effectiveness_value", nullable = false)
    private double difficultyEffectivenessValue;

    @Column(name = "learning_path_effectiveness_value", nullable = false)
    private double learningPathEffectivenessValue;

    @Column(name = "goal_achievement_value", nullable = false)
    private double goalAchievementValue;

    @Column(name = "learning_effectiveness_value", nullable = false)
    private double learningEffectivenessValue;

    @Column(name = "confidence_value", nullable = false)
    private double confidenceValue;

    @Column(name = "confidence_band", nullable = false)
    private String confidenceBand;

    @Column(name = "strength_count", nullable = false)
    private int strengthCount;

    @Column(name = "weakness_count", nullable = false)
    private int weaknessCount;

    @Column(name = "improvement_opportunity_count", nullable = false)
    private int improvementOpportunityCount;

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

    public ReflectionHistory() {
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

    public String getReflectionId() {
        return reflectionId;
    }

    public void setReflectionId(String reflectionId) {
        this.reflectionId = reflectionId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public double getReflectionScoreValue() {
        return reflectionScoreValue;
    }

    public void setReflectionScoreValue(double reflectionScoreValue) {
        this.reflectionScoreValue = reflectionScoreValue;
    }

    public String getReflectionScoreBand() {
        return reflectionScoreBand;
    }

    public void setReflectionScoreBand(String reflectionScoreBand) {
        this.reflectionScoreBand = reflectionScoreBand;
    }

    public double getDecisionQualityValue() {
        return decisionQualityValue;
    }

    public void setDecisionQualityValue(double decisionQualityValue) {
        this.decisionQualityValue = decisionQualityValue;
    }

    public double getRecommendationEffectivenessValue() {
        return recommendationEffectivenessValue;
    }

    public void setRecommendationEffectivenessValue(double recommendationEffectivenessValue) {
        this.recommendationEffectivenessValue = recommendationEffectivenessValue;
    }

    public double getDifficultyEffectivenessValue() {
        return difficultyEffectivenessValue;
    }

    public void setDifficultyEffectivenessValue(double difficultyEffectivenessValue) {
        this.difficultyEffectivenessValue = difficultyEffectivenessValue;
    }

    public double getLearningPathEffectivenessValue() {
        return learningPathEffectivenessValue;
    }

    public void setLearningPathEffectivenessValue(double learningPathEffectivenessValue) {
        this.learningPathEffectivenessValue = learningPathEffectivenessValue;
    }

    public double getGoalAchievementValue() {
        return goalAchievementValue;
    }

    public void setGoalAchievementValue(double goalAchievementValue) {
        this.goalAchievementValue = goalAchievementValue;
    }

    public double getLearningEffectivenessValue() {
        return learningEffectivenessValue;
    }

    public void setLearningEffectivenessValue(double learningEffectivenessValue) {
        this.learningEffectivenessValue = learningEffectivenessValue;
    }

    public double getConfidenceValue() {
        return confidenceValue;
    }

    public void setConfidenceValue(double confidenceValue) {
        this.confidenceValue = confidenceValue;
    }

    public String getConfidenceBand() {
        return confidenceBand;
    }

    public void setConfidenceBand(String confidenceBand) {
        this.confidenceBand = confidenceBand;
    }

    public int getStrengthCount() {
        return strengthCount;
    }

    public void setStrengthCount(int strengthCount) {
        this.strengthCount = strengthCount;
    }

    public int getWeaknessCount() {
        return weaknessCount;
    }

    public void setWeaknessCount(int weaknessCount) {
        this.weaknessCount = weaknessCount;
    }

    public int getImprovementOpportunityCount() {
        return improvementOpportunityCount;
    }

    public void setImprovementOpportunityCount(int improvementOpportunityCount) {
        this.improvementOpportunityCount = improvementOpportunityCount;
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