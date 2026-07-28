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
 * Tutor History (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Durable row for one ended {@code TutorSession}, written by {@code
 * TutorHistoryService#record} once a session reaches {@link
 * com.smart.tutor.adaptive.TutorStatus#COMPLETED} or {@link
 * com.smart.tutor.adaptive.TutorStatus#CANCELLED}, and read back by both {@code GET
 * /api/v1/tutor/history/{studentId}} and {@code TutorStatistics}. Mirrors {@code
 * ExecutionHistory}'s column shape: a mutable JPA entity with a no-arg constructor and setters,
 * distinct from the immutable domain records ({@code TutorSession}, {@code TutorState}, etc.) in
 * the {@code adaptive} package.
 *
 * <p>Carries three timestamps deliberately: {@link #startedAt}, copied from {@code
 * TutorSession#createdAt()} when the session was first created; {@link #endedAt}, the business
 * timestamp of the terminal transition; and {@link #createdAt}, this row's own insertion
 * timestamp, stamped once by {@link #onCreate()} and never touched again -- mirroring {@code
 * ExecutionHistory}'s {@code generatedAt}/{@code createdAt} split.
 */
@Entity
@Table(name = "tutor_history")
public class TutorHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tutor_session_id", nullable = false, unique = true)
    private String tutorSessionId;

    @Column(name = "execution_plan_id", nullable = false)
    private String executionPlanId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "final_status", nullable = false)
    private String finalStatus;

    @Column(name = "total_steps", nullable = false)
    private int totalSteps;

    @Column(name = "current_step_at_end", nullable = false)
    private int currentStepAtEnd;

    @Column(name = "completion_percentage", nullable = false)
    private double completionPercentage;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "ended_at", nullable = false)
    private LocalDateTime endedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public TutorHistory() {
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

    public String getTutorSessionId() {
        return tutorSessionId;
    }

    public void setTutorSessionId(String tutorSessionId) {
        this.tutorSessionId = tutorSessionId;
    }

    public String getExecutionPlanId() {
        return executionPlanId;
    }

    public void setExecutionPlanId(String executionPlanId) {
        this.executionPlanId = executionPlanId;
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

    public String getFinalStatus() {
        return finalStatus;
    }

    public void setFinalStatus(String finalStatus) {
        this.finalStatus = finalStatus;
    }

    public int getTotalSteps() {
        return totalSteps;
    }

    public void setTotalSteps(int totalSteps) {
        this.totalSteps = totalSteps;
    }

    public int getCurrentStepAtEnd() {
        return currentStepAtEnd;
    }

    public void setCurrentStepAtEnd(int currentStepAtEnd) {
        this.currentStepAtEnd = currentStepAtEnd;
    }

    public double getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(double completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(LocalDateTime endedAt) {
        this.endedAt = endedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
