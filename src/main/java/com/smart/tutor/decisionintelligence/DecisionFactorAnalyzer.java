package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.rule.RuleEvaluationReport;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class DecisionFactorAnalyzer {

    public List<DecisionFactor> analyze(DecisionContext context, RuleEvaluationReport ruleReport) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(ruleReport, "ruleReport");

        double mastery = context.getPrediction() != null ? context.getPrediction().getMastery() : 0.5;
        double predictionConfidence = context.getPrediction() != null ? context.getPredictionConfidence() : 0.5;
        double hintDependency = orDefault(context.getHintDependency(), 0.0);
        double retention = orDefault(context.getRetentionScore(), 0.5);
        double masteryTrend = orDefault(context.getMasteryTrend(), 0.5);
        double consistency = orDefault(context.getConsistencyScore(), 0.5);
        double ruleSatisfactionRatio = ruleReport.results().isEmpty()
                ? 1.0 : (double) ruleReport.satisfiedCount() / ruleReport.results().size();

        return List.of(
                new DecisionFactor("masteryLevel", mastery, 0.25, "prediction"),
                new DecisionFactor("predictionConfidence", predictionConfidence, 0.15, "prediction"),
                new DecisionFactor("hintDependency", hintDependency, 0.15, "learningProfile"),
                new DecisionFactor("retentionScore", retention, 0.15, "learningProfile"),
                new DecisionFactor("masteryTrend", masteryTrend, 0.10, "learningProfile"),
                new DecisionFactor("consistencyScore", consistency, 0.05, "learningProfile"),
                new DecisionFactor("ruleSatisfactionRatio", ruleSatisfactionRatio, 0.15, "ruleEngine")
        );
    }

    private static double orDefault(Double value, double fallback) {
        return value == null ? fallback : value;
    }
}
