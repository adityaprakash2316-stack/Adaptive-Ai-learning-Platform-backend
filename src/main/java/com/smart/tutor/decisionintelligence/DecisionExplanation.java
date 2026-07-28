package com.smart.tutor.decisionintelligence;

import java.util.List;
import java.util.Objects;

public record DecisionExplanation(String summary, List<String> satisfiedRules, List<String> failedRules,
                                   List<String> dominantFactors, String narrative, boolean aiGenerated) {

    public DecisionExplanation {
        Objects.requireNonNull(summary, "summary");
        satisfiedRules = satisfiedRules == null ? List.of() : List.copyOf(satisfiedRules);
        failedRules = failedRules == null ? List.of() : List.copyOf(failedRules);
        dominantFactors = dominantFactors == null ? List.of() : List.copyOf(dominantFactors);
        Objects.requireNonNull(narrative, "narrative");
    }
}
