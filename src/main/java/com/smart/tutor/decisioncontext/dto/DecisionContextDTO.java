package com.smart.tutor.decisioncontext.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Decision Context DTO (Chapter 9A).
 *
 * Flattened, camelCase, plain-getter-setter shape of a
 * {@code DecisionContext} -- mirrors {@code FeatureStoreDTO}/{@code
 * TimelineDTO}'s DTO style rather than the nested object graph
 * DecisionContext itself carries, so this is a stable, easy-to-consume
 * JSON shape for a dashboard or (eventually) Chapter 9B, decoupled from
 * DecisionContext's internal object structure. Never carries a
 * "decision" or "action" field -- see {@link ValidatedDecisionContextResponse}'s
 * javadoc on why.
 */
public class DecisionContextDTO {

    // Identity / metadata
    private String contextId;
    private LocalDateTime generatedAt;
    private boolean cacheHit;
    private String builderVersion;
    private Long studentId;
    private Long sessionId;

    // Session
    private String sessionStatus;
    private Integer hintLevel;
    private Integer attemptCount;
    private Integer verificationRound;

    // Concept / difficulty
    private Long currentConceptId;
    private String currentConceptName;
    private String currentDifficulty;

    // Prediction (consumed, not modified -- Chapter 9A never recomputes these)
    private String predictionRequestId;
    private Double predictionMastery;
    private Double predictionConfidence;
    private Double predictionDifficulty;
    private boolean predictionFromCache;

    // Explanation
    private boolean explanationPresent;

    // Learning profile / derived signals
    private Double learningVelocity;
    private Double retentionScore;
    private Double confidenceGrowth;
    private Double reasoningGrowth;
    private Double hintDependency;
    private Double improvementIndex;
    private Double masteryTrend;
    private Double consistencyScore;
    private Double studyFrequency;

    // Knowledge graph
    private boolean knowledgeGraphPrerequisitesSatisfied;
    private int knowledgeGraphRecommendedPathSize;
    private int knowledgeGraphUnlockedConceptCount;

    // Memory / timeline
    private boolean memoryContextPresent;
    private int behaviorTimelineCount;

    // Feature summary
    private Map<String, Double> featureSummary;

    // Timestamps / free-form metadata
    private LocalDateTime currentTimestamp;
    private Map<String, Object> sessionMetadata;

    public DecisionContextDTO() {}

    public String getContextId() { return contextId; }
    public void setContextId(String contextId) { this.contextId = contextId; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }

    public boolean isCacheHit() { return cacheHit; }
    public void setCacheHit(boolean cacheHit) { this.cacheHit = cacheHit; }

    public String getBuilderVersion() { return builderVersion; }
    public void setBuilderVersion(String builderVersion) { this.builderVersion = builderVersion; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public String getSessionStatus() { return sessionStatus; }
    public void setSessionStatus(String sessionStatus) { this.sessionStatus = sessionStatus; }

    public Integer getHintLevel() { return hintLevel; }
    public void setHintLevel(Integer hintLevel) { this.hintLevel = hintLevel; }

    public Integer getAttemptCount() { return attemptCount; }
    public void setAttemptCount(Integer attemptCount) { this.attemptCount = attemptCount; }

    public Integer getVerificationRound() { return verificationRound; }
    public void setVerificationRound(Integer verificationRound) { this.verificationRound = verificationRound; }

    public Long getCurrentConceptId() { return currentConceptId; }
    public void setCurrentConceptId(Long currentConceptId) { this.currentConceptId = currentConceptId; }

    public String getCurrentConceptName() { return currentConceptName; }
    public void setCurrentConceptName(String currentConceptName) { this.currentConceptName = currentConceptName; }

    public String getCurrentDifficulty() { return currentDifficulty; }
    public void setCurrentDifficulty(String currentDifficulty) { this.currentDifficulty = currentDifficulty; }

    public String getPredictionRequestId() { return predictionRequestId; }
    public void setPredictionRequestId(String predictionRequestId) { this.predictionRequestId = predictionRequestId; }

    public Double getPredictionMastery() { return predictionMastery; }
    public void setPredictionMastery(Double predictionMastery) { this.predictionMastery = predictionMastery; }

    public Double getPredictionConfidence() { return predictionConfidence; }
    public void setPredictionConfidence(Double predictionConfidence) { this.predictionConfidence = predictionConfidence; }

    public Double getPredictionDifficulty() { return predictionDifficulty; }
    public void setPredictionDifficulty(Double predictionDifficulty) { this.predictionDifficulty = predictionDifficulty; }

    public boolean isPredictionFromCache() { return predictionFromCache; }
    public void setPredictionFromCache(boolean predictionFromCache) { this.predictionFromCache = predictionFromCache; }

    public boolean isExplanationPresent() { return explanationPresent; }
    public void setExplanationPresent(boolean explanationPresent) { this.explanationPresent = explanationPresent; }

    public Double getLearningVelocity() { return learningVelocity; }
    public void setLearningVelocity(Double learningVelocity) { this.learningVelocity = learningVelocity; }

    public Double getRetentionScore() { return retentionScore; }
    public void setRetentionScore(Double retentionScore) { this.retentionScore = retentionScore; }

    public Double getConfidenceGrowth() { return confidenceGrowth; }
    public void setConfidenceGrowth(Double confidenceGrowth) { this.confidenceGrowth = confidenceGrowth; }

    public Double getReasoningGrowth() { return reasoningGrowth; }
    public void setReasoningGrowth(Double reasoningGrowth) { this.reasoningGrowth = reasoningGrowth; }

    public Double getHintDependency() { return hintDependency; }
    public void setHintDependency(Double hintDependency) { this.hintDependency = hintDependency; }

    public Double getImprovementIndex() { return improvementIndex; }
    public void setImprovementIndex(Double improvementIndex) { this.improvementIndex = improvementIndex; }

    public Double getMasteryTrend() { return masteryTrend; }
    public void setMasteryTrend(Double masteryTrend) { this.masteryTrend = masteryTrend; }

    public Double getConsistencyScore() { return consistencyScore; }
    public void setConsistencyScore(Double consistencyScore) { this.consistencyScore = consistencyScore; }

    public Double getStudyFrequency() { return studyFrequency; }
    public void setStudyFrequency(Double studyFrequency) { this.studyFrequency = studyFrequency; }

    public boolean isKnowledgeGraphPrerequisitesSatisfied() { return knowledgeGraphPrerequisitesSatisfied; }
    public void setKnowledgeGraphPrerequisitesSatisfied(boolean v) { this.knowledgeGraphPrerequisitesSatisfied = v; }

    public int getKnowledgeGraphRecommendedPathSize() { return knowledgeGraphRecommendedPathSize; }
    public void setKnowledgeGraphRecommendedPathSize(int v) { this.knowledgeGraphRecommendedPathSize = v; }

    public int getKnowledgeGraphUnlockedConceptCount() { return knowledgeGraphUnlockedConceptCount; }
    public void setKnowledgeGraphUnlockedConceptCount(int v) { this.knowledgeGraphUnlockedConceptCount = v; }

    public boolean isMemoryContextPresent() { return memoryContextPresent; }
    public void setMemoryContextPresent(boolean memoryContextPresent) { this.memoryContextPresent = memoryContextPresent; }

    public int getBehaviorTimelineCount() { return behaviorTimelineCount; }
    public void setBehaviorTimelineCount(int behaviorTimelineCount) { this.behaviorTimelineCount = behaviorTimelineCount; }

    public Map<String, Double> getFeatureSummary() { return featureSummary; }
    public void setFeatureSummary(Map<String, Double> featureSummary) { this.featureSummary = featureSummary; }

    public LocalDateTime getCurrentTimestamp() { return currentTimestamp; }
    public void setCurrentTimestamp(LocalDateTime currentTimestamp) { this.currentTimestamp = currentTimestamp; }

    public Map<String, Object> getSessionMetadata() { return sessionMetadata; }
    public void setSessionMetadata(Map<String, Object> sessionMetadata) { this.sessionMetadata = sessionMetadata; }
}
