package com.smart.tutor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Decision Context Audit Record (Chapter 9A).
 *
 * One row per {@code DecisionContext} built and validated by
 * {@code DecisionContextService}. Same idea as {@link ExplainabilityRecord}
 * one layer up the pipeline: not just the final "valid=true/false", but
 * a snapshot of *why* -- how many findings, how many policies/rules were
 * satisfied vs. violated/failed, and which inputs were missing --
 * without duplicating the full {@code DecisionContext} payload itself
 * (that stays in {@link com.smart.tutor.decisioncontext.DecisionContextCache}
 * for the lifetime of the cache; this table is the durable trail).
 */
@Entity
@Table(name = "decision_context_audit")
public class DecisionContextAuditRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "context_id", nullable = false)
    private String contextId;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    /** When the DecisionContext itself was assembled (DecisionContext#getCurrentTimestamp()),
     * distinct from createdAt below (when this audit row was written). */
    @Column(name = "context_created_at")
    private LocalDateTime contextCreatedAt;

    @Column(nullable = false)
    private boolean valid;

    @Column(name = "finding_count", nullable = false)
    private int findingCount;

    @Column(name = "critical_finding_count", nullable = false)
    private int criticalFindingCount;

    @Column(name = "policy_satisfied_count", nullable = false)
    private int policySatisfiedCount;

    @Column(name = "policy_violation_count", nullable = false)
    private int policyViolationCount;

    @Column(name = "rule_satisfied_count", nullable = false)
    private int ruleSatisfiedCount;

    @Column(name = "rule_failed_count", nullable = false)
    private int ruleFailedCount;

    @Column(name = "missing_prediction", nullable = false)
    private boolean missingPrediction;

    @Column(name = "missing_explanation", nullable = false)
    private boolean missingExplanation;

    @Column(name = "missing_learning_profile", nullable = false)
    private boolean missingLearningProfile;

    @Column(name = "missing_memory", nullable = false)
    private boolean missingMemory;

    @Column(name = "missing_knowledge_graph", nullable = false)
    private boolean missingKnowledgeGraph;

    @Column(name = "missing_feature_summary", nullable = false)
    private boolean missingFeatureSummary;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public DecisionContextAuditRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getContextId() { return contextId; }
    public void setContextId(String contextId) { this.contextId = contextId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public LocalDateTime getContextCreatedAt() { return contextCreatedAt; }
    public void setContextCreatedAt(LocalDateTime contextCreatedAt) { this.contextCreatedAt = contextCreatedAt; }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }

    public int getFindingCount() { return findingCount; }
    public void setFindingCount(int findingCount) { this.findingCount = findingCount; }

    public int getCriticalFindingCount() { return criticalFindingCount; }
    public void setCriticalFindingCount(int criticalFindingCount) { this.criticalFindingCount = criticalFindingCount; }

    public int getPolicySatisfiedCount() { return policySatisfiedCount; }
    public void setPolicySatisfiedCount(int policySatisfiedCount) { this.policySatisfiedCount = policySatisfiedCount; }

    public int getPolicyViolationCount() { return policyViolationCount; }
    public void setPolicyViolationCount(int policyViolationCount) { this.policyViolationCount = policyViolationCount; }

    public int getRuleSatisfiedCount() { return ruleSatisfiedCount; }
    public void setRuleSatisfiedCount(int ruleSatisfiedCount) { this.ruleSatisfiedCount = ruleSatisfiedCount; }

    public int getRuleFailedCount() { return ruleFailedCount; }
    public void setRuleFailedCount(int ruleFailedCount) { this.ruleFailedCount = ruleFailedCount; }

    public boolean isMissingPrediction() { return missingPrediction; }
    public void setMissingPrediction(boolean missingPrediction) { this.missingPrediction = missingPrediction; }

    public boolean isMissingExplanation() { return missingExplanation; }
    public void setMissingExplanation(boolean missingExplanation) { this.missingExplanation = missingExplanation; }

    public boolean isMissingLearningProfile() { return missingLearningProfile; }
    public void setMissingLearningProfile(boolean missingLearningProfile) { this.missingLearningProfile = missingLearningProfile; }

    public boolean isMissingMemory() { return missingMemory; }
    public void setMissingMemory(boolean missingMemory) { this.missingMemory = missingMemory; }

    public boolean isMissingKnowledgeGraph() { return missingKnowledgeGraph; }
    public void setMissingKnowledgeGraph(boolean missingKnowledgeGraph) { this.missingKnowledgeGraph = missingKnowledgeGraph; }

    public boolean isMissingFeatureSummary() { return missingFeatureSummary; }
    public void setMissingFeatureSummary(boolean missingFeatureSummary) { this.missingFeatureSummary = missingFeatureSummary; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
