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

@Entity
@Table(name = "interaction_history")
public class InteractionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "interaction_id", nullable = false)
    private String interactionId;

    @Column(name = "tutor_session_id", nullable = false)
    private String tutorSessionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "interaction_number", nullable = false)
    private int interactionNumber;

    @Column(name = "current_execution_step", nullable = false)
    private int currentExecutionStep;

    @Column(name = "lesson_type")
    private String lessonType;

    @Column(name = "correctness", nullable = false)
    private String correctness;

    @Column(name = "interaction_score", nullable = false)
    private double interactionScore;

    @Column(name = "accuracy_score", nullable = false)
    private double accuracyScore;

    @Column(name = "confidence_score", nullable = false)
    private double confidenceScore;

    @Column(name = "engagement_score", nullable = false)
    private double engagementScore;

    @Column(name = "participation_score", nullable = false)
    private double participationScore;

    @Column(name = "completion_score", nullable = false)
    private double completionScore;

    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber;

    @Column(name = "response_time_millis", nullable = false)
    private long responseTimeMillis;

    @Lob
    @Column(name = "summary_headline", columnDefinition = "LONGTEXT")
    private String summaryHeadline;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public InteractionHistory() {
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

    public String getInteractionId() {
        return interactionId;
    }

    public void setInteractionId(String interactionId) {
        this.interactionId = interactionId;
    }

    public String getTutorSessionId() {
        return tutorSessionId;
    }

    public void setTutorSessionId(String tutorSessionId) {
        this.tutorSessionId = tutorSessionId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public int getInteractionNumber() {
        return interactionNumber;
    }

    public void setInteractionNumber(int interactionNumber) {
        this.interactionNumber = interactionNumber;
    }

    public int getCurrentExecutionStep() {
        return currentExecutionStep;
    }

    public void setCurrentExecutionStep(int currentExecutionStep) {
        this.currentExecutionStep = currentExecutionStep;
    }

    public String getLessonType() {
        return lessonType;
    }

    public void setLessonType(String lessonType) {
        this.lessonType = lessonType;
    }

    public String getCorrectness() {
        return correctness;
    }

    public void setCorrectness(String correctness) {
        this.correctness = correctness;
    }

    public double getInteractionScore() {
        return interactionScore;
    }

    public void setInteractionScore(double interactionScore) {
        this.interactionScore = interactionScore;
    }

    public double getAccuracyScore() {
        return accuracyScore;
    }

    public void setAccuracyScore(double accuracyScore) {
        this.accuracyScore = accuracyScore;
    }

    public double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public double getEngagementScore() {
        return engagementScore;
    }

    public void setEngagementScore(double engagementScore) {
        this.engagementScore = engagementScore;
    }

    public double getParticipationScore() {
        return participationScore;
    }

    public void setParticipationScore(double participationScore) {
        this.participationScore = participationScore;
    }

    public double getCompletionScore() {
        return completionScore;
    }

    public void setCompletionScore(double completionScore) {
        this.completionScore = completionScore;
    }

    public int getAttemptNumber() {
        return attemptNumber;
    }

    public void setAttemptNumber(int attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    public long getResponseTimeMillis() {
        return responseTimeMillis;
    }

    public void setResponseTimeMillis(long responseTimeMillis) {
        this.responseTimeMillis = responseTimeMillis;
    }

    public String getSummaryHeadline() {
        return summaryHeadline;
    }

    public void setSummaryHeadline(String summaryHeadline) {
        this.summaryHeadline = summaryHeadline;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}