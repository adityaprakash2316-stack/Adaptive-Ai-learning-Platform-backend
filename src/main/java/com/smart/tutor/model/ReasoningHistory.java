package com.smart.tutor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Reasoning History (Chapter 9B -- AI Reasoning Engine, Half 2).
 *
 * One row per {@link com.smart.tutor.reasoning.ReasoningResult} ever
 * produced by {@code ReasoningEngine} -- the chapter brief's "Reasoning
 * History: Stores every reasoning result." Same relationship to
 * ReasoningResult that {@code DecisionContextAuditRecord} has to
 * DecisionContext: a durable, queryable trail of the headline readings
 * (state, stability, readiness, memory status, confidence), not a full
 * re-serialization of the profile's twelve fine-grained scores -- those
 * stay in the in-memory {@code ReasoningResult} for the request that
 * produced them. Placed in {@code com.smart.tutor.model} and paired with
 * a repository in {@code com.smart.tutor.repository}, matching this
 * codebase's existing convention (see {@code DecisionContextAuditRecord}
 * / {@code DecisionContextAuditRepository}) rather than the chapter
 * brief's flat package listing.
 */
@Entity
@Table(name = "reasoning_history")
public class ReasoningHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reasoning_id", nullable = false)
    private String reasoningId;

    @Column(name = "context_id")
    private String contextId;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "headline", length = 500)
    private String headline;

    @Column(name = "current_learning_state", nullable = false)
    private String currentLearningState;

    @Column(name = "learning_stability", nullable = false)
    private double learningStability;

    @Column(name = "knowledge_readiness", nullable = false)
    private double knowledgeReadiness;

    @Column(name = "cognitive_readiness", nullable = false)
    private double cognitiveReadiness;

    @Column(name = "memory_status", nullable = false)
    private String memoryStatus;

    @Column(name = "confidence_overall", nullable = false)
    private double confidenceOverall;

    /** When the ReasoningResult itself was produced (ReasoningResult#timestamp()), distinct
     * from createdAt below (when this history row was written). */
    @Column(name = "reasoned_at")
    private LocalDateTime reasonedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public ReasoningHistory() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReasoningId() { return reasoningId; }
    public void setReasoningId(String reasoningId) { this.reasoningId = reasoningId; }

    public String getContextId() { return contextId; }
    public void setContextId(String contextId) { this.contextId = contextId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }

    public String getCurrentLearningState() { return currentLearningState; }
    public void setCurrentLearningState(String currentLearningState) { this.currentLearningState = currentLearningState; }

    public double getLearningStability() { return learningStability; }
    public void setLearningStability(double learningStability) { this.learningStability = learningStability; }

    public double getKnowledgeReadiness() { return knowledgeReadiness; }
    public void setKnowledgeReadiness(double knowledgeReadiness) { this.knowledgeReadiness = knowledgeReadiness; }

    public double getCognitiveReadiness() { return cognitiveReadiness; }
    public void setCognitiveReadiness(double cognitiveReadiness) { this.cognitiveReadiness = cognitiveReadiness; }

    public String getMemoryStatus() { return memoryStatus; }
    public void setMemoryStatus(String memoryStatus) { this.memoryStatus = memoryStatus; }

    public double getConfidenceOverall() { return confidenceOverall; }
    public void setConfidenceOverall(double confidenceOverall) { this.confidenceOverall = confidenceOverall; }

    public LocalDateTime getReasonedAt() { return reasonedAt; }
    public void setReasonedAt(LocalDateTime reasonedAt) { this.reasonedAt = reasonedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
