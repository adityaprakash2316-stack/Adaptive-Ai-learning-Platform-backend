package com.smart.tutor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Student Behavior Entity (Phase 2, Module 1).
 *
 * One row per meaningful tutoring interaction (hint turn, verification
 * turn, quiz generation, feedback, learning-path decision, report
 * generation). This is the raw material Phase 3's neural network will
 * eventually train on -- nothing here is inference, all of it is either
 * backend-computed fact or a rule-based label (see BehaviorAnalyzer).
 *
 * Deliberately denormalized (concept name isn't looked up, mastery isn't
 * recomputed) -- a training row should reflect exactly what was true at
 * the moment of the interaction, not whatever the current live value
 * happens to be later.
 *
 * Several fields are nullable by design: this codebase has no
 * answer-submission workflow yet, so quizScore/verificationScore/
 * transferQuestionScore only get a real value on the interactions where
 * one is actually computable. A null here means "not applicable to this
 * row", never a fabricated placeholder.
 */
@Entity
@Table(name = "student_behaviors", indexes = {
        @Index(name = "idx_behavior_student", columnList = "student_id"),
        @Index(name = "idx_behavior_session", columnList = "session_id"),
        @Index(name = "idx_behavior_concept", columnList = "concept_id")
})
public class StudentBehavior {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "session_id")
    private Long sessionId; // null for student-wide interactions (e.g. report generation)

    @Column(name = "concept_id")
    private Long conceptId; // null for student-wide interactions

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    @Column(name = "source", nullable = false)
    private String source; // HINT, VERIFICATION, QUIZ, FEEDBACK, LEARNING_PATH, REPORT, MASTERY_UPDATE

    @Column(name = "attempt_count")
    private Integer attemptCount;

    @Column(name = "hint_level")
    private Integer hintLevel;

    @Column(name = "quiz_score")
    private Double quizScore; // 0.0-1.0, null until answer-submission exists

    @Column(name = "verification_score")
    private Double verificationScore; // 0.0-1.0, derived from verification-turn AI confidence

    @Column(name = "mastery_score")
    private Double masteryScore; // snapshot of StudentConceptMastery at this moment

    @Column(name = "difficulty_level")
    private String difficultyLevel; // EASY, MEDIUM, HARD -- snapshot of Concept.difficulty

    @Column(name = "time_spent_seconds")
    private Integer timeSpentSeconds; // derived from message timestamps where available

    @Column(name = "reasoning_length")
    private Integer reasoningLength; // proxy: length of the AI's response text for this turn

    @Column(name = "confidence_score")
    private Double confidenceScore; // the AI agent's own confidence for this interaction

    @Column(name = "shortcut_probability")
    private Double shortcutProbability; // 0.0-1.0, from classified intent + cheating signal

    @Column(name = "learning_style")
    private String learningStyle; // snapshot from StudentLearningProfile at this moment

    @Column(name = "behavior_prediction")
    private String behaviorPrediction; // BehaviorAnalyzer label, e.g. "CONFUSED"

    @Column(name = "decision_taken")
    private String decisionTaken; // the TutoringAction / outcome that resulted

    @Column(name = "next_recommendation", length = 1000)
    private String nextRecommendation; // BehaviorAnalyzer's recommendedAction

    @Column(name = "response_time_ms")
    private Long responseTime; // student's response latency, in ms, where derivable

    @Column(name = "transfer_question_score")
    private Double transferQuestionScore; // populated only on verification round 1 (the transfer probe)

    @Column(name = "misconception_detected", length = 2000)
    private String misconceptionDetected;

    public StudentBehavior() {}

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
