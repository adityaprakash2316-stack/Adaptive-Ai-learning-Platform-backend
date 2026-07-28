package com.smart.tutor.knowledgegap;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class WeakConceptAnalyzer {

    public Result analyze(KnowledgeGapContext context) {
        Objects.requireNonNull(context, "context");

        double averageAccuracy = context.interactions().stream()
                .mapToDouble(KnowledgeGapContext.InteractionSnapshot::accuracyScore)
                .average().orElse(1.0);

        List<KnowledgeGap> items = new ArrayList<>();
        for (String weakConcept : context.weakConcepts()) {
            double reinforcementScore = 0.5 + Math.max(0.0, (0.6 - averageAccuracy));
            if (context.recommendationWeakTopics().contains(weakConcept)) {
                reinforcementScore += 0.15;
            }
            items.add(KnowledgeGap.of(KnowledgeGap.Type.WEAK_CONCEPT, weakConcept, null,
                    KnowledgeGapScore.of(reinforcementScore), KnowledgeGapConfidence.of(0.7),
                    "Concept ranked for reinforcement based on recorded weak-area history."));
        }

        items = items.stream()
                .sorted(Comparator.comparingDouble((KnowledgeGap gap) -> gap.severity().value()).reversed())
                .toList();

        double confidenceValue = context.weakConcepts().isEmpty() ? 0.3 : 0.7;
        return new Result(items, KnowledgeGapConfidence.of(confidenceValue));
    }

    public record Result(List<KnowledgeGap> items, KnowledgeGapConfidence confidence) {
        public Result {
            items = items == null ? List.of() : List.copyOf(items);
            Objects.requireNonNull(confidence, "confidence");
        }
    }
}
