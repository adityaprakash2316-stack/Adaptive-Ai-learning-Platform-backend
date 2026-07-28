package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.rule.RuleEvaluationReport;
import com.smart.tutor.decisioncontext.rule.RuleEvaluationResult;
import com.smart.tutor.decisioncontext.DecisionReason;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ActionScorerTest {

    private final ActionScorer scorer = new ActionScorer();

    @Test
    void highMasteryFavorsAdvanceOverReduceDifficulty() {
        List<DecisionFactor> factors = List.of(
                new DecisionFactor("masteryLevel", 0.95, 0.25, "prediction"),
                new DecisionFactor("predictionConfidence", 0.9, 0.15, "prediction"),
                new DecisionFactor("hintDependency", 0.1, 0.15, "learningProfile"),
                new DecisionFactor("retentionScore", 0.9, 0.15, "learningProfile"),
                new DecisionFactor("masteryTrend", 0.9, 0.10, "learningProfile"),
                new DecisionFactor("consistencyScore", 0.9, 0.05, "learningProfile"),
                new DecisionFactor("ruleSatisfactionRatio", 1.0, 0.15, "ruleEngine"));
        RuleEvaluationReport report = new RuleEvaluationReport(List.of(
                new RuleEvaluationResult("HighMasteryRule", true, DecisionReason.info("X", "x"), 0)), 0);

        List<CandidateActionScore> ranked = scorer.score(factors, report);

        assertThat(ranked.get(0).action()).isEqualTo(TutoringAction.ADVANCE_NEXT_CONCEPT);
        int advanceRank = indexOf(ranked, TutoringAction.ADVANCE_NEXT_CONCEPT);
        int reduceRank = indexOf(ranked, TutoringAction.REDUCE_DIFFICULTY);
        assertThat(advanceRank).isLessThan(reduceRank);
    }

    @Test
    void lowMasteryAndLowConfidenceFavorsReduceDifficulty() {
        List<DecisionFactor> factors = List.of(
                new DecisionFactor("masteryLevel", 0.1, 0.25, "prediction"),
                new DecisionFactor("predictionConfidence", 0.2, 0.15, "prediction"),
                new DecisionFactor("hintDependency", 0.8, 0.15, "learningProfile"),
                new DecisionFactor("retentionScore", 0.3, 0.15, "learningProfile"),
                new DecisionFactor("masteryTrend", 0.2, 0.10, "learningProfile"),
                new DecisionFactor("consistencyScore", 0.2, 0.05, "learningProfile"),
                new DecisionFactor("ruleSatisfactionRatio", 0.3, 0.15, "ruleEngine"));
        RuleEvaluationReport report = new RuleEvaluationReport(List.of(), 0);

        List<CandidateActionScore> ranked = scorer.score(factors, report);

        assertThat(ranked.get(0).action()).isIn(TutoringAction.REDUCE_DIFFICULTY, TutoringAction.PROVIDE_HINT_SUPPORT,
                TutoringAction.TRIGGER_REVISION, TutoringAction.ESCALATE_TO_HUMAN);
    }

    private static int indexOf(List<CandidateActionScore> ranked, TutoringAction action) {
        for (int i = 0; i < ranked.size(); i++) {
            if (ranked.get(i).action() == action) return i;
        }
        throw new AssertionError("Action not found: " + action);
    }
}
