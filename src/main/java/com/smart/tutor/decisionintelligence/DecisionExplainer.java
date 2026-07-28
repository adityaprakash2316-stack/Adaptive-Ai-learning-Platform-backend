package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.rule.RuleEvaluationReport;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class DecisionExplainer {

    public DecisionExplanation explain(TutoringAction chosen, List<DecisionFactor> factors,
                                        RuleEvaluationReport ruleReport, List<CandidateActionScore> ranked) {
        Objects.requireNonNull(chosen, "chosen");
        Objects.requireNonNull(factors, "factors");
        Objects.requireNonNull(ruleReport, "ruleReport");
        Objects.requireNonNull(ranked, "ranked");

        List<String> dominant = factors.stream()
                .sorted(Comparator.comparingDouble(DecisionFactor::contribution).reversed())
                .limit(3)
                .map(f -> f.name() + " (" + Math.round(f.value() * 100) + "%)")
                .toList();

        CandidateActionScore top = ranked.get(0);
        String summary = "Chose " + chosen + " with score " + Math.round(top.score() * 100)
                + "%, driven mainly by " + String.join(", ", dominant) + ".";

        return new DecisionExplanation(summary, ruleReport.satisfiedRuleNames(), ruleReport.failedRuleNames(),
                dominant, summary, false);
    }
}
