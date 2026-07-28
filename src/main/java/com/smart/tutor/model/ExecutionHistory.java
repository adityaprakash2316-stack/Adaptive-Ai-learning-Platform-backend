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
 * Execution History (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Durable row for one {@code ExecutionPlan}, written by {@code ExecutionHistoryService#record}
 * and read back by both {@code GET /api/v1/execution/history/{studentId}} and {@code
 * ExecutionStatistics}. Mirrors {@code PlanningHistory}'s column shape: a mutable JPA entity
 * with a no-arg constructor and setters, distinct from the immutable domain records ({@code
 * ExecutionPlan} etc.) in the {@code execution} package.
 *
 * <p>Carries two timestamps deliberately, mirroring {@code PlanningHistory}: {@link
 * #generatedAt}, the business timestamp copied from {@code ExecutionPlan#generatedAt()}, and
 * {@link #createdAt}, the row's own insertion timestamp, stamped once by {@link #onCreate()} and
 * never touched again.
 */
@Entity
@Table(name = "execution_history")
public class ExecutionHistory {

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

    @Column(name = "step_count", nullable = false)
    private int stepCount;

    @Column(name = "checkpoint_count", nullable = false)
    private int checkpointCount;

    @Column(name = "valid", nullable = false)
    private boolean valid;

    @Column(name = "confidence_overall", nullable = false)
    private double confidenceOverall;

    @Column(name = "stage_coverage", nullable = false)
    private double stageCoverage;

    @Column(name = "estimated_session_duration_minutes", nullable = false)
    private int estimatedSessionDurationMinutes;

    @Column(name = "headline", length = 1024)
    private String headline;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ExecutionHistory() {
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (generatedAt == null) {
            generatedAt = createdAt;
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

    public int getStepCount() {
        return stepCount;
    }

    public void setStepCount(int stepCount) {
        this.stepCount = stepCount;
    }

    public int getCheckpointCount() {
        return checkpointCount;
    }

    public void setCheckpointCount(int checkpointCount) {
        this.checkpointCount = checkpointCount;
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

    public int getEstimatedSessionDurationMinutes() {
        return estimatedSessionDurationMinutes;
    }

    public void setEstimatedSessionDurationMinutes(int estimatedSessionDurationMinutes) {
        this.estimatedSessionDurationMinutes = estimatedSessionDurationMinutes;
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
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
