package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.rule.DecisionRuleEngine;
import com.smart.tutor.decisioncontext.rule.RuleEvaluationReport;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Component
public class DecisionIntelligenceEngine {

    private final DecisionRuleEngine ruleEngine;
    private final DecisionFactorAnalyzer factorAnalyzer;
    private final ActionScorer actionScorer;
    private final DecisionConfidenceScorer confidenceScorer;
    private final DecisionExplainer explainer;

    public DecisionIntelligenceEngine(DecisionRuleEngine ruleEngine, DecisionFactorAnalyzer factorAnalyzer,
                                       ActionScorer actionScorer, DecisionConfidenceScorer confidenceScorer,
                                       DecisionExplainer explainer) {
        this.ruleEngine = ruleEngine;
        this.factorAnalyzer = factorAnalyzer;
        this.actionScorer = actionScorer;
        this.confidenceScorer = confidenceScorer;
        this.explainer = explainer;
    }

    public Decision decide(DecisionContext context) {
        Objects.requireNonNull(context, "context");

        RuleEvaluationReport ruleReport = ruleEngine.evaluate(context);
        List<DecisionFactor> factors = factorAnalyzer.analyze(context, ruleReport);
        List<CandidateActionScore> ranked = actionScorer.score(factors, ruleReport);
        DecisionConfidence confidence = confidenceScorer.score(context, ranked);
        TutoringAction chosen = ranked.get(0).action();
        DecisionExplanation explanation = explainer.explain(chosen, factors, ruleReport, ranked);

        return new Decision(UUID.randomUUID().toString(), context.getStudentId(), chosen, confidence,
                ranked.subList(1, ranked.size()), factors, explanation, LocalDateTime.now());
    }
}
