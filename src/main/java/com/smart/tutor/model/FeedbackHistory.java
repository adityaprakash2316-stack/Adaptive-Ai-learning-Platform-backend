package com.smart.tutor.model;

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
@Table(name = "feedback_history")
public class FeedbackHistory {

    private static final String LIST_DELIMITER = ";;";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "feedback_id", nullable = false, unique = true)
    private String feedbackId;

    @Column(name = "tutor_session_id", nullable = false)
    private String tutorSessionId;

    @Column(name = "interaction_id", nullable = false)
    private String interactionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "feedback_type", nullable = false)
    private String feedbackType;

    @Column(name = "reflection_state", nullable = false)
    private String reflectionState;

    @Lob
    @Column(name = "feedback_message", columnDefinition = "LONGTEXT")
    private String feedbackMessage;

    @Lob
    @Column(name = "motivation_message", columnDefinition = "LONGTEXT")
    private String motivationMessage;

    @Lob
    @Column(name = "strengths_summary", columnDefinition = "LONGTEXT")
    private String strengthsSummary;

    @Lob
    @Column(name = "improvement_areas_summary", columnDefinition = "LONGTEXT")
    private String improvementAreasSummary;

    @Lob
    @Column(name = "next_recommendation", columnDefinition = "LONGTEXT")
    private String nextRecommendation;

    @Lob
    @Column(name = "session_summary", columnDefinition = "LONGTEXT")
    private String sessionSummary;

    @Column(name = "feedback_confidence_overall", nullable = false)
    private double feedbackConfidenceOverall;

    @Column(name = "current_session_performance", nullable = false)
    private double currentSessionPerformance;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public FeedbackHistory() {}

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void setStrengths(List<String> strengths) {
        this.strengthsSummary = strengths == null || strengths.isEmpty()
                ? ""
                : String.join(LIST_DELIMITER, strengths);
    }

    public List<String> getStrengths() {
        return splitOrEmpty(strengthsSummary);
    }

    public void setImprovementAreas(List<String> improvementAreas) {
        this.improvementAreasSummary = improvementAreas == null || improvementAreas.isEmpty()
                ? ""
                : String.join(LIST_DELIMITER, improvementAreas);
    }

    public List<String> getImprovementAreas() {
        return splitOrEmpty(improvementAreasSummary);
    }

    private static List<String> splitOrEmpty(String joined) {
        if (joined == null || joined.isBlank()) {
            return List.of();
        }
        return List.of(joined.split(LIST_DELIMITER));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFeedbackId() { return feedbackId; }
    public void setFeedbackId(String feedbackId) { this.feedbackId = feedbackId; }

    public String getTutorSessionId() { return tutorSessionId; }
    public void setTutorSessionId(String tutorSessionId) { this.tutorSessionId = tutorSessionId; }

    public String getInteractionId() { return interactionId; }
    public void setInteractionId(String interactionId) { this.interactionId = interactionId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public String getFeedbackType() { return feedbackType; }
    public void setFeedbackType(String feedbackType) { this.feedbackType = feedbackType; }

    public String getReflectionState() { return reflectionState; }
    public void setReflectionState(String reflectionState) { this.reflectionState = reflectionState; }

    public String getFeedbackMessage() { return feedbackMessage; }
    public void setFeedbackMessage(String feedbackMessage) { this.feedbackMessage = feedbackMessage; }

    public String getMotivationMessage() { return motivationMessage; }
    public void setMotivationMessage(String motivationMessage) { this.motivationMessage = motivationMessage; }

    public String getStrengthsSummary() { return strengthsSummary; }
    public void setStrengthsSummary(String strengthsSummary) { this.strengthsSummary = strengthsSummary; }

    public String getImprovementAreasSummary() { return improvementAreasSummary; }
    public void setImprovementAreasSummary(String improvementAreasSummary) { this.improvementAreasSummary = improvementAreasSummary; }

    public String getNextRecommendation() { return nextRecommendation; }
    public void setNextRecommendation(String nextRecommendation) { this.nextRecommendation = nextRecommendation; }

    public String getSessionSummary() { return sessionSummary; }
    public void setSessionSummary(String sessionSummary) { this.sessionSummary = sessionSummary; }

    public double getFeedbackConfidenceOverall() { return feedbackConfidenceOverall; }
    public void setFeedbackConfidenceOverall(double feedbackConfidenceOverall) { this.feedbackConfidenceOverall = feedbackConfidenceOverall; }

    public double getCurrentSessionPerformance() { return currentSessionPerformance; }
    public void setCurrentSessionPerformance(double currentSessionPerformance) { this.currentSessionPerformance = currentSessionPerformance; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}