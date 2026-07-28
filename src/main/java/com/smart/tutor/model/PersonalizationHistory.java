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
@Table(name = "personalization_history")
public class PersonalizationHistory {

    private static final String LIST_DELIMITER = ";;";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "profile_id", nullable = false, unique = true)
    private String profileId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "learning_style", nullable = false)
    private String learningStyle;

    @Column(name = "preferred_pace", nullable = false)
    private String preferredPace;

    @Column(name = "preferred_session_duration_minutes", nullable = false)
    private int preferredSessionDurationMinutes;

    @Column(name = "preferred_difficulty", nullable = false)
    private String preferredDifficulty;

    @Column(name = "preferred_explanation_style", nullable = false)
    private String preferredExplanationStyle;

    @Column(name = "preferred_example_type", nullable = false)
    private String preferredExampleType;

    @Column(name = "preferred_revision_frequency", nullable = false)
    private String preferredRevisionFrequency;

    @Column(name = "preferred_assessment_style", nullable = false)
    private String preferredAssessmentStyle;

    @Column(name = "preferred_interaction_style", nullable = false)
    private String preferredInteractionStyle;

    @Column(name = "motivation_pattern", nullable = false)
    private String motivationPattern;

    @Column(name = "confidence_value", nullable = false)
    private double confidenceValue;

    @Column(name = "confidence_band", nullable = false)
    private String confidenceBand;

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

    public PersonalizationHistory() {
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

    public String getLearningStyle() {
        return learningStyle;
    }

    public void setLearningStyle(String learningStyle) {
        this.learningStyle = learningStyle;
    }

    public String getPreferredPace() {
        return preferredPace;
    }

    public void setPreferredPace(String preferredPace) {
        this.preferredPace = preferredPace;
    }

    public int getPreferredSessionDurationMinutes() {
        return preferredSessionDurationMinutes;
    }

    public void setPreferredSessionDurationMinutes(int preferredSessionDurationMinutes) {
        this.preferredSessionDurationMinutes = preferredSessionDurationMinutes;
    }

    public String getPreferredDifficulty() {
        return preferredDifficulty;
    }

    public void setPreferredDifficulty(String preferredDifficulty) {
        this.preferredDifficulty = preferredDifficulty;
    }

    public String getPreferredExplanationStyle() {
        return preferredExplanationStyle;
    }

    public void setPreferredExplanationStyle(String preferredExplanationStyle) {
        this.preferredExplanationStyle = preferredExplanationStyle;
    }

    public String getPreferredExampleType() {
        return preferredExampleType;
    }

    public void setPreferredExampleType(String preferredExampleType) {
        this.preferredExampleType = preferredExampleType;
    }

    public String getPreferredRevisionFrequency() {
        return preferredRevisionFrequency;
    }

    public void setPreferredRevisionFrequency(String preferredRevisionFrequency) {
        this.preferredRevisionFrequency = preferredRevisionFrequency;
    }

    public String getPreferredAssessmentStyle() {
        return preferredAssessmentStyle;
    }

    public void setPreferredAssessmentStyle(String preferredAssessmentStyle) {
        this.preferredAssessmentStyle = preferredAssessmentStyle;
    }

    public String getPreferredInteractionStyle() {
        return preferredInteractionStyle;
    }

    public void setPreferredInteractionStyle(String preferredInteractionStyle) {
        this.preferredInteractionStyle = preferredInteractionStyle;
    }

    public String getMotivationPattern() {
        return motivationPattern;
    }

    public void setMotivationPattern(String motivationPattern) {
        this.motivationPattern = motivationPattern;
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