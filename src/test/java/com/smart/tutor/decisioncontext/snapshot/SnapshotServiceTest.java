package com.smart.tutor.decisioncontext.snapshot;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.KnowledgeGraphSummary;
import com.smart.tutor.decisioncontext.RawMaterials;
import com.smart.tutor.decisioncontext.SessionSnapshot;
import com.smart.tutor.decisioncontext.version.ContextVersion;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.prediction.PredictionResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SnapshotServiceTest {

    private final DecisionContextFactory factory = new DecisionContextFactory();
    private SnapshotRepository repository;
    private SnapshotService service;

    @BeforeEach
    void setUp() {
        repository = mock(SnapshotRepository.class);
        // Repository.save just echoes back whatever was passed in -- SnapshotService's own
        // logic (the summary strings) is what's under test here, not JPA persistence.
        when(repository.save(any(DecisionContextSnapshot.class))).thenAnswer(inv -> inv.getArgument(0));
        service = new SnapshotService(repository);
    }

    private ContextVersion version() {
        return new ContextVersion("9A-context-v1", "9A-schema-v1", LocalDateTime.now(), "9A-v1", "9A-policy-v1", "9A-rules-v1");
    }

    @Test
    void createSnapshotOnEmptyContextProducesNoneSummariesAndPersists() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null, null, null, null, null);
        DecisionContext context = factory.create(raw);
        DecisionContextSnapshot snapshot = service.createSnapshot(context, version());

        assertNotNull(snapshot.getSnapshotId());
        assertEquals(context.getMetadata().getContextId(), snapshot.getContextId());
        assertEquals(1L, snapshot.getStudentId());
        assertEquals("none", snapshot.getPredictionSummary());
        assertEquals("none", snapshot.getPredictionExplanationSummary());
        assertEquals("none", snapshot.getLearningProfileSummary());
        assertEquals("none", snapshot.getMemorySummary());
        assertEquals("none", snapshot.getKnowledgeGraphSummary());
        assertEquals("none", snapshot.getBehaviorSummary());
        assertEquals("{}", snapshot.getFeatureSummaryJson());
        assertTrue(snapshot.getContextVersion().startsWith("9A-context-v1"));
        verify(repository, times(1)).save(any(DecisionContextSnapshot.class));
    }

    @Test
    void createSnapshotOnPopulatedContextRendersEachSummary() {
        PredictionResponse prediction = new PredictionResponse();
        prediction.setRequestId("req-42");
        prediction.setConfidence(0.8);
        prediction.setMastery(0.6);
        prediction.setDifficulty(0.4);
        prediction.setFromCache(true);

        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setLearningStyle("VISUAL");

        SessionSnapshot session = new SessionSnapshot(7L, 5L, TutoringSession.Status.ACTIVE, 1, 2, 0);
        KnowledgeGraphSummary kg = new KnowledgeGraphSummary(5L, "Fractions", true, null, List.of(), List.of());

        RawMaterials raw = new RawMaterials(1L, session, null, prediction, null, profile, null,
                kg, null, Map.of("hintUsage", 0.3), null);
        DecisionContext context = factory.create(raw);
        DecisionContextSnapshot snapshot = service.createSnapshot(context, version());

        assertEquals(7L, snapshot.getSessionId());
        assertTrue(snapshot.getPredictionSummary().contains("requestId=req-42"));
        assertTrue(snapshot.getPredictionSummary().contains("fromCache=true"));
        assertTrue(snapshot.getLearningProfileSummary().contains("learningStyle=VISUAL"));
        assertTrue(snapshot.getKnowledgeGraphSummary().contains("currentConceptId=5"));
        assertTrue(snapshot.getFeatureSummaryJson().contains("hintUsage"));
    }

    @Test
    void createSnapshotIsCalledAgainProducesDistinctSnapshotIds() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null, null, null, null, null);
        DecisionContext context = factory.create(raw);
        DecisionContextSnapshot first = service.createSnapshot(context, version());
        DecisionContextSnapshot second = service.createSnapshot(context, version());
        assertNotEquals(first.getSnapshotId(), second.getSnapshotId());
    }

    @Test
    void findBySnapshotIdDelegatesToRepository() {
        DecisionContextSnapshot expected = mock(DecisionContextSnapshot.class);
        when(repository.findBySnapshotId("abc")).thenReturn(Optional.of(expected));
        Optional<DecisionContextSnapshot> result = service.findBySnapshotId("abc");
        assertTrue(result.isPresent());
        assertSame(expected, result.get());
    }

    @Test
    void forStudentDelegatesToRepositoryOrderedQuery() {
        service.forStudent(42L);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(42L);
    }

    @Test
    void nullVersionProducesNullContextVersionOnSnapshot() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null, null, null, null, null);
        DecisionContext context = factory.create(raw);
        DecisionContextSnapshot snapshot = service.createSnapshot(context, null);
        assertNull(snapshot.getContextVersion());
    }
}
