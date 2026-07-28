package com.smart.tutor.difficulty;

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
@Table(name = "difficulty_history")
public class DifficultyHistory {

    private static final String LIST_DELIMITER = ";;";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "difficulty_id", nullable = false, unique = true)
    private String difficultyId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "recommended_difficulty", nullable = false)
    private String recommendedDifficulty;

    @Column(name = "challenge_score_value", nullable = false)
    private double challengeScoreValue;

    @Column(name = "challenge_score_band", nullable = false)
    private String challengeScoreBand;

    @Column(name = "confidence_value", nullable = false)
    private double confidenceValue;

    @Column(name = "confidence_band", nullable = false)
    private String confidenceBand;

    @Lob
    @Column(name = "explanation", columnDefinition = "LONGTEXT")
    private String explanation;

    @Lob
    @Column(name = "supporting_factors_summary", columnDefinition = "LONGTEXT")
    private String supportingFactorsSummary;

    @Lob
    @Column(name = "highlights_summary", columnDefinition = "LONGTEXT")
    private String highlightsSummary;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public DifficultyHistory() {
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void setSupportingFactors(List<String> supportingFactors) {
        this.supportingFactorsSummary = supportingFactors == null || supportingFactors.isEmpty()
                ? ""
                : String.join(LIST_DELIMITER, supportingFactors);
    }

    public List<String> getSupportingFactors() {
        return splitOrEmpty(supportingFactorsSummary);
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

    public String getDifficultyId() {
        return difficultyId;
    }

    public void setDifficultyId(String difficultyId) {
        this.difficultyId = difficultyId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getRecommendedDifficulty() {
        return recommendedDifficulty;
    }

    public void setRecommendedDifficulty(String recommendedDifficulty) {
        this.recommendedDifficulty = recommendedDifficulty;
    }

    public double getChallengeScoreValue() {
        return challengeScoreValue;
    }

    public void setChallengeScoreValue(double challengeScoreValue) {
        this.challengeScoreValue = challengeScoreValue;
    }

    public String getChallengeScoreBand() {
        return challengeScoreBand;
    }

    public void setChallengeScoreBand(String challengeScoreBand) {
        this.challengeScoreBand = challengeScoreBand;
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

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getSupportingFactorsSummary() {
        return supportingFactorsSummary;
    }

    public void setSupportingFactorsSummary(String supportingFactorsSummary) {
        this.supportingFactorsSummary = supportingFactorsSummary;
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