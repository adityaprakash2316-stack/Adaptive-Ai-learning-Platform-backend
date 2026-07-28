package com.smart.tutor.conversation;

import com.smart.tutor.adaptive.TutorSession;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Conversation Service (Chapter 10B -- Conversation Engine).
 *
 * <p>Orchestrator wrapping {@link ConversationEngine}: runs the pure coordination pass, then
 * persists the resulting {@link ConversationState} back into its own live map, records a durable
 * {@code ConversationHistory} row for every turn, and updates {@link ConversationMetrics} --
 * mirroring {@code AdaptiveTutorService}'s own orchestration shape in Chapter 10A. Returns the
 * domain {@link ConversationResponse}, not a DTO -- {@code ConversationController} (forward
 * dependency, not part of this batch) is responsible for the {@link ConversationMapper}
 * conversion, matching {@code TutorController}'s own division of labor from {@code
 * AdaptiveTutorService}.
 *
 * <p>One method per brief POST endpoint: {@link #send(TutorSession)} ({@code POST
 * /api/v1/conversation/send}) and {@link #reply(TutorSession, ConversationRequest)} ({@code POST
 * /api/v1/conversation/reply}), plus read-only facades for the three {@code GET} endpoints. Both
 * write methods accept an already-resolved {@link TutorSession} rather than fetching one
 * themselves -- this package never calls {@code TutorSessionManager} or any other Adaptive Tutor
 * Core component beyond reading the {@link TutorSession} value handed to it, per the brief's
 * INPUT section.
 *
 * <p><b>Live conversation state:</b> holds its own {@code ConcurrentHashMap<String,
 * ConversationState>} keyed by {@code tutorSessionId} -- a minimal, inlined equivalent of {@code
 * TutorSessionManager}'s live session map from Chapter 10A. A dedicated {@code
 * ConversationSessionManager} could be extracted later if this map's responsibilities grow, but
 * the chapter brief's CREATE PACKAGE list does not name one, so it is kept here to stay within
 * this batch's scope.
 *
 * <p><b>Forward dependency:</b> {@code ConversationAuditService} and the five {@code
 * Conversation*Event} records named in the chapter brief's GENERATE EVENTS section ship in a
 * later batch, mirroring how {@code TutorAuditService} and {@code TutorEventPublisher} were
 * themselves forward dependencies of {@code AdaptiveTutorService} until their own batch arrived in
 * Chapter 10A.
 */
@Service
public class ConversationService {

    private final ConversationEngine engine;
    private final ConversationHistoryService historyService;
    private final ConversationMetrics metrics;
    private final ConcurrentMap<String, ConversationState> liveStates = new ConcurrentHashMap<>();

    public ConversationService(ConversationEngine engine, ConversationHistoryService historyService,
                                ConversationMetrics metrics) {
        this.engine = engine;
        this.historyService = historyService;
        this.metrics = metrics;
    }

    /** {@code POST /api/v1/conversation/send}. The tutor speaks first (or continues) for {@code
     * session}'s current step; no student message is involved. */
    public ConversationResponse send(TutorSession session) {
        Objects.requireNonNull(session, "session");
        return coordinate(session, null);
    }

    /** {@code POST /api/v1/conversation/reply}. {@code request} carries the student's message --
     * passed through to {@link DialogueManager} as a structural signal only, never evaluated. */
    public ConversationResponse reply(TutorSession session, ConversationRequest request) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(request, "request");
        return coordinate(session, request.studentMessage());
    }

    /** {@code GET /api/v1/conversation/history/{studentId}}. */
    public List<com.smart.tutor.model.ConversationHistory> historyForStudent(Long studentId) {
        return historyService.forStudent(studentId);
    }

    /** {@code GET /api/v1/conversation/metrics}. */
    public ConversationMetrics.ConversationMetricsSnapshot metricsSnapshot() {
        return metrics.snapshot();
    }

    /** {@code GET /api/v1/conversation/statistics}. */
    public ConversationStatistics statistics() {
        return historyService.statistics();
    }

    private ConversationResponse coordinate(TutorSession session, String studentMessage) {
        ConversationState currentState =
                liveStates.computeIfAbsent(session.tutorSessionId(), id -> ConversationState.initial());
        boolean firstTurn = currentState.turnCount() == 0;

        ConversationContext context = ConversationContext.from(session, currentState);
        if (studentMessage != null) {
            context = context.withStudentMessage(studentMessage);
        }

        ConversationEngine.Outcome outcome = engine.coordinate(context);
        liveStates.put(session.tutorSessionId(), outcome.state());
        historyService.record(session.tutorSessionId(), outcome.response(), outcome.state());

        if (firstTurn) {
            metrics.recordConversationStarted();
        }
        metrics.recordMessageGenerated();
        if (outcome.state().isTerminal()) {
            metrics.recordConversationCompleted(outcome.state().turnCount());
        }

        return outcome.response();
    }
}
