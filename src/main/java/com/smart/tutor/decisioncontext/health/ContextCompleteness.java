package com.smart.tutor.decisioncontext.health;

import com.smart.tutor.decisioncontext.DecisionContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Context Completeness (Chapter 9A production hardening -- Context
 * Health Engine).
 *
 * "Detect missing context" as a standalone, reusable measurement rather
 * than folded into {@link ContextHealthService} directly, so it can be
 * unit tested and read on its own (an audit dashboard may want just the
 * completeness ratio without the rest of a health report).
 *
 * Deliberately checks the same eight components {@link
 * com.smart.tutor.decisioncontext.DecisionValidator} already flags as
 * missing/warning-level findings -- this class does not re-decide what
 * "missing" means, it turns DecisionValidator's existing per-field
 * checks into one aggregate ratio and a plain list of names.
 */
public record ContextCompleteness(int totalComponents, int presentComponents,
                                   List<String> missingComponents, double completenessRatio) {

    public static ContextCompleteness of(DecisionContext context) {
        List<String> missing = new ArrayList<>();
        checkPresent(context.getPrediction() != null, "prediction", missing);
        checkPresent(context.getExplanation() != null, "explanation", missing);
        checkPresent(context.getLearningProfile() != null, "learningProfile", missing);
        checkPresent(context.getMemoryContext() != null, "memoryContext", missing);
        checkPresent(context.getKnowledgeGraph() != null && context.getKnowledgeGraph().currentConceptId() != null,
                "knowledgeGraph", missing);
        checkPresent(context.getBehaviorTimeline() != null && !context.getBehaviorTimeline().isEmpty(),
                "behaviorTimeline", missing);
        checkPresent(context.getFeatureSummary() != null && !context.getFeatureSummary().isEmpty(),
                "featureSummary", missing);
        checkPresent(context.getSession() != null, "session", missing);

        int total = 8;
        int present = total - missing.size();
        double ratio = total == 0 ? 1.0 : (double) present / total;
        return new ContextCompleteness(total, present, List.copyOf(missing), ratio);
    }

    private static void checkPresent(boolean present, String name, List<String> missing) {
        if (!present) missing.add(name);
    }
}
