package com.smart.tutor.decisioncontext.policy;

import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Decision Policy Service (Chapter 9A).
 *
 * The typed call surface over {@link DecisionPolicyRepository} that
 * {@link com.smart.tutor.decisioncontext.rule.DecisionRule} implementations
 * and {@link com.smart.tutor.decisioncontext.DecisionValidator} actually
 * depend on -- named getters instead of string-keyed lookups at every
 * call site, with a documented fallback if a policy is ever missing from
 * configuration (fail soft, not throw, since a missing policy shouldn't
 * take down context building entirely -- {@link
 * com.smart.tutor.decisioncontext.DecisionValidator} is what surfaces a
 * missing/disabled policy as a finding).
 */
@Service
public class DecisionPolicyService {

    private final DecisionPolicyRepository repository;

    public DecisionPolicyService(DecisionPolicyRepository repository) {
        this.repository = repository;
    }

    public double minPredictionConfidence() { return valueOf("minPredictionConfidence", 0.6); }
    public double maxHintCount() { return valueOf("maxHintCount", 3); }
    public double maxDifficultyIncrease() { return valueOf("maxDifficultyIncrease", 1); }
    public double revisionThreshold() { return valueOf("revisionThreshold", 0.4); }
    public double quizRetryLimit() { return valueOf("quizRetryLimit", 3); }
    public double maxConsecutiveDifficultQuestions() { return valueOf("maxConsecutiveDifficultQuestions", 2); }
    public double minConsistencyScore() { return valueOf("minConsistencyScore", 0.5); }
    public double weakRetentionThreshold() { return valueOf("weakRetentionThreshold", 0.5); }
    public double highMasteryThreshold() { return valueOf("highMasteryThreshold", 0.85); }

    public Map<String, DecisionPolicy> all() {
        return repository.findAll();
    }

    public boolean isEnabled(String policyName) {
        return repository.findByName(policyName).map(DecisionPolicy::enabled).orElse(false);
    }

    private double valueOf(String policyName, double fallback) {
        return repository.findByName(policyName)
                .filter(DecisionPolicy::enabled)
                .map(DecisionPolicy::value)
                .orElse(fallback);
    }
}
