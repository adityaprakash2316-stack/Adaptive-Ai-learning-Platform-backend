package com.smart.tutor.decisionintelligence;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record Decision(String decisionId, Long studentId, TutoringAction chosenAction,
                        DecisionConfidence confidence, List<CandidateActionScore> alternatives,
                        List<DecisionFactor> factors, DecisionExplanation explanation, LocalDateTime generatedAt) {

    public Decision {
        Objects.requireNonNull(decisionId, "decisionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(chosenAction, "chosenAction");
        Objects.requireNonNull(confidence, "confidence");
        alternatives = alternatives == null ? List.of() : List.copyOf(alternatives);
        factors = factors == null ? List.of() : List.copyOf(factors);
        Objects.requireNonNull(explanation, "explanation");
        Objects.requireNonNull(generatedAt, "generatedAt");
    }
}
