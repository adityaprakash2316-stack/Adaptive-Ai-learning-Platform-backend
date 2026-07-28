package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.health.ContextHealthService;
import com.smart.tutor.decisioncontext.health.ContextIntegrityValidator;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyRepository;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;
import com.smart.tutor.decisioncontext.rule.DecisionRule;
import com.smart.tutor.decisioncontext.rule.DecisionRuleEngine;
import com.smart.tutor.decisioncontext.rule.HighMasteryRule;
import com.smart.tutor.decisioncontext.rule.HintDependencyRule;
import com.smart.tutor.decisioncontext.rule.LowConfidenceRule;
import com.smart.tutor.decisioncontext.rule.RevisionRule;
import com.smart.tutor.decisioncontext.rule.WeakRetentionRule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class DecisionIntelligenceEngineTest {

    @Mock private DecisionPolicyRepository policyRepository;

    private DecisionIntelligenceEngine buildEngine() {
        DecisionPolicyService policyService = new DecisionPolicyService(policyRepository);
        List<DecisionRule> rules = List.of(new HighMasteryRule(), new HintDependencyRule(), new LowConfidenceRule(),
                new RevisionRule(), new WeakRetentionRule());
        DecisionRuleEngine ruleEngine = new DecisionRuleEngine(rules, policyService);
        ContextHealthService healthService = new ContextHealthService(new ContextIntegrityValidator(30), 30);

        return new DecisionIntelligenceEngine(ruleEngine, new DecisionFactorAnalyzer(), new ActionScorer(),
                new DecisionConfidenceScorer(healthService), new DecisionExplainer());
    }

    @Test
    void highMasteryContextAdvancesConcept() {
        DecisionContext context = DecisionIntelligenceTestFixtures.contextFor(1L, 0.95, 0.9);
        Decision decision = buildEngine().decide(context);

        assertThat(decision.chosenAction()).isEqualTo(TutoringAction.ADVANCE_NEXT_CONCEPT);
        assertThat(decision.confidence().score()).isGreaterThan(0.0);
        assertThat(decision.alternatives()).hasSize(6);
        assertThat(decision.explanation().satisfiedRules()).contains("HighMasteryRule");
    }

    @Test
    void lowMasteryLowConfidenceDoesNotAdvance() {
        DecisionContext context = DecisionIntelligenceTestFixtures.contextFor(2L, 0.1, 0.2);
        Decision decision = buildEngine().decide(context);

        assertThat(decision.chosenAction()).isNotEqualTo(TutoringAction.ADVANCE_NEXT_CONCEPT);
        assertThat(decision.explanation().failedRules()).isNotEmpty();
    }

    @Test
    void simulatorProducesDifferentDecisionUnderOverride() {
        DecisionPolicyService policyService = new DecisionPolicyService(policyRepository);
        List<DecisionRule> rules = List.of(new HighMasteryRule(), new HintDependencyRule(), new LowConfidenceRule(),
                new RevisionRule(), new WeakRetentionRule());
        DecisionRuleEngine ruleEngine = new DecisionRuleEngine(rules, policyService);
        ContextHealthService healthService = new ContextHealthService(new ContextIntegrityValidator(30), 30);
        DecisionFactorAnalyzer factorAnalyzer = new DecisionFactorAnalyzer();
        ActionScorer actionScorer = new ActionScorer();
        DecisionConfidenceScorer confidenceScorer = new DecisionConfidenceScorer(healthService);
        DecisionExplainer explainer = new DecisionExplainer();

        DecisionSimulator simulator = new DecisionSimulator(ruleEngine, factorAnalyzer, actionScorer,
                confidenceScorer, explainer, healthService);

        DecisionContext context = DecisionIntelligenceTestFixtures.contextFor(3L, 0.5, 0.5);
        Decision baseline = simulator.simulate(context, java.util.Map.of());
        Decision simulated = simulator.simulate(context, java.util.Map.of("masteryLevel", 0.98, "masteryTrend", 0.98));

        assertThat(simulated.chosenAction()).isEqualTo(TutoringAction.ADVANCE_NEXT_CONCEPT);
        assertThat(baseline.decisionId()).isNotEqualTo(simulated.decisionId());
    }
}
