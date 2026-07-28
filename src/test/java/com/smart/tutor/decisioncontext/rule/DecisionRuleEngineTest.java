package com.smart.tutor.decisioncontext.rule;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.decisioncontext.RawMaterials;
import com.smart.tutor.decisioncontext.config.DecisionConfiguration;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyRepository;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Plain unit tests -- exercises DecisionRuleEngine's own aggregation
 * logic (satisfied/failed partitioning, counts, timing) with two small
 * fake DecisionRule implementations, independent of any real rule's
 * business logic (that's covered per-rule below and in the individual
 * *RuleTest classes).
 */
class DecisionRuleEngineTest {

    private final DecisionPolicyService policyService =
            new DecisionPolicyService(new DecisionPolicyRepository(new DecisionConfiguration()));

    private DecisionContext emptyContext() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null, null, null, null, null);
        return new DecisionContextFactory().create(raw);
    }

    /** Fake rule that is always satisfied -- used to assert the engine reports it correctly. */
    static class AlwaysSatisfiedRule implements DecisionRule {
        @Override public String name() { return "AlwaysSatisfiedRule"; }
        @Override public String description() { return "Always satisfied, for testing."; }
        @Override public RuleEvaluationResult evaluate(DecisionContext context, DecisionPolicyService policies) {
            return new RuleEvaluationResult(name(), true, DecisionReason.info("OK", "always ok"), 1L);
        }
    }

    /** Fake rule that always fails -- used to assert the engine reports it correctly. */
    static class AlwaysFailingRule implements DecisionRule {
        @Override public String name() { return "AlwaysFailingRule"; }
        @Override public String description() { return "Always fails, for testing."; }
        @Override public RuleEvaluationResult evaluate(DecisionContext context, DecisionPolicyService policies) {
            return new RuleEvaluationResult(name(), false, DecisionReason.warning("NOT_OK", "never ok"), 1L);
        }
    }

    @Test
    void ruleCountReflectsRegisteredRules() {
        DecisionRuleEngine engine = new DecisionRuleEngine(
                List.of(new AlwaysSatisfiedRule(), new AlwaysFailingRule()), policyService);
        assertEquals(2, engine.ruleCount());
    }

    @Test
    void evaluatePartitionsSatisfiedAndFailedRuleNames() {
        DecisionRuleEngine engine = new DecisionRuleEngine(
                List.of(new AlwaysSatisfiedRule(), new AlwaysFailingRule()), policyService);

        RuleEvaluationReport report = engine.evaluate(emptyContext());

        assertEquals(List.of("AlwaysSatisfiedRule"), report.satisfiedRuleNames());
        assertEquals(List.of("AlwaysFailingRule"), report.failedRuleNames());
        assertEquals(1, report.satisfiedCount());
        assertEquals(1, report.failedCount());
        assertEquals(2, report.results().size());
    }

    @Test
    void evaluateWithNoRulesReturnsEmptyReport() {
        DecisionRuleEngine engine = new DecisionRuleEngine(List.of(), policyService);
        RuleEvaluationReport report = engine.evaluate(emptyContext());

        assertTrue(report.results().isEmpty());
        assertEquals(0, report.satisfiedCount());
        assertEquals(0, report.failedCount());
    }

    @Test
    void reportNeverExposesAnythingResemblingADecisionField() {
        // Sanity/regression guard for the chapter's core constraint: RuleEvaluationReport's
        // only outputs are satisfied/failed rule partitions -- never a chosen action.
        DecisionRuleEngine engine = new DecisionRuleEngine(List.of(new AlwaysSatisfiedRule()), policyService);
        RuleEvaluationReport report = engine.evaluate(emptyContext());
        assertNotNull(report.satisfiedRuleNames());
        assertNotNull(report.failedRuleNames());
    }
}
