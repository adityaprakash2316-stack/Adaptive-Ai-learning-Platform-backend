package com.smart.tutor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Planning Audit (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Durable audit row for one {@code PlanningBlueprint}, written by {@code
 * PlanningAuditService#record} and read back by {@code GET /api/v1/planning/audit}. Distinct
 * from {@link PlanningHistory}: history is "what was planned", audit is "how many findings and
 * how many of them were warnings" -- the compliance/traceability trail rather than the teaching
 * content trail. Mirrors {@code StrategyAudit}'s column shape.
 */
@Entity
@Table(name = "planning_audit")
public class PlanningAudit {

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

    @Column(name = "finding_count", nullable = false)
    private int findingCount;

    @Column(name = "warning_finding_count", nullable = false)
    private int warningFindingCount;

    @Column(name = "reliable", nullable = false)
    private boolean reliable;

    @Column(name = "confidence_overall", nullable = false)
    private double confidenceOverall;

    @Column(name = "sequence_completeness", nullable = false)
    private double sequenceCompleteness;

    @Column(name = "stage_count", nullable = false)
    private int stageCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public PlanningAudit() {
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

    public int getFindingCount() {
        return findingCount;
    }

    public void setFindingCount(int findingCount) {
        this.findingCount = findingCount;
    }

    public int getWarningFindingCount() {
        return warningFindingCount;
    }

    public void setWarningFindingCount(int warningFindingCount) {
        this.warningFindingCount = warningFindingCount;
    }

    public boolean isReliable() {
        return reliable;
    }

    public void setReliable(boolean reliable) {
        this.reliable = reliable;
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

    public int getStageCount() {
        return stageCount;
    }

    public void setStageCount(int stageCount) {
        this.stageCount = stageCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
