package com.smart.tutor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Student Learning Profile / "Digital Twin" (Phase 2, Module 3).
 *
 * Deliberately NOT the same as {@link Student}: Student holds what the
 * student told the system about themselves (stated learning style,
 * preferred language, favorite example domain). This entity holds what
 * the system has *observed* from actual behavior, recomputed continuously
 * by StudentLearningProfileService as StudentBehavior rows accumulate.
 *
 * One row per student (unique studentId), upserted in place -- this is a
 * current-state snapshot, not a history log. History lives in
 * StudentBehavior; this is the rolled-up "who is this learner right now."
 */
@Entity
@Table(name = "student_learning_profiles", uniqueConstraints = @UniqueConstraint(columnNames = "student_id"))
public class StudentLearningProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false, unique = true)
    private Long studentId;

    @Column(name = "learning_style")
    private String learningStyle; // observed, e.g. DEEP_LEARNER / SURFACE_LEARNER / BALANCED

    @Column(name = "reasoning_score")
    private Double reasoningScore; // 0.0-1.0, from reasoning-length + confidence trend

    @Column(name = "memory_retention_score")
    private Double memoryRetentionScore; // 0.0-1.0, inverse of forgettingRate

    @Column(name = "confidence_trend")
    private Double confidenceTrend; // recent avg confidence minus earlier avg confidence

    @Column(name = "motivation_score")
    private Double motivationScore; // 0.0-1.0

    @Column(name = "persistence_score")
    private Double persistenceScore; // 0.0-1.0, fraction of sessions pushed through to MASTERED

    @Column(name = "average_hint_usage")
    private Double averageHintUsage;

    @Column(name = "average_attempts")
    private Double averageAttempts;

    @Column(name = "learning_velocity")
    private Double learningVelocity; // mastered concepts per session, roughly

    @Column(name = "study_frequency")
    private Double studyFrequency; // sessions per day since first session

    @Column(name = "favorite_example_type")
    private String favoriteExampleType;

    @Column(name = "strong_concepts_csv", length = 2000)
    private String strongConceptsCsv;

    @Column(name = "weak_concepts_csv", length = 2000)
    private String weakConceptsCsv;

    @Column(name = "mastery_trend")
    private Double masteryTrend; // recent avg mastery minus earlier avg mastery, from StudentBehavior snapshots

    @Column(name = "average_quiz_score")
    private Double averageQuizScore;

    @Column(name = "average_verification_score")
    private Double averageVerificationScore;

    @Column(name = "forgetting_rate")
    private Double forgettingRate; // 0.0-1.0, heuristic v1 -- see StudentLearningProfileService

    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated = LocalDateTime.now();

    public StudentLearningProfile() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getLearningStyle() { return learningStyle; }
    public void setLearningStyle(String learningStyle) { this.learningStyle = learningStyle; }

    public Double getReasoningScore() { return reasoningScore; }
    public void setReasoningScore(Double reasoningScore) { this.reasoningScore = reasoningScore; }

    public Double getMemoryRetentionScore() { return memoryRetentionScore; }
    public void setMemoryRetentionScore(Double memoryRetentionScore) { this.memoryRetentionScore = memoryRetentionScore; }

    public Double getConfidenceTrend() { return confidenceTrend; }
    public void setConfidenceTrend(Double confidenceTrend) { this.confidenceTrend = confidenceTrend; }

    public Double getMotivationScore() { return motivationScore; }
    public void setMotivationScore(Double motivationScore) { this.motivationScore = motivationScore; }

    public Double getPersistenceScore() { return persistenceScore; }
    public void setPersistenceScore(Double persistenceScore) { this.persistenceScore = persistenceScore; }

    public Double getAverageHintUsage() { return averageHintUsage; }
    public void setAverageHintUsage(Double averageHintUsage) { this.averageHintUsage = averageHintUsage; }

    public Double getAverageAttempts() { return averageAttempts; }
    public void setAverageAttempts(Double averageAttempts) { this.averageAttempts = averageAttempts; }

    public Double getLearningVelocity() { return learningVelocity; }
    public void setLearningVelocity(Double learningVelocity) { this.learningVelocity = learningVelocity; }

    public Double getStudyFrequency() { return studyFrequency; }
    public void setStudyFrequency(Double studyFrequency) { this.studyFrequency = studyFrequency; }

    public String getFavoriteExampleType() { return favoriteExampleType; }
    public void setFavoriteExampleType(String favoriteExampleType) { this.favoriteExampleType = favoriteExampleType; }

    public List<String> getStrongConcepts() { return fromCsv(strongConceptsCsv); }
    public void setStrongConcepts(List<String> strongConcepts) { this.strongConceptsCsv = toCsv(strongConcepts); }

    public List<String> getWeakConcepts() { return fromCsv(weakConceptsCsv); }
    public void setWeakConcepts(List<String> weakConcepts) { this.weakConceptsCsv = toCsv(weakConcepts); }

    public Double getMasteryTrend() { return masteryTrend; }
    public void setMasteryTrend(Double masteryTrend) { this.masteryTrend = masteryTrend; }

    public Double getAverageQuizScore() { return averageQuizScore; }
    public void setAverageQuizScore(Double averageQuizScore) { this.averageQuizScore = averageQuizScore; }

    public Double getAverageVerificationScore() { return averageVerificationScore; }
    public void setAverageVerificationScore(Double averageVerificationScore) { this.averageVerificationScore = averageVerificationScore; }

    public Double getForgettingRate() { return forgettingRate; }
    public void setForgettingRate(Double forgettingRate) { this.forgettingRate = forgettingRate; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    private static String toCsv(List<String> values) {
        return values == null || values.isEmpty() ? null : String.join(",", values);
    }

    private static List<String> fromCsv(String csv) {
        if (csv == null || csv.isBlank()) return new ArrayList<>();
        return new ArrayList<>(List.of(csv.split(",")));
    }
}
