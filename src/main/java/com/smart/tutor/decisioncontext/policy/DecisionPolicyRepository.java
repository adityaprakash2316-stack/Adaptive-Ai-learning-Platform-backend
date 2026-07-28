package com.smart.tutor.decisioncontext.policy;

import com.smart.tutor.decisioncontext.config.DecisionConfiguration;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Decision Policy Repository (Chapter 9A).
 *
 * "Repository Pattern" over the policy set -- but the backing store is
 * {@code application.yml} (via {@link DecisionConfiguration}), not a
 * database table, per the chapter brief's explicit "load them from
 * configuration" instruction. Kept as its own class rather than reading
 * DecisionConfiguration directly from every caller so {@link
 * DecisionPolicyService} (and rules, indirectly) have one place to ask
 * "what is this named policy right now" without knowing whether the
 * answer came from a Spring @ConfigurationProperties bean, a future
 * database table, or a future remote config service.
 */
@Component
public class DecisionPolicyRepository {

    private final Map<String, DecisionPolicy> policies;

    public DecisionPolicyRepository(DecisionConfiguration configuration) {
        this.policies = buildFrom(configuration);
    }

    public Optional<DecisionPolicy> findByName(String name) {
        return Optional.ofNullable(policies.get(name));
    }

    public Map<String, DecisionPolicy> findAll() {
        return Map.copyOf(policies);
    }

    private Map<String, DecisionPolicy> buildFrom(DecisionConfiguration c) {
        Map<String, DecisionPolicy> map = new LinkedHashMap<>();
        map.put("minPredictionConfidence", new DecisionPolicy("minPredictionConfidence",
                c.getMinPredictionConfidence(), true, "Minimum Prediction Confidence required for a context to be considered decision-ready."));
        map.put("maxHintCount", new DecisionPolicy("maxHintCount",
                c.getMaxHintCount(), true, "Maximum Hint Count before hint dependency is flagged."));
        map.put("maxDifficultyIncrease", new DecisionPolicy("maxDifficultyIncrease",
                c.getMaxDifficultyIncrease(), true, "Maximum Difficulty Increase allowed in a single step (difficulty levels)."));
        map.put("revisionThreshold", new DecisionPolicy("revisionThreshold",
                c.getRevisionThreshold(), true, "Mastery score below which a revision/recap is warranted."));
        map.put("quizRetryLimit", new DecisionPolicy("quizRetryLimit",
                c.getQuizRetryLimit(), true, "Maximum Quiz Retry attempts."));
        map.put("maxConsecutiveDifficultQuestions", new DecisionPolicy("maxConsecutiveDifficultQuestions",
                c.getMaxConsecutiveDifficultQuestions(), true, "Maximum Consecutive Difficult Questions before easing off."));
        map.put("minConsistencyScore", new DecisionPolicy("minConsistencyScore",
                c.getMinConsistencyScore(), true, "Minimum Consistency Score below which a ConsistencyRule fires."));
        map.put("weakRetentionThreshold", new DecisionPolicy("weakRetentionThreshold",
                c.getWeakRetentionThreshold(), true, "Retention Score below which a WeakRetentionRule fires."));
        map.put("highMasteryThreshold", new DecisionPolicy("highMasteryThreshold",
                c.getHighMasteryThreshold(), true, "Mastery score at/above which a HighMasteryRule fires."));
        return map;
    }
}
