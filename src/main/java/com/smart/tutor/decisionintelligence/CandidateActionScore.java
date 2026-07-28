package com.smart.tutor.decisionintelligence;

import java.util.List;
import java.util.Objects;

public record CandidateActionScore(TutoringAction action, double score, List<String> supportingReasons) {

    public CandidateActionScore {
        Objects.requireNonNull(action, "action");
        score = Math.max(0.0, Math.min(1.0, score));
        supportingReasons = supportingReasons == null ? List.of() : List.copyOf(supportingReasons);
    }
}
