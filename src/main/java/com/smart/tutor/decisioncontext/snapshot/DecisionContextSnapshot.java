package com.smart.tutor.decisioncontext.snapshot;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Decision Context Snapshot (Chapter 9A production hardening).
 *
 * "Store immutable snapshots of every DecisionContext." A durable,
 * append-only row per DecisionContext built -- distinct from {@link
 * com.smart.tutor.model.DecisionContextAuditRecord}, which records
 * *validation outcomes* (finding counts, satisfied/failed rules) rather
 * than the context's own content. A snapshot is closer to a point-in-time
 * archive: student id, session id, the prediction and its explanation,
 * and a summary of every other module's contribution, exactly as they
 * stood the moment this context was built.
 *
 * Field-level payloads (learningProfileSummary, memorySummary, etc.) are
 * stored as plain human-readable/JSON strings rather than foreign keys
 * into the live tables they were sourced from -- a snapshot must still
 * read the same way in a year even if StudentLearningProfile gains or
 * loses columns; storing a rendered summary is what makes that possible
 * without a schema-migration-per-snapshot problem.
 *
 * IMMUTABILITY: no setters are exposed. JPA/Hibernate populates this
 * entity via field access (the {@code @Id} is on a field, so Hibernate
 * defaults to field access) using the protected no-arg constructor and
 * reflection, never through a public mutator -- once
 * {@link DecisionContextSnapshot#of} constructs one and
 * {@code SnapshotService} saves it, nothing in this codebase can change it.
 */
@Entity
@Table(name = "decision_context_snapshot")
public class DecisionContextSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "snapshot_id", nullable = false, unique = true)
    private String snapshotId;

    @Column(name = "context_id", nullable = false)
    private String contextId;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Lob
    @Column(name = "prediction_summary", columnDefinition = "LONGTEXT")
    private String predictionSummary;

    @Lob
    @Column(name = "prediction_explanation_summary", columnDefinition = "LONGTEXT")
    private String predictionExplanationSummary;

    @Lob
    @Column(name = "learning_profile_summary", columnDefinition = "LONGTEXT")
    private String learningProfileSummary;

    @Lob
    @Column(name = "memory_summary", columnDefinition = "LONGTEXT")
    private String memorySummary;

    @Lob
    @Column(name = "knowledge_graph_summary", columnDefinition = "LONGTEXT")
    private String knowledgeGraphSummary;

    @Lob
    @Column(name = "behavior_summary", columnDefinition = "LONGTEXT")
    private String behaviorSummary;

    @Lob
    @Column(name = "feature_summary_json", columnDefinition = "LONGTEXT")
    private String featureSummaryJson;

    @Column(name = "context_version")
    private String contextVersion;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected DecisionContextSnapshot() {
        // required by JPA
    }

    private DecisionContextSnapshot(
            String snapshotId,
            String contextId,
            Long studentId,
            Long sessionId,
            String predictionSummary,
            String predictionExplanationSummary,
            String learningProfileSummary,
            String memorySummary,
            String knowledgeGraphSummary,
            String behaviorSummary,
            String featureSummaryJson,
            String contextVersion,
            LocalDateTime createdAt) {

        this.snapshotId = snapshotId;
        this.contextId = contextId;
        this.studentId = studentId;
        this.sessionId = sessionId;
        this.predictionSummary = predictionSummary;
        this.predictionExplanationSummary = predictionExplanationSummary;
        this.learningProfileSummary = learningProfileSummary;
        this.memorySummary = memorySummary;
        this.knowledgeGraphSummary = knowledgeGraphSummary;
        this.behaviorSummary = behaviorSummary;
        this.featureSummaryJson = featureSummaryJson;
        this.contextVersion = contextVersion;
        this.createdAt = createdAt;
    }

    /**
     * The only construction path -- mirrors DecisionContext's own factory.
     */
    static DecisionContextSnapshot of(
            String snapshotId,
            String contextId,
            Long studentId,
            Long sessionId,
            String predictionSummary,
            String predictionExplanationSummary,
            String learningProfileSummary,
            String memorySummary,
            String knowledgeGraphSummary,
            String behaviorSummary,
            String featureSummaryJson,
            String contextVersion) {

        return new DecisionContextSnapshot(
                snapshotId,
                contextId,
                studentId,
                sessionId,
                predictionSummary,
                predictionExplanationSummary,
                learningProfileSummary,
                memorySummary,
                knowledgeGraphSummary,
                behaviorSummary,
                featureSummaryJson,
                contextVersion,
                LocalDateTime.now());
    }

    public Long getId() {
        return id;
    }

    public String getSnapshotId() {
        return snapshotId;
    }

    public String getContextId() {
        return contextId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public String getPredictionSummary() {
        return predictionSummary;
    }

    public String getPredictionExplanationSummary() {
        return predictionExplanationSummary;
    }

    public String getLearningProfileSummary() {
        return learningProfileSummary;
    }

    public String getMemorySummary() {
        return memorySummary;
    }

    public String getKnowledgeGraphSummary() {
        return knowledgeGraphSummary;
    }

    public String getBehaviorSummary() {
        return behaviorSummary;
    }

    public String getFeatureSummaryJson() {
        return featureSummaryJson;
    }

    public String getContextVersion() {
        return contextVersion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}