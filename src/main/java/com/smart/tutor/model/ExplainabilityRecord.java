package com.smart.tutor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Explainability Layer (Phase 1, item 4).
 *
 * One row per AgentOrchestrator.execute(...) call. Stores not just the
 * final number ("confidence = 0.84") but *why* -- the agent's own
 * reasoning text, plus whether the backend accepted it outright, accepted
 * it after a retry, or fell back to a safe default. Teacher dashboards
 * query this instead of re-deriving explanations from raw scores.
 */
@Entity
@Table(name = "explainability_records")
public class ExplainabilityRecord {

    public enum Outcome {
        ACCEPTED,          // confidence >= threshold on first try
        ACCEPTED_ON_RETRY, // first attempt was low-confidence, retry passed
        FALLBACK           // both attempts were low-confidence, safe default used
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "agent_name", nullable = false)
    private String agentName;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "concept_id")
    private Long conceptId;

    @Column(name = "decision_summary", length = 500)
    private String decisionSummary; // e.g. "Mastery = 84"

    @Column(length = 2000)
    private String reasoning; // e.g. "Passed transfer question; high quiz accuracy; low hint usage"

    private Double confidence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Outcome outcome;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public ExplainabilityRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }

    public String getDecisionSummary() { return decisionSummary; }
    public void setDecisionSummary(String decisionSummary) { this.decisionSummary = decisionSummary; }

    public String getReasoning() { return reasoning; }
    public void setReasoning(String reasoning) { this.reasoning = reasoning; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public Outcome getOutcome() { return outcome; }
    public void setOutcome(Outcome outcome) { this.outcome = outcome; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
