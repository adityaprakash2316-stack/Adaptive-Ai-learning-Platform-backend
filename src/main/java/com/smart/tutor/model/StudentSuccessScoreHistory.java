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
@Table(name = "student_success_score_history")
public class StudentSuccessScoreHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "academic_success", nullable = false)
    private double academicSuccess;

    @Column(name = "learning_progress", nullable = false)
    private double learningProgress;

    @Column(nullable = false)
    private double engagement;

    @Column(nullable = false)
    private double consistency;

    @Column(nullable = false)
    private double completion;

    @Column(name = "knowledge_growth", nullable = false)
    private double knowledgeGrowth;

    @Column(name = "skill_mastery", nullable = false)
    private double skillMastery;

    @Column(name = "overall_success_index", nullable = false)
    private double overallSuccessIndex;

    @Column(name = "computed_at", nullable = false)
    private LocalDateTime computedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public StudentSuccessScoreHistory() {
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

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public double getAcademicSuccess() {
        return academicSuccess;
    }

    public void setAcademicSuccess(double academicSuccess) {
        this.academicSuccess = academicSuccess;
    }

    public double getLearningProgress() {
        return learningProgress;
    }

    public void setLearningProgress(double learningProgress) {
        this.learningProgress = learningProgress;
    }

    public double getEngagement() {
        return engagement;
    }

    public void setEngagement(double engagement) {
        this.engagement = engagement;
    }

    public double getConsistency() {
        return consistency;
    }

    public void setConsistency(double consistency) {
        this.consistency = consistency;
    }

    public double getCompletion() {
        return completion;
    }

    public void setCompletion(double completion) {
        this.completion = completion;
    }

    public double getKnowledgeGrowth() {
        return knowledgeGrowth;
    }

    public void setKnowledgeGrowth(double knowledgeGrowth) {
        this.knowledgeGrowth = knowledgeGrowth;
    }

    public double getSkillMastery() {
        return skillMastery;
    }

    public void setSkillMastery(double skillMastery) {
        this.skillMastery = skillMastery;
    }

    public double getOverallSuccessIndex() {
        return overallSuccessIndex;
    }

    public void setOverallSuccessIndex(double overallSuccessIndex) {
        this.overallSuccessIndex = overallSuccessIndex;
    }

    public LocalDateTime getComputedAt() {
        return computedAt;
    }

    public void setComputedAt(LocalDateTime computedAt) {
        this.computedAt = computedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
