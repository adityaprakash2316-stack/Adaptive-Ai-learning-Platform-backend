package com.smart.tutor.difficulty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "difficulty_audit")
public class DifficultyAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "difficulty_id", nullable = false, unique = true)
    private String difficultyId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "interaction_count", nullable = false)
    private int interactionCount;

    @Column(name = "feedback_count", nullable = false)
    private int feedbackCount;

    @Column(name = "adaptation_count", nullable = false)
    private int adaptationCount;

    @Column(name = "tutor_session_count", nullable = false)
    private int tutorSessionCount;

    @Column(name = "gap_mastery_gap_count", nullable = false)
    private int gapMasteryGapCount;

    @Column(name = "gap_forgotten_concept_count", nullable = false)
    private int gapForgottenConceptCount;

    @Column(name = "gap_prerequisite_gap_count", nullable = false)
    private int gapPrerequisiteGapCount;

    @Column(name = "gap_revision_need_count", nullable = false)
    private int gapRevisionNeedCount;

    @Column(name = "adjustment_count", nullable = false)
    private int adjustmentCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public DifficultyAudit() {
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

    public String getDifficultyId() {
        return difficultyId;
    }

    public void setDifficultyId(String difficultyId) {
        this.difficultyId = difficultyId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public int getInteractionCount() {
        return interactionCount;
    }

    public void setInteractionCount(int interactionCount) {
        this.interactionCount = interactionCount;
    }

    public int getFeedbackCount() {
        return feedbackCount;
    }

    public void setFeedbackCount(int feedbackCount) {
        this.feedbackCount = feedbackCount;
    }

    public int getAdaptationCount() {
        return adaptationCount;
    }

    public void setAdaptationCount(int adaptationCount) {
        this.adaptationCount = adaptationCount;
    }

    public int getTutorSessionCount() {
        return tutorSessionCount;
    }

    public void setTutorSessionCount(int tutorSessionCount) {
        this.tutorSessionCount = tutorSessionCount;
    }

    public int getGapMasteryGapCount() {
        return gapMasteryGapCount;
    }

    public void setGapMasteryGapCount(int gapMasteryGapCount) {
        this.gapMasteryGapCount = gapMasteryGapCount;
    }

    public int getGapForgottenConceptCount() {
        return gapForgottenConceptCount;
    }

    public void setGapForgottenConceptCount(int gapForgottenConceptCount) {
        this.gapForgottenConceptCount = gapForgottenConceptCount;
    }

    public int getGapPrerequisiteGapCount() {
        return gapPrerequisiteGapCount;
    }

    public void setGapPrerequisiteGapCount(int gapPrerequisiteGapCount) {
        this.gapPrerequisiteGapCount = gapPrerequisiteGapCount;
    }

    public int getGapRevisionNeedCount() {
        return gapRevisionNeedCount;
    }

    public void setGapRevisionNeedCount(int gapRevisionNeedCount) {
        this.gapRevisionNeedCount = gapRevisionNeedCount;
    }

    public int getAdjustmentCount() {
        return adjustmentCount;
    }

    public void setAdjustmentCount(int adjustmentCount) {
        this.adjustmentCount = adjustmentCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
