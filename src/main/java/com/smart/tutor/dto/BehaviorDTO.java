package com.smart.tutor.dto;

import java.time.LocalDateTime;

public class BehaviorDTO {

    private Long id;
    private Long studentId;
    private Long sessionId;
    private Long conceptId;
    private LocalDateTime timestamp;
    private String source;
    private Integer attemptCount;
    private Integer hintLevel;
    private Double quizScore;
    private Double verificationScore;
    private Double masteryScore;
    private String difficultyLevel;
    private Integer timeSpentSeconds;
    private Integer reasoningLength;
    private Double confidenceScore;
    private Double shortcutProbability;
    private String learningStyle;
    private String behaviorPrediction;
    private String decisionTaken;
    private String nextRecommendation;
    private Long responseTime;
    private Double transferQuestionScore;
    private String misconceptionDetected;

    public BehaviorDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public Integer getAttemptCount() { return attemptCount; }
    public void setAttemptCount(Integer attemptCount) { this.attemptCount = attemptCount; }

    public Integer getHintLevel() { return hintLevel; }
    public void setHintLevel(Integer hintLevel) { this.hintLevel = hintLevel; }

    public Double getQuizScore() { return quizScore; }
    public void setQuizScore(Double quizScore) { this.quizScore = quizScore; }

    public Double getVerificationScore() { return verificationScore; }
    public void setVerificationScore(Double verificationScore) { this.verificationScore = verificationScore; }

    public Double getMasteryScore() { return masteryScore; }
    public void setMasteryScore(Double masteryScore) { this.masteryScore = masteryScore; }

    public String getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(String difficultyLevel) { this.difficultyLevel = difficultyLevel; }

    public Integer getTimeSpentSeconds() { return timeSpentSeconds; }
    public void setTimeSpentSeconds(Integer timeSpentSeconds) { this.timeSpentSeconds = timeSpentSeconds; }

    public Integer getReasoningLength() { return reasoningLength; }
    public void setReasoningLength(Integer reasoningLength) { this.reasoningLength = reasoningLength; }

    public Double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(Double confidenceScore) { this.confidenceScore = confidenceScore; }

    public Double getShortcutProbability() { return shortcutProbability; }
    public void setShortcutProbability(Double shortcutProbability) { this.shortcutProbability = shortcutProbability; }

    public String getLearningStyle() { return learningStyle; }
    public void setLearningStyle(String learningStyle) { this.learningStyle = learningStyle; }

    public String getBehaviorPrediction() { return behaviorPrediction; }
    public void setBehaviorPrediction(String behaviorPrediction) { this.behaviorPrediction = behaviorPrediction; }

    public String getDecisionTaken() { return decisionTaken; }
    public void setDecisionTaken(String decisionTaken) { this.decisionTaken = decisionTaken; }

    public String getNextRecommendation() { return nextRecommendation; }
    public void setNextRecommendation(String nextRecommendation) { this.nextRecommendation = nextRecommendation; }

    public Long getResponseTime() { return responseTime; }
    public void setResponseTime(Long responseTime) { this.responseTime = responseTime; }

    public Double getTransferQuestionScore() { return transferQuestionScore; }
    public void setTransferQuestionScore(Double transferQuestionScore) { this.transferQuestionScore = transferQuestionScore; }

    public String getMisconceptionDetected() { return misconceptionDetected; }
    public void setMisconceptionDetected(String misconceptionDetected) { this.misconceptionDetected = misconceptionDetected; }
}
