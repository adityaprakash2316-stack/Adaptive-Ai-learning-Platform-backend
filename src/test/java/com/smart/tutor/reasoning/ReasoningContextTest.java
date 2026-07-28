package com.smart.tutor.reasoning;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.KnowledgeGraphSummary;
import com.smart.tutor.decisioncontext.RawMaterials;
import com.smart.tutor.decisioncontext.SessionSnapshot;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.prediction.PredictionResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ReasoningContextTest {

    private final DecisionContextFactory factory = new DecisionContextFactory();

    @Test
    void extractsFromEmptyDecisionContextWithoutError() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null, null, null, null, null);
        DecisionContext context = factory.create(raw);

        ReasoningContext rc = ReasoningContext.from(context);

        assertEquals(1L, rc.studentId());
        assertNull(rc.sessionId());
        assertNull(rc.masteryScore());
        assertNull(rc.predictionConfidence());
        assertFalse(rc.hasExplanation());
        assertFalse(rc.hasLearningProfile());
        assertFalse(rc.hasMemoryContext());
        assertFalse(rc.knowledgeGraphPresent());
        assertFalse(rc.prerequisitesSatisfied());
        assertEquals(0, rc.behaviorTimelineSize());
        assertEquals(0, rc.featureSummarySize());
        assertNotNull(rc.generatedAt());
    }

    @Test
    void extractsPopulatedFieldsFromFullDecisionContext() {
        PredictionResponse prediction = new PredictionResponse();
        prediction.setRequestId("req-1");
        prediction.setConfidence(0.8);
        prediction.setMastery(0.7);
        prediction.setDifficulty(0.5);

        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setMasteryTrend(0.2);
        profile.setPersistenceScore(0.6);

        SessionSnapshot session = new SessionSnapshot(9L, 5L, TutoringSession.Status.ACTIVE, 2, 3, 0);
        KnowledgeGraphSummary kg = new KnowledgeGraphSummary(5L, "Fractions", true, null, List.of(), List.of());

        RawMaterials raw = new RawMaterials(1L, session, null, prediction, null, profile, null,
                kg, null, Map.of("hintUsage", 0.3), null);
        DecisionContext context = factory.create(raw);

        ReasoningContext rc = ReasoningContext.from(context);

        assertEquals(1L, rc.studentId());
        assertEquals(9L, rc.sessionId());
        assertEquals(0.7, rc.masteryScore(), 1e-9);
        assertEquals(0.8, rc.predictionConfidence(), 1e-9);
        assertTrue(rc.hasLearningProfile());
        assertTrue(rc.knowledgeGraphPresent());
        assertTrue(rc.prerequisitesSatisfied());
        assertEquals(5L, rc.currentConceptId());
        assertEquals(2, rc.hintLevel());
        assertEquals(3, rc.attemptCount());
        assertEquals(0.2, rc.masteryTrend(), 1e-9);
        assertEquals(0.6, rc.consistencyScore(), 1e-9);
    }
}
