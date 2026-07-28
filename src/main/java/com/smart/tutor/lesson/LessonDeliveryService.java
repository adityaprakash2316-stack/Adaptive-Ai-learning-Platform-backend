package com.smart.tutor.lesson;

import com.smart.tutor.adaptive.TutorSession;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Lesson Delivery Service (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Orchestrator wrapping {@link LessonDeliveryEngine}: runs the pure coordination pass, then
 * persists the resulting {@link LessonState} back into its own live map, records a durable
 * {@code LessonHistory} row for every delivery, and updates {@link LessonMetrics} -- mirroring
 * {@code ConversationService}'s own orchestration shape in Chapter 10B. Returns the domain {@link
 * LessonContent}, not a DTO -- a future {@code LessonController} is responsible for the {@link
 * LessonMapper} conversion, matching {@code ConversationController}'s own division of labor from
 * {@code ConversationService}.
 *
 * <p>One method per brief POST endpoint: {@link #render(TutorSession)} ({@code POST
 * /api/v1/lesson/render}, the current step's lesson) and {@link #next(TutorSession)} ({@code POST
 * /api/v1/lesson/next}, re-delivering whatever the underlying {@code TutorSession} is now on
 * after it has advanced) -- both delegate to the same internal coordination pass, since this
 * chapter never advances a {@code TutorSession} itself (that remains the Adaptive Tutor Core's
 * exclusive responsibility; see the brief's IMPORTANT section and INPUT boundary). Plus read-only
 * facades for the three {@code GET} endpoints. Both write methods accept an already-resolved
 * {@link TutorSession} rather than fetching one themselves -- this package never calls {@code
 * TutorSessionManager} or any other Adaptive Tutor Core component beyond reading the {@link
 * TutorSession} value handed to it.
 *
 * <p><b>Live lesson state:</b> holds its own {@code ConcurrentHashMap<String, LessonState>} keyed
 * by {@code tutorSessionId} -- a minimal, inlined equivalent of {@code ConversationService}'s own
 * live state map from Chapter 10B.
 *
 * <p><b>Forward dependency:</b> a future {@code LessonAuditService} and the five {@code
 * Lesson*Event} records named in the chapter brief's GENERATE EVENTS section ship in a later
 * batch, mirroring how {@code ConversationAuditService} and {@code ConversationEventPublisher}
 * were themselves forward dependencies of {@code ConversationService} until their own batch
 * arrived in Chapter 10B.
 */
@Service
public class LessonDeliveryService {

    private final LessonDeliveryEngine engine;
    private final LessonHistoryService historyService;
    private final LessonMetrics metrics;
    private final ConcurrentMap<String, LessonState> liveStates = new ConcurrentHashMap<>();

    public LessonDeliveryService(LessonDeliveryEngine engine, LessonHistoryService historyService,
                                  LessonMetrics metrics) {
        this.engine = engine;
        this.historyService = historyService;
        this.metrics = metrics;
    }

    /** {@code POST /api/v1/lesson/render}. Delivers the lesson for {@code session}'s current
     * execution step. */
    public LessonContent render(TutorSession session) {
        Objects.requireNonNull(session, "session");
        return coordinate(session);
    }

    /** {@code POST /api/v1/lesson/next}. Delivers the lesson for whichever execution step {@code
     * session} is now on -- expected to be called once the Adaptive Tutor Core has already
     * advanced {@code session} to its next step, outside this package. */
    public LessonContent next(TutorSession session) {
        Objects.requireNonNull(session, "session");
        return coordinate(session);
    }

    /** {@code GET /api/v1/lesson/history/{studentId}}. */
    public List<com.smart.tutor.model.LessonHistory> historyForStudent(Long studentId) {
        return historyService.forStudent(studentId);
    }

    /** {@code GET /api/v1/lesson/metrics}. */
    public LessonMetrics.LessonMetricsSnapshot metricsSnapshot() {
        return metrics.snapshot();
    }

    /** {@code GET /api/v1/lesson/statistics}. */
    public LessonStatistics statistics() {
        return historyService.statistics();
    }

    private LessonContent coordinate(TutorSession session) {
        LessonState currentState =
                liveStates.computeIfAbsent(session.tutorSessionId(), id -> LessonState.initial());
        boolean firstDelivery = currentState.deliveryCount() == 0;

        LessonContext context = LessonContext.from(session, currentState);

        LessonDeliveryEngine.Outcome outcome = engine.deliver(context);
        liveStates.put(session.tutorSessionId(), outcome.state());
        historyService.record(session.tutorSessionId(), outcome.content(), outcome.state());

        if (firstDelivery) {
            metrics.recordLessonStarted();
        }
        metrics.recordLessonDelivered();
        if (outcome.state().isTerminal()) {
            metrics.recordLessonTrackCompleted(outcome.state().deliveryCount());
        }

        return outcome.content();
    }
}
