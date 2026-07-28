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
@Table(name = "reflection_audit")
public class ReflectionAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reflection_id", nullable = false, unique = true)
    private String reflectionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "tutor_session_count", nullable = false)
    private int tutorSessionCount;

    @Column(name = "interaction_count", nullable = false)
    private int interactionCount;

    @Column(name = "feedback_count", nullable = false)
    private int feedbackCount;

    @Column(name = "adaptation_count", nullable = false)
    private int adaptationCount;

    @Column(name = "insight_count", nullable = false)
    private int insightCount;

    @Column(name = "recommendation_id", nullable = false)
    private String recommendationId;

    @Column(name = "difficulty_id", nullable = false)
    private String difficultyId;

    @Column(name = "learning_path_id", nullable = false)
    private String learningPathId;

    @Column(name = "knowledge_gap_id", nullable = false)
    private String knowledgeGapId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ReflectionAudit() {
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

    public String getReflectionId() {
        return reflectionId;
    }

    public void setReflectionId(String reflectionId) {
        this.reflectionId = reflectionId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public int getTutorSessionCount() {
        return tutorSessionCount;
    }

    public void setTutorSessionCount(int tutorSessionCount) {
        this.tutorSessionCount = tutorSessionCount;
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

    public int getInsightCount() {
        return insightCount;
    }

    public void setInsightCount(int insightCount) {
        this.insightCount = insightCount;
    }

    public String getRecommendationId() {
        return recommendationId;
    }

    public void setRecommendationId(String recommendationId) {
        this.recommendationId = recommendationId;
    }

    public String getDifficultyId() {
        return difficultyId;
    }

    public void setDifficultyId(String difficultyId) {
        this.difficultyId = difficultyId;
    }

    public String getLearningPathId() {
        return learningPathId;
    }

    public void setLearningPathId(String learningPathId) {
        this.learningPathId = learningPathId;
    }

    public String getKnowledgeGapId() {
        return knowledgeGapId;
    }

    public void setKnowledgeGapId(String knowledgeGapId) {
        this.knowledgeGapId = knowledgeGapId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
