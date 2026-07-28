package com.smart.tutor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Feature Store Entity (Phase 2, Priority 1).
 *
 * The persistence layer FeatureExtractorService's output was always
 * missing: before this, a FeatureVector was computed on demand and
 * thrown away the moment a CSV export finished. This entity is that
 * "disappears after they're generated" gap closed -- one row per
 * (studentId, sessionId behaviorId, featureVersion) combination, so
 * Phase 3 has a durable, queryable table to read from instead of
 * re-running extraction over the whole behavior log every time.
 *
 * The feature vector itself is stored as a JSON string
 * ({@code featureVectorJson}) rather than one column per feature --
 * same functional-MVP tradeoff DocumentChunk makes for its embedding
 * (see that class's javadoc): no schema migration needed every time
 * FeatureSchema gains a feature, at the cost of not being queryable
 * per-feature in SQL. FeatureStoreService is the only thing that
 * serializes/deserializes this column.
 */
@Entity
@Table(name = "feature_store", indexes = {
        @Index(name = "idx_feature_store_student", columnList = "student_id"),
        @Index(name = "idx_feature_store_session", columnList = "session_id"),
        @Index(name = "idx_feature_store_behavior", columnList = "behavior_id")
})
public class FeatureStore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId; // null when the source behavior row has no session (e.g. REPORT rows)

    @Column(name = "behavior_id", nullable = false)
    private Long behaviorId; // the StudentBehavior row this vector was extracted from

    @Column(name = "feature_version", nullable = false)
    private String featureVersion; // FeatureSchema.SCHEMA_VERSION at extraction time

    @Column(name = "feature_vector_json", nullable = false, length = 4000)
    private String featureVectorJson; // JSON-encoded Map<String, Double>, keys per FeatureSchema

    @Column(name = "quality_score", nullable = false)
    private Double qualityScore;

    @Column(name = "feature_count", nullable = false)
    private Integer featureCount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public FeatureStore() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public Long getBehaviorId() { return behaviorId; }
    public void setBehaviorId(Long behaviorId) { this.behaviorId = behaviorId; }

    public String getFeatureVersion() { return featureVersion; }
    public void setFeatureVersion(String featureVersion) { this.featureVersion = featureVersion; }

    public String getFeatureVectorJson() { return featureVectorJson; }
    public void setFeatureVectorJson(String featureVectorJson) { this.featureVectorJson = featureVectorJson; }

    public Double getQualityScore() { return qualityScore; }
    public void setQualityScore(Double qualityScore) { this.qualityScore = qualityScore; }

    public Integer getFeatureCount() { return featureCount; }
    public void setFeatureCount(Integer featureCount) { this.featureCount = featureCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
