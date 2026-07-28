package com.smart.tutor.decisionintelligence.agent;

import com.smart.tutor.decisionintelligence.CandidateActionScore;
import com.smart.tutor.decisionintelligence.DecisionConfidence;
import com.smart.tutor.decisionintelligence.DecisionExplanation;
import com.smart.tutor.decisionintelligence.TutoringAction;

import java.util.List;
import java.util.Objects;

public record DecisionNarrativeAgentInput(Long studentId, TutoringAction chosenAction,
                                           DecisionConfidence confidence, DecisionExplanation explanation,
                                           List<CandidateActionScore> alternatives) {

    public DecisionNarrativeAgentInput {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(chosenAction, "chosenAction");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(explanation, "explanation");
        alternatives = alternatives == null ? List.of() : List.copyOf(alternatives);
    }
}
