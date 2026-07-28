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
@Table(name = "insight_audit")
public class InsightAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "insight_id", nullable = false, unique = true)
    private String insightId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "concept_mastery_rows_read", nullable = false)
    private int conceptMasteryRowsRead;

    @Column(name = "analytics_snapshots_read", nullable = false)
    private int analyticsSnapshotsRead;

    @Column(name = "goals_read", nullable = false)
    private int goalsRead;

    @Column(name = "used_ai_narrative", nullable = false)
    private boolean usedAiNarrative;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public InsightAudit() {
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

    public String getInsightId() {
        return insightId;
    }

    public void setInsightId(String insightId) {
        this.insightId = insightId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public int getConceptMasteryRowsRead() {
        return conceptMasteryRowsRead;
    }

    public void setConceptMasteryRowsRead(int conceptMasteryRowsRead) {
        this.conceptMasteryRowsRead = conceptMasteryRowsRead;
    }

    public int getAnalyticsSnapshotsRead() {
        return analyticsSnapshotsRead;
    }

    public void setAnalyticsSnapshotsRead(int analyticsSnapshotsRead) {
        this.analyticsSnapshotsRead = analyticsSnapshotsRead;
    }

    public int getGoalsRead() {
        return goalsRead;
    }

    public void setGoalsRead(int goalsRead) {
        this.goalsRead = goalsRead;
    }

    public boolean isUsedAiNarrative() {
        return usedAiNarrative;
    }

    public void setUsedAiNarrative(boolean usedAiNarrative) {
        this.usedAiNarrative = usedAiNarrative;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
