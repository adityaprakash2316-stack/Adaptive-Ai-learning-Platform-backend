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
@Table(name = "insight_history")
public class InsightHistory {

    private static final String LIST_DELIMITER = ";;";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "insight_id", nullable = false, unique = true)
    private String insightId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Lob
    @Column(name = "headline", columnDefinition = "LONGTEXT")
    private String headline;

    @Column(name = "mastery_score", nullable = false)
    private double masteryScore;

    @Column(name = "engagement_score", nullable = false)
    private double engagementScore;

    @Column(name = "accuracy_score", nullable = false)
    private double accuracyScore;

    @Column(name = "weak_topic_count", nullable = false)
    private int weakTopicCount;

    @Column(name = "strong_topic_count", nullable = false)
    private int strongTopicCount;

    @Column(name = "actionable_insight_count", nullable = false)
    private int actionableInsightCount;

    @Lob
    @Column(name = "weak_topics_summary", columnDefinition = "LONGTEXT")
    private String weakTopicsSummary;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public InsightHistory() {}

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void setWeakTopics(List<String> weakTopics) {
        this.weakTopicsSummary = weakTopics == null || weakTopics.isEmpty()
                ? ""
                : String.join(LIST_DELIMITER, weakTopics);
    }

    public List<String> getWeakTopics() {
        return weakTopicsSummary == null || weakTopicsSummary.isBlank()
                ? List.of()
                : List.of(weakTopicsSummary.split(LIST_DELIMITER));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getInsightId() { return insightId; }
    public void setInsightId(String insightId) { this.insightId = insightId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }

    public double getMasteryScore() { return masteryScore; }
    public void setMasteryScore(double masteryScore) { this.masteryScore = masteryScore; }

    public double getEngagementScore() { return engagementScore; }
    public void setEngagementScore(double engagementScore) { this.engagementScore = engagementScore; }

    public double getAccuracyScore() { return accuracyScore; }
    public void setAccuracyScore(double accuracyScore) { this.accuracyScore = accuracyScore; }

    public int getWeakTopicCount() { return weakTopicCount; }
    public void setWeakTopicCount(int weakTopicCount) { this.weakTopicCount = weakTopicCount; }

    public int getStrongTopicCount() { return strongTopicCount; }
    public void setStrongTopicCount(int strongTopicCount) { this.strongTopicCount = strongTopicCount; }

    public int getActionableInsightCount() { return actionableInsightCount; }
    public void setActionableInsightCount(int actionableInsightCount) { this.actionableInsightCount = actionableInsightCount; }

    public String getWeakTopicsSummary() { return weakTopicsSummary; }
    public void setWeakTopicsSummary(String weakTopicsSummary) { this.weakTopicsSummary = weakTopicsSummary; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}