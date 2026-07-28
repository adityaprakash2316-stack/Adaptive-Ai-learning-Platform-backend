package com.smart.tutor.lesson;

import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorState;
import com.smart.tutor.lesson.LessonContent.LessonType;
import com.smart.tutor.model.LessonHistory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link LessonDeliveryService} (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Verifies the live-state bookkeeping {@link LessonDeliveryService} performs around {@link
 * LessonDeliveryEngine#deliver(LessonContext)}: seeding a fresh {@link LessonState#initial()} for
 * a never-before-seen {@code tutorSessionId}, persisting the engine's returned state back into
 * its own map, recording a {@code LessonHistoryService} row on every delivery, and updating
 * {@link LessonMetrics} only at the correct moments (started only on delivery one, completed only
 * when the resulting state is terminal) -- mirroring {@code ConversationServiceTest}'s
 * orchestration-focused coverage from Chapter 10B. Every collaborator is mocked.
 */
@ExtendWith(MockitoExtension.class)
class LessonDeliveryServiceTest {

    @Mock
    private LessonDeliveryEngine engine;

    @Mock
    private LessonHistoryService historyService;

    @Mock
    private LessonMetrics metrics;

    private LessonDeliveryService service;

    @BeforeEach
    void setUp() {
        service = new LessonDeliveryService(engine, historyService, metrics);
    }

    private TutorSession session() {
        TutorContext.StepSnapshot step = new TutorContext.StepSnapshot(
                1, "INTRODUCTION", "OPENING", "description", "objective", "outcome", 5);
        TutorContext context = new TutorContext(
                "exec-1", "plan-1", 10L, 20L, List.of(step), Set.of(), Set.of(), 10, LocalDateTime.now());
        TutorState state = TutorState.initial(1);
        return new TutorSession("tutor-1", 10L, 20L, context, state, List.of(),
                LocalDateTime.now(), LocalDateTime.now());
    }

    private LessonContent content(LessonType type) {
        LessonModule module = new LessonModule("objective", LessonExplanation.empty(), List.of(),
                List.of(), List.of(), "practice", 5, "STANDARD", "outcome");
        return LessonContent.of("lesson-tutor-1-1", type, 1, module, 10L, 20L);
    }

    @Test
    void renderSeedsFreshStateAndRecordsStartedOnFirstDelivery() {
        LessonDeliveryEngine.Outcome outcome = new LessonDeliveryEngine.Outcome(
                LessonState.initial().withDelivery(LessonType.CONCEPT_INTRODUCTION, 1, "OPENING"),
                content(LessonType.CONCEPT_INTRODUCTION));
        when(engine.deliver(any(LessonContext.class))).thenReturn(outcome);

        LessonContent result = service.render(session());

        assertThat(result).isEqualTo(outcome.content());
        verify(metrics).recordLessonStarted();
        verify(metrics).recordLessonDelivered();
        verify(metrics, never()).recordLessonTrackCompleted(org.mockito.ArgumentMatchers.anyInt());
        verify(historyService).record("tutor-1", outcome.content(), outcome.state());
    }

    @Test
    void secondDeliveryOnSameSessionDoesNotRecordStartedAgain() {
        LessonDeliveryEngine.Outcome first = new LessonDeliveryEngine.Outcome(
                LessonState.initial().withDelivery(LessonType.CONCEPT_INTRODUCTION, 1, "OPENING"),
                content(LessonType.CONCEPT_INTRODUCTION));
        LessonDeliveryEngine.Outcome second = new LessonDeliveryEngine.Outcome(
                first.state().withDelivery(LessonType.THEORY_EXPLANATION, 1, "OPENING"),
                content(LessonType.THEORY_EXPLANATION));
        when(engine.deliver(any(LessonContext.class))).thenReturn(first, second);

        TutorSession session = session();
        service.render(session);
        service.render(session);

        verify(metrics, times(1)).recordLessonStarted();
        verify(metrics, times(2)).recordLessonDelivered();
    }

    @Test
    void terminalOutcomeRecordsCompletedWithDeliveryCount() {
        LessonState terminalState = LessonState.initial()
                .withDelivery(LessonType.CONCEPT_INTRODUCTION, 1, "OPENING")
                .withDelivery(LessonType.SESSION_COMPLETION, 1, "CLOSING");
        LessonDeliveryEngine.Outcome outcome = new LessonDeliveryEngine.Outcome(
                terminalState, content(LessonType.SESSION_COMPLETION));
        when(engine.deliver(any(LessonContext.class))).thenReturn(outcome);

        service.render(session());

        verify(metrics).recordLessonTrackCompleted(terminalState.deliveryCount());
    }

    @Test
    void nextDelegatesToSameCoordinationPathAsRender() {
        LessonDeliveryEngine.Outcome outcome = new LessonDeliveryEngine.Outcome(
                LessonState.initial().withDelivery(LessonType.THEORY_EXPLANATION, 2, "INSTRUCTION"),
                content(LessonType.THEORY_EXPLANATION));
        when(engine.deliver(any(LessonContext.class))).thenReturn(outcome);

        LessonContent result = service.next(session());

        assertThat(result).isEqualTo(outcome.content());
        verify(historyService).record("tutor-1", outcome.content(), outcome.state());
    }

    @Test
    void historyForStudentDelegatesToHistoryService() {
        when(historyService.forStudent(10L)).thenReturn(List.of(new LessonHistory()));

        assertThat(service.historyForStudent(10L)).hasSize(1);
    }

    @Test
    void metricsSnapshotDelegatesToMetrics() {
        LessonMetrics.LessonMetricsSnapshot snapshot =
                new LessonMetrics.LessonMetricsSnapshot(1, 2, 0, 0.0);
        when(metrics.snapshot()).thenReturn(snapshot);

        assertThat(service.metricsSnapshot()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToHistoryService() {
        LessonStatistics statistics = new LessonStatistics(0, 0.0, Map.of());
        when(historyService.statistics()).thenReturn(statistics);

        assertThat(service.statistics()).isSameAs(statistics);
    }
}
