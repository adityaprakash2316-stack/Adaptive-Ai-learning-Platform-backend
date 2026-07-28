package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyRepository;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;
import com.smart.tutor.decisioncontext.rule.DecisionRuleEngine;
import com.smart.tutor.decisioncontext.rule.HighMasteryRule;
import com.smart.tutor.decisioncontext.rule.RuleEvaluationReport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class DecisionFactorAnalyzerTest {

    @Mock private DecisionPolicyRepository policyRepository;

    private final DecisionFactorAnalyzer analyzer = new DecisionFactorAnalyzer();

    @Test
    void extractsFactorsFromPredictionAndRules() {
        DecisionContext context = DecisionIntelligenceTestFixtures.contextFor(1L, 0.9, 0.8);
        DecisionPolicyService policyService = new DecisionPolicyService(policyRepository);
        DecisionRuleEngine ruleEngine = new DecisionRuleEngine(List.of(new HighMasteryRule()), policyService);
        RuleEvaluationReport report = ruleEngine.evaluate(context);

        List<DecisionFactor> factors = analyzer.analyze(context, report);

        assertThat(factors).extracting(DecisionFactor::name).contains("masteryLevel", "predictionConfidence",
                "ruleSatisfactionRatio");
        DecisionFactor mastery = factors.stream().filter(f -> f.name().equals("masteryLevel")).findFirst().orElseThrow();
        assertThat(mastery.value()).isEqualTo(0.9);
    }
}
