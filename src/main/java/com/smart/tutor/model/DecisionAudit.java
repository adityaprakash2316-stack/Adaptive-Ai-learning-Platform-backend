package com.smart.tutor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "decision_audit")
public class DecisionAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "decision_id", nullable = false, unique = true)
    private String decisionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "rules_satisfied", nullable = false)
    private int rulesSatisfied;

    @Column(name = "rules_failed", nullable = false)
    private int rulesFailed;

    @Column(name = "alternatives_considered", nullable = false)
    private int alternativesConsidered;

    @Column(name = "used_ai_narrative", nullable = false)
    private boolean usedAiNarrative;

    @Column(name = "context_completeness", nullable = false)
    private double contextCompleteness;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public DecisionAudit() {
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

    public String getDecisionId() {
        return decisionId;
    }

    public void setDecisionId(String decisionId) {
        this.decisionId = decisionId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public int getRulesSatisfied() {
        return rulesSatisfied;
    }

    public void setRulesSatisfied(int rulesSatisfied) {
        this.rulesSatisfied = rulesSatisfied;
    }

    public int getRulesFailed() {
        return rulesFailed;
    }

    public void setRulesFailed(int rulesFailed) {
        this.rulesFailed = rulesFailed;
    }

    public int getAlternativesConsidered() {
        return alternativesConsidered;
    }

    public void setAlternativesConsidered(int alternativesConsidered) {
        this.alternativesConsidered = alternativesConsidered;
    }

    public boolean isUsedAiNarrative() {
        return usedAiNarrative;
    }

    public void setUsedAiNarrative(boolean usedAiNarrative) {
        this.usedAiNarrative = usedAiNarrative;
    }

    public double getContextCompleteness() {
        return contextCompleteness;
    }

    public void setContextCompleteness(double contextCompleteness) {
        this.contextCompleteness = contextCompleteness;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
