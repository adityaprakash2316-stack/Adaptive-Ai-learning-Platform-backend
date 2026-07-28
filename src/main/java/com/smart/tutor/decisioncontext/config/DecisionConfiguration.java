package com.smart.tutor.decisioncontext.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Decision Configuration (Chapter 9A).
 *
 * The single {@code application.yml}-backed source of every configurable
 * number {@link com.smart.tutor.decisioncontext.policy.DecisionPolicyRepository}
 * turns into named {@link com.smart.tutor.decisioncontext.policy.DecisionPolicy}
 * objects, plus the cache/audit toggles {@link
 * com.smart.tutor.decisioncontext.DecisionContextCache} and {@link
 * com.smart.tutor.decisioncontext.DecisionContextAudit} read. Bound from
 * the {@code decision.*} prefix (see {@code application.yml}) -- every
 * field has a sensible default here too, so this chapter works
 * out-of-the-box in a fresh environment with no config changes required,
 * per this project's existing convention (compare {@code ml.prediction.*}
 * in PredictionCache/PredictionClient).
 */
@Component
@ConfigurationProperties(prefix = "decision")
public class DecisionConfiguration {

    // Policy thresholds -- see DecisionPolicyRepository for how each maps to a named DecisionPolicy.
    private double minPredictionConfidence = 0.6;
    private double maxHintCount = 3;
    private double maxDifficultyIncrease = 1;
    private double revisionThreshold = 0.4;
    private double quizRetryLimit = 3;
    private double maxConsecutiveDifficultQuestions = 2;
    private double minConsistencyScore = 0.5;
    private double weakRetentionThreshold = 0.5;
    private double highMasteryThreshold = 0.85;

    // Cache / audit
    private int cacheMaxSize = 200;
    private boolean auditEnabled = true;

    public double getMinPredictionConfidence() { return minPredictionConfidence; }
    public void setMinPredictionConfidence(double v) { this.minPredictionConfidence = v; }

    public double getMaxHintCount() { return maxHintCount; }
    public void setMaxHintCount(double v) { this.maxHintCount = v; }

    public double getMaxDifficultyIncrease() { return maxDifficultyIncrease; }
    public void setMaxDifficultyIncrease(double v) { this.maxDifficultyIncrease = v; }

    public double getRevisionThreshold() { return revisionThreshold; }
    public void setRevisionThreshold(double v) { this.revisionThreshold = v; }

    public double getQuizRetryLimit() { return quizRetryLimit; }
    public void setQuizRetryLimit(double v) { this.quizRetryLimit = v; }

    public double getMaxConsecutiveDifficultQuestions() { return maxConsecutiveDifficultQuestions; }
    public void setMaxConsecutiveDifficultQuestions(double v) { this.maxConsecutiveDifficultQuestions = v; }

    public double getMinConsistencyScore() { return minConsistencyScore; }
    public void setMinConsistencyScore(double v) { this.minConsistencyScore = v; }

    public double getWeakRetentionThreshold() { return weakRetentionThreshold; }
    public void setWeakRetentionThreshold(double v) { this.weakRetentionThreshold = v; }

    public double getHighMasteryThreshold() { return highMasteryThreshold; }
    public void setHighMasteryThreshold(double v) { this.highMasteryThreshold = v; }

    public int getCacheMaxSize() { return cacheMaxSize; }
    public void setCacheMaxSize(int v) { this.cacheMaxSize = v; }

    public boolean isAuditEnabled() { return auditEnabled; }
    public void setAuditEnabled(boolean v) { this.auditEnabled = v; }
}
