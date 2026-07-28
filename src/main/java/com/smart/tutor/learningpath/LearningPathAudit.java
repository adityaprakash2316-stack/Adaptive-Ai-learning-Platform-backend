package com.smart.tutor.learningpath;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "learning_path_audit")
public class LearningPathAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "learning_path_id", nullable = false, unique = true)
    private String learningPathId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "analytics_mastery_band", nullable = false)
    private String analyticsMasteryBand;

    @Column(name = "gap_severity_band", nullable = false)
    private String gapSeverityBand;

    @Column(name = "recommendation_priority", nullable = false)
    private String recommendationPriority;

    @Column(name = "difficulty_level", nullable = false)
    private String difficultyLevel;

    @Column(name = "goal_count", nullable = false)
    private int goalCount;

    @Column(name = "milestone_count", nullable = false)
    private int milestoneCount;

    @Column(name = "step_count", nullable = false)
    private int stepCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public LearningPathAudit() {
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

    public String getLearningPathId() {
        return learningPathId;
    }

    public void setLearningPathId(String learningPathId) {
        this.learningPathId = learningPathId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getAnalyticsMasteryBand() {
        return analyticsMasteryBand;
    }

    public void setAnalyticsMasteryBand(String analyticsMasteryBand) {
        this.analyticsMasteryBand = analyticsMasteryBand;
    }

    public String getGapSeverityBand() {
        return gapSeverityBand;
    }

    public void setGapSeverityBand(String gapSeverityBand) {
        this.gapSeverityBand = gapSeverityBand;
    }

    public String getRecommendationPriority() {
        return recommendationPriority;
    }

    public void setRecommendationPriority(String recommendationPriority) {
        this.recommendationPriority = recommendationPriority;
    }

    public String getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(String difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public int getGoalCount() {
        return goalCount;
    }

    public void setGoalCount(int goalCount) {
        this.goalCount = goalCount;
    }

    public int getMilestoneCount() {
        return milestoneCount;
    }

    public void setMilestoneCount(int milestoneCount) {
        this.milestoneCount = milestoneCount;
    }

    public int getStepCount() {
        return stepCount;
    }

    public void setStepCount(int stepCount) {
        this.stepCount = stepCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
