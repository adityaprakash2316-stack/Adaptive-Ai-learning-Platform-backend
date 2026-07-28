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
 * Execution Audit (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Durable audit row for one {@code ExecutionPlan}, written by {@code
 * ExecutionAuditService#record} (next batch) and read back by {@code GET
 * /api/v1/execution/audit}. Distinct from {@link ExecutionHistory}: history is "what plan was
 * generated", audit is "how many findings and how many of them were warnings" -- the
 * compliance/traceability trail rather than the plan-content trail. Mirrors {@code
 * PlanningAudit}'s column shape.
 */
@Entity
@Table(name = "execution_audit")
public class ExecutionAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "execution_plan_id", nullable = false, unique = true)
    private String executionPlanId;

    @Column(name = "blueprint_id", nullable = false)
    private String blueprintId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "finding_count", nullable = false)
    private int findingCount;

    @Column(name = "warning_finding_count", nullable = false)
    private int warningFindingCount;

    @Column(name = "valid", nullable = false)
    private boolean valid;

    @Column(name = "confidence_overall", nullable = false)
    private double confidenceOverall;

    @Column(name = "stage_coverage", nullable = false)
    private double stageCoverage;

    @Column(name = "step_count", nullable = false)
    private int stepCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ExecutionAudit() {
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

    public String getExecutionPlanId() {
        return executionPlanId;
    }

    public void setExecutionPlanId(String executionPlanId) {
        this.executionPlanId = executionPlanId;
    }

    public String getBlueprintId() {
        return blueprintId;
    }

    public void setBlueprintId(String blueprintId) {
        this.blueprintId = blueprintId;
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

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public double getConfidenceOverall() {
        return confidenceOverall;
    }

    public void setConfidenceOverall(double confidenceOverall) {
        this.confidenceOverall = confidenceOverall;
    }

    public double getStageCoverage() {
        return stageCoverage;
    }

    public void setStageCoverage(double stageCoverage) {
        this.stageCoverage = stageCoverage;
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
