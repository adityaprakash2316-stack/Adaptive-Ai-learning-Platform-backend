package com.smart.tutor.knowledgegap;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "knowledge_gap_history")
public class KnowledgeGapHistory {

    private static final String LIST_DELIMITER = ";;";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gap_id", nullable = false, unique = true)
    private String gapId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "severity_value", nullable = false)
    private double severityValue;

    @Column(name = "severity_band", nullable = false)
    private String severityBand;

    @Column(name = "confidence_value", nullable = false)
    private double confidenceValue;

    @Column(name = "confidence_band", nullable = false)
    private String confidenceBand;

    @Column(name = "missing_concept_count", nullable = false)
    private int missingConceptCount;

    @Column(name = "weak_concept_count", nullable = false)
    private int weakConceptCount;

    @Column(name = "prerequisite_gap_count", nullable = false)
    private int prerequisiteGapCount;

    @Column(name = "mastery_gap_count", nullable = false)
    private int masteryGapCount;

    @Column(name = "forgotten_concept_count", nullable = false)
    private int forgottenConceptCount;

    @Column(name = "revision_need_count", nullable = false)
    private int revisionNeedCount;

    @Lob
    @Column(name = "headline", columnDefinition = "LONGTEXT")
    private String headline;

    @Lob
    @Column(name = "highlights_summary", columnDefinition = "LONGTEXT")
    private String highlightsSummary;

    @Lob
    @Column(name = "revision_areas_summary", columnDefinition = "LONGTEXT")
    private String revisionAreasSummary;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public KnowledgeGapHistory() {
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void setHighlights(List<String> highlights) {
        this.highlightsSummary = highlights == null || highlights.isEmpty()
                ? ""
                : String.join(LIST_DELIMITER, highlights);
    }

    public List<String> getHighlights() {
        return splitOrEmpty(highlightsSummary);
    }

    public void setRevisionAreas(List<String> revisionAreas) {
        this.revisionAreasSummary = revisionAreas == null || revisionAreas.isEmpty()
                ? ""
                : String.join(LIST_DELIMITER, revisionAreas);
    }

    public List<String> getRevisionAreas() {
        return splitOrEmpty(revisionAreasSummary);
    }

    private static List<String> splitOrEmpty(String joined) {
        if (joined == null || joined.isBlank()) {
            return List.of();
        }
        return List.of(joined.split(LIST_DELIMITER));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGapId() {
        return gapId;
    }

    public void setGapId(String gapId) {
        this.gapId = gapId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public double getSeverityValue() {
        return severityValue;
    }

    public void setSeverityValue(double severityValue) {
        this.severityValue = severityValue;
    }

    public String getSeverityBand() {
        return severityBand;
    }

    public void setSeverityBand(String severityBand) {
        this.severityBand = severityBand;
    }

    public double getConfidenceValue() {
        return confidenceValue;
    }

    public void setConfidenceValue(double confidenceValue) {
        this.confidenceValue = confidenceValue;
    }

    public String getConfidenceBand() {
        return confidenceBand;
    }

    public void setConfidenceBand(String confidenceBand) {
        this.confidenceBand = confidenceBand;
    }

    public int getMissingConceptCount() {
        return missingConceptCount;
    }

    public void setMissingConceptCount(int missingConceptCount) {
        this.missingConceptCount = missingConceptCount;
    }

    public int getWeakConceptCount() {
        return weakConceptCount;
    }

    public void setWeakConceptCount(int weakConceptCount) {
        this.weakConceptCount = weakConceptCount;
    }

    public int getPrerequisiteGapCount() {
        return prerequisiteGapCount;
    }

    public void setPrerequisiteGapCount(int prerequisiteGapCount) {
        this.prerequisiteGapCount = prerequisiteGapCount;
    }

    public int getMasteryGapCount() {
        return masteryGapCount;
    }

    public void setMasteryGapCount(int masteryGapCount) {
        this.masteryGapCount = masteryGapCount;
    }

    public int getForgottenConceptCount() {
        return forgottenConceptCount;
    }

    public void setForgottenConceptCount(int forgottenConceptCount) {
        this.forgottenConceptCount = forgottenConceptCount;
    }

    public int getRevisionNeedCount() {
        return revisionNeedCount;
    }

    public void setRevisionNeedCount(int revisionNeedCount) {
        this.revisionNeedCount = revisionNeedCount;
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getHighlightsSummary() {
        return highlightsSummary;
    }

    public void setHighlightsSummary(String highlightsSummary) {
        this.highlightsSummary = highlightsSummary;
    }

    public String getRevisionAreasSummary() {
        return revisionAreasSummary;
    }

    public void setRevisionAreasSummary(String revisionAreasSummary) {
        this.revisionAreasSummary = revisionAreasSummary;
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