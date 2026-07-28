package com.smart.tutor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Planning History (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Durable row for one {@code PlanningBlueprint}, written by {@code
 * PlanningHistoryService#record} and read back by both {@code
 * GET /api/v1/planning/history/{studentId}} and {@link
 * com.smart.tutor.planning.PlanningStatistics}. Mirrors {@code StrategyHistory}'s column shape:
 * a mutable JPA entity with a no-arg constructor and setters, distinct from the immutable
 * domain records ({@code PlanningBlueprint} etc.) in the {@code planning} package.
 *
 * <p>Carries two timestamps deliberately: {@link #plannedAt}, the business timestamp copied
 * from {@code PlanningBlueprint#createdAt()} (when the blueprint was assembled), and {@link
 * #createdAt}, the row's own insertion timestamp, stamped once by {@link #onCreate()} and never
 * touched again. {@code PlanningHistoryRepository}'s {@code OrderByCreatedAtDesc} queries order
 * by the latter -- insertion order -- which is what "recent history" means for an audit trail,
 * even on the rare occasion a caller supplies a backdated {@code plannedAt}.
 */
@Entity
@Table(name = "planning_history")
public class PlanningHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "blueprint_id", nullable = false, unique = true)
    private String blueprintId;

    @Column(name = "strategy_id", nullable = false)
    private String strategyId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "selected_strategy", nullable = false)
    private String selectedStrategy;

    @Column(name = "difficulty_progression", nullable = false)
    private String difficultyProgression;

    @Column(name = "stage_count", nullable = false)
    private int stageCount;

    @Column(name = "practice_position")
    private Integer practicePosition;

    @Column(name = "assessment_position")
    private Integer assessmentPosition;

    @Column(name = "revision_position")
    private Integer revisionPosition;

    @Column(name = "headline", length = 1024)
    private String headline;

    @Column(name = "confidence_overall", nullable = false)
    private double confidenceOverall;

    @Column(name = "sequence_completeness", nullable = false)
    private double sequenceCompleteness;

    @Column(name = "planned_at", nullable = false)
    private LocalDateTime plannedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public PlanningHistory() {
    }

    @jakarta.persistence.PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (plannedAt == null) {
            plannedAt = createdAt;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBlueprintId() {
        return blueprintId;
    }

    public void setBlueprintId(String blueprintId) {
        this.blueprintId = blueprintId;
    }

    public String getStrategyId() {
        return strategyId;
    }

    public void setStrategyId(String strategyId) {
        this.strategyId = strategyId;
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

    public String getSelectedStrategy() {
        return selectedStrategy;
    }

    public void setSelectedStrategy(String selectedStrategy) {
        this.selectedStrategy = selectedStrategy;
    }

    public String getDifficultyProgression() {
        return difficultyProgression;
    }

    public void setDifficultyProgression(String difficultyProgression) {
        this.difficultyProgression = difficultyProgression;
    }

    public int getStageCount() {
        return stageCount;
    }

    public void setStageCount(int stageCount) {
        this.stageCount = stageCount;
    }

    public Integer getPracticePosition() {
        return practicePosition;
    }

    public void setPracticePosition(Integer practicePosition) {
        this.practicePosition = practicePosition;
    }

    public Integer getAssessmentPosition() {
        return assessmentPosition;
    }

    public void setAssessmentPosition(Integer assessmentPosition) {
        this.assessmentPosition = assessmentPosition;
    }

    public Integer getRevisionPosition() {
        return revisionPosition;
    }

    public void setRevisionPosition(Integer revisionPosition) {
        this.revisionPosition = revisionPosition;
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public double getConfidenceOverall() {
        return confidenceOverall;
    }

    public void setConfidenceOverall(double confidenceOverall) {
        this.confidenceOverall = confidenceOverall;
    }

    public double getSequenceCompleteness() {
        return sequenceCompleteness;
    }

    public void setSequenceCompleteness(double sequenceCompleteness) {
        this.sequenceCompleteness = sequenceCompleteness;
    }

    public LocalDateTime getPlannedAt() {
        return plannedAt;
    }

    public void setPlannedAt(LocalDateTime plannedAt) {
        this.plannedAt = plannedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
