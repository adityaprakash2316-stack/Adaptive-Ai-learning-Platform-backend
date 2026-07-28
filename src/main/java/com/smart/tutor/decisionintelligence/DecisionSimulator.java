package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.health.ContextHealthService;
import com.smart.tutor.decisioncontext.rule.DecisionRuleEngine;
import com.smart.tutor.decisioncontext.rule.RuleEvaluationReport;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Component
public class DecisionSimulator {

    private final DecisionRuleEngine ruleEngine;
    private final DecisionFactorAnalyzer factorAnalyzer;
    private final ActionScorer actionScorer;
    private final DecisionConfidenceScorer confidenceScorer;
    private final DecisionExplainer explainer;
    private final ContextHealthService contextHealthService;

    public DecisionSimulator(DecisionRuleEngine ruleEngine, DecisionFactorAnalyzer factorAnalyzer,
                              ActionScorer actionScorer, DecisionConfidenceScorer confidenceScorer,
                              DecisionExplainer explainer, ContextHealthService contextHealthService) {
        this.ruleEngine = ruleEngine;
        this.factorAnalyzer = factorAnalyzer;
        this.actionScorer = actionScorer;
        this.confidenceScorer = confidenceScorer;
        this.explainer = explainer;
        this.contextHealthService = contextHealthService;
    }

    public Decision simulate(DecisionContext baseContext, Map<String, Double> factorOverrides) {
        Objects.requireNonNull(baseContext, "baseContext");
        Map<String, Double> overrides = factorOverrides == null ? Map.of() : factorOverrides;

        RuleEvaluationReport ruleReport = ruleEngine.evaluate(baseContext);
        List<DecisionFactor> baseFactors = factorAnalyzer.analyze(baseContext, ruleReport);
        List<DecisionFactor> factors = baseFactors.stream()
                .map(f -> overrides.containsKey(f.name())
                        ? new DecisionFactor(f.name(), overrides.get(f.name()), f.weight(), f.source() + " (simulated)")
                        : f)
                .toList();

        List<CandidateActionScore> ranked = actionScorer.score(factors, ruleReport);

        double completeness = contextHealthService.evaluate(baseContext).completeness().completenessRatio();
        double predictionConfidence = overrides.getOrDefault("predictionConfidence", baseContext.getPredictionConfidence());
        DecisionConfidence confidence = confidenceScorer.score(completeness, predictionConfidence, ranked);

        TutoringAction chosen = ranked.get(0).action();
        DecisionExplanation explanation = explainer.explain(chosen, factors, ruleReport, ranked);

        return new Decision(UUID.randomUUID().toString(), baseContext.getStudentId(), chosen, confidence,
                ranked.subList(1, ranked.size()), factors, explanation, LocalDateTime.now());
    }
}
