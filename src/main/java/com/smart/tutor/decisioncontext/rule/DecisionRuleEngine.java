package com.smart.tutor.decisioncontext.rule;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Decision Rule Engine (Chapter 9A).
 *
 * "Evaluate every DecisionRule. Generate Rule Evaluation Results. Do NOT
 * choose tutoring actions. Only determine which rules are satisfied."
 * Spring constructor-injects every {@link DecisionRule} bean in the
 * application context (each concrete rule class is its own
 * {@code @Component}), so adding rule #7 tomorrow means only adding one
 * new class -- this engine's own source never changes.
 */
@Component
public class DecisionRuleEngine {

    private final List<DecisionRule> rules;
    private final DecisionPolicyService policyService;

    public DecisionRuleEngine(List<DecisionRule> rules, DecisionPolicyService policyService) {
        this.rules = List.copyOf(rules);
        this.policyService = policyService;
    }

    public RuleEvaluationReport evaluate(DecisionContext context) {
        long start = System.nanoTime();
        List<RuleEvaluationResult> results = rules.stream()
                .map(rule -> rule.evaluate(context, policyService))
                .toList();
        return new RuleEvaluationReport(results, System.nanoTime() - start);
    }

    /** How many rule beans are currently registered -- surfaced by DecisionContextMetrics. */
    public int ruleCount() {
        return rules.size();
    }
}
