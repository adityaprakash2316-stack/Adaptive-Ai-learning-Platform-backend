package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.RawMaterials;
import com.smart.tutor.decisioncontext.SessionSnapshot;
import com.smart.tutor.prediction.PredictionResponse;

public final class DecisionIntelligenceTestFixtures {

    private DecisionIntelligenceTestFixtures() {
    }

    public static DecisionContext contextFor(Long studentId, double mastery, double predictionConfidence) {
        PredictionResponse prediction = new PredictionResponse();
        prediction.setStudentId(studentId);
        prediction.setMastery(mastery);
        prediction.setConfidence(predictionConfidence);
        prediction.setConfusion(0.2);
        prediction.setDifficulty(0.5);
        prediction.setHintLevel(1.0);

        SessionSnapshot session = new SessionSnapshot(1L, 10L, null, 1, 2, 0);

        RawMaterials raw = new RawMaterials(studentId, session, null, prediction, null, null, null, null,
                java.util.List.of(), java.util.Map.of(), java.util.Map.of());

        return new DecisionContextFactory().create(raw);
    }
}
