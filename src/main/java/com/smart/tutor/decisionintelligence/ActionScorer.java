package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.rule.RuleEvaluationReport;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class ActionScorer {

    public List<CandidateActionScore> score(List<DecisionFactor> factors, RuleEvaluationReport ruleReport) {
        Objects.requireNonNull(factors, "factors");
        Objects.requireNonNull(ruleReport, "ruleReport");

        Map<String, Double> f = factors.stream()
                .collect(Collectors.toMap(DecisionFactor::name, DecisionFactor::value));
        List<String> satisfied = ruleReport.satisfiedRuleNames();
        List<String> failed = ruleReport.failedRuleNames();

        double mastery = f.getOrDefault("masteryLevel", 0.5);
        double confidence = f.getOrDefault("predictionConfidence", 0.5);
        double hintDependency = f.getOrDefault("hintDependency", 0.0);
        double retention = f.getOrDefault("retentionScore", 0.5);
        double masteryTrend = f.getOrDefault("masteryTrend", 0.5);
        double consistency = f.getOrDefault("consistencyScore", 0.5);
        double ruleRatio = f.getOrDefault("ruleSatisfactionRatio", 1.0);

        List<CandidateActionScore> candidates = new ArrayList<>();

        candidates.add(build(TutoringAction.ADVANCE_NEXT_CONCEPT,
                mastery * 0.4 + confidence * 0.2 + masteryTrend * 0.2 + (1 - hintDependency) * 0.2,
                satisfied.contains("HighMasteryRule") ? 0.15 : 0.0,
                "Mastery " + pct(mastery) + ", trend " + pct(masteryTrend)));

        candidates.add(build(TutoringAction.REINFORCE_CURRENT_CONCEPT,
                clampPeak(mastery, 0.6),
                0.0,
                "Mastery " + pct(mastery) + " is mid-range, not yet ready to advance or in need of remediation"));

        candidates.add(build(TutoringAction.REDUCE_DIFFICULTY,
                (1 - mastery) * 0.5 + (1 - confidence) * 0.3 + hintDependency * 0.2,
                0.0,
                "Mastery " + pct(mastery) + ", prediction confidence " + pct(confidence)));

        candidates.add(build(TutoringAction.INCREASE_CHALLENGE,
                mastery * 0.5 + consistency * 0.3 + masteryTrend * 0.2,
                satisfied.contains("HighMasteryRule") ? 0.1 : 0.0,
                "Mastery " + pct(mastery) + ", consistency " + pct(consistency)));

        candidates.add(build(TutoringAction.PROVIDE_HINT_SUPPORT,
                hintDependency * 0.4 + (1 - mastery) * 0.3 + (1 - confidence) * 0.3,
                failed.contains("HintDependencyRule") ? 0.15 : 0.0,
                "Hint dependency " + pct(hintDependency)));

        candidates.add(build(TutoringAction.TRIGGER_REVISION,
                (1 - retention) * 0.5 + (1 - mastery) * 0.3,
                (failed.contains("RevisionRule") ? 0.15 : 0.0) + (failed.contains("WeakRetentionRule") ? 0.15 : 0.0),
                "Retention " + pct(retention) + ", mastery " + pct(mastery)));

        candidates.add(build(TutoringAction.ESCALATE_TO_HUMAN,
                (1 - ruleRatio) * 0.5 + (1 - confidence) * 0.3 + hintDependency * 0.2,
                failed.contains("LowConfidenceRule") ? 0.1 : 0.0,
                (ruleReport.failedCount()) + " of " + ruleReport.results().size() + " rules flagged a concern"));

        return candidates.stream()
                .sorted(Comparator.comparingDouble(CandidateActionScore::score).reversed())
                .toList();
    }

    private static CandidateActionScore build(TutoringAction action, double baseScore, double ruleBonus, String reason) {
        double total = Math.max(0.0, Math.min(1.0, baseScore + ruleBonus));
        return new CandidateActionScore(action, total, List.of(reason));
    }

    private static double clampPeak(double value, double peakAt) {
        return Math.max(0.0, 1.0 - Math.abs(value - peakAt) * 1.5);
    }

    private static String pct(double value) {
        return Math.round(value * 100) + "%";
    }
}
