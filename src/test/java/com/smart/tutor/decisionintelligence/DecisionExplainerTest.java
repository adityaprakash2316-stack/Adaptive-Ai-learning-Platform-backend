package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.decisioncontext.rule.RuleEvaluationReport;
import com.smart.tutor.decisioncontext.rule.RuleEvaluationResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DecisionExplainerTest {

    private final DecisionExplainer explainer = new DecisionExplainer();

    @Test
    void buildsExplanationFromTopCandidateAndRules() {
        List<DecisionFactor> factors = List.of(
                new DecisionFactor("masteryLevel", 0.9, 0.25, "prediction"),
                new DecisionFactor("predictionConfidence", 0.8, 0.15, "prediction"));
        RuleEvaluationReport report = new RuleEvaluationReport(List.of(
                new RuleEvaluationResult("HighMasteryRule", true, DecisionReason.info("HIGH_MASTERY", "high"), 0),
                new RuleEvaluationResult("LowConfidenceRule", false, DecisionReason.warning("LOW_CONFIDENCE", "low"), 0)
        ), 0);
        List<CandidateActionScore> ranked = List.of(
                new CandidateActionScore(TutoringAction.ADVANCE_NEXT_CONCEPT, 0.9, List.of("high mastery")),
                new CandidateActionScore(TutoringAction.REINFORCE_CURRENT_CONCEPT, 0.4, List.of("mid mastery")));

        DecisionExplanation explanation = explainer.explain(TutoringAction.ADVANCE_NEXT_CONCEPT, factors, report, ranked);

        assertThat(explanation.satisfiedRules()).containsExactly("HighMasteryRule");
        assertThat(explanation.failedRules()).containsExactly("LowConfidenceRule");
        assertThat(explanation.summary()).contains("ADVANCE_NEXT_CONCEPT");
        assertThat(explanation.aiGenerated()).isFalse();
    }
}
