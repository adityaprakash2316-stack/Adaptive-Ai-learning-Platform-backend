package com.smart.tutor.decisioncontext.health;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.KnowledgeGraphSummary;
import com.smart.tutor.decisioncontext.RawMaterials;
import com.smart.tutor.decisioncontext.SessionSnapshot;
import com.smart.tutor.dto.TimelineDTO;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.prediction.PredictionResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Plain unit tests -- builds real DecisionContext instances via
 * DecisionContextFactory from hand-constructed RawMaterials, same
 * approach as DecisionContextFactoryTest, since DecisionContext has no
 * public constructor.
 */
class ContextCompletenessTest {

    private final DecisionContextFactory factory = new DecisionContextFactory();

    private DecisionContext emptyContext() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null, null, null, null, null);
        return factory.create(raw);
    }

    @Test
    void completelyEmptyContextIsMissingAllEightComponents() {
        ContextCompleteness completeness = ContextCompleteness.of(emptyContext());
        assertEquals(8, completeness.totalComponents());
        assertEquals(0, completeness.presentComponents());
        assertEquals(0.0, completeness.completenessRatio(), 1e-9);
        assertEquals(8, completeness.missingComponents().size());
        assertTrue(completeness.missingComponents().contains("prediction"));
        assertTrue(completeness.missingComponents().contains("session"));
    }

    @Test
    void fullyPopulatedContextHasNoMissingComponents() {
        PredictionResponse prediction = new PredictionResponse();
        prediction.setRequestId("req-1");
        prediction.setConfidence(0.8);
        prediction.setMastery(0.5);
        prediction.setDifficulty(0.5);

        StudentLearningProfile profile = new StudentLearningProfile();
        SessionSnapshot session = new SessionSnapshot(1L, 5L, TutoringSession.Status.ACTIVE, 0, 1, 0);
        KnowledgeGraphSummary kg = new KnowledgeGraphSummary(5L, "Fractions", true, null, List.of(), List.of());

        RawMaterials raw = new RawMaterials(1L, session, new Concept(), prediction, null, profile, null,
                kg, List.of(new TimelineDTO()), Map.of("hintUsage", 0.2), Map.of());
        // explanation and memoryContext are intentionally left null -- see next test.
        DecisionContext context = factory.create(raw);
        ContextCompleteness completeness = ContextCompleteness.of(context);

        assertEquals(6, completeness.presentComponents());
        assertTrue(completeness.missingComponents().contains("explanation"));
        assertTrue(completeness.missingComponents().contains("memoryContext"));
        assertFalse(completeness.missingComponents().contains("prediction"));
        assertFalse(completeness.missingComponents().contains("session"));
        assertFalse(completeness.missingComponents().contains("knowledgeGraph"));
        assertFalse(completeness.missingComponents().contains("featureSummary"));
    }

    @Test
    void knowledgeGraphCountsAsMissingWhenCurrentConceptIdIsNull() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null,
                KnowledgeGraphSummary.empty(null), null, null, null);
        ContextCompleteness completeness = ContextCompleteness.of(factory.create(raw));
        assertTrue(completeness.missingComponents().contains("knowledgeGraph"));
    }

    @Test
    void emptyBehaviorTimelineCountsAsMissing() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null, null, List.of(), null, null);
        ContextCompleteness completeness = ContextCompleteness.of(factory.create(raw));
        assertTrue(completeness.missingComponents().contains("behaviorTimeline"));
    }
}
