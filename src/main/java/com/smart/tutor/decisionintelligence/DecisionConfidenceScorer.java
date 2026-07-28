package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.health.ContextHealthReport;
import com.smart.tutor.decisioncontext.health.ContextHealthService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class DecisionConfidenceScorer {

    private final ContextHealthService contextHealthService;

    public DecisionConfidenceScorer(ContextHealthService contextHealthService) {
        this.contextHealthService = contextHealthService;
    }

    public DecisionConfidence score(DecisionContext context, List<CandidateActionScore> rankedCandidates) {
        Objects.requireNonNull(context, "context");
        ContextHealthReport health = contextHealthService.evaluate(context);
        return score(health.completeness().completenessRatio(), context.getPredictionConfidence(), rankedCandidates);
    }

    public DecisionConfidence score(double contextCompleteness, double predictionConfidence,
                                     List<CandidateActionScore> rankedCandidates) {
        Objects.requireNonNull(rankedCandidates, "rankedCandidates");
        if (rankedCandidates.isEmpty()) {
            throw new IllegalArgumentException("rankedCandidates must not be empty");
        }

        double topScore = rankedCandidates.get(0).score();
        double runnerUpScore = rankedCandidates.size() > 1 ? rankedCandidates.get(1).score() : 0.0;
        double margin = Math.max(0.0, topScore - runnerUpScore);

        double overall = (topScore * 0.4) + (contextCompleteness * 0.3) + (predictionConfidence * 0.2) + (margin * 0.1);

        return new DecisionConfidence(overall, DecisionConfidence.bandFor(overall), contextCompleteness, margin,
                predictionConfidence);
    }
}
